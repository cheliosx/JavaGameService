package com.chelios.game.deployworker;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import com.chelios.game.common.mapper.DeployJobMapper;
import com.chelios.game.common.mapper.DeployReleaseMapper;
import com.chelios.game.common.mapper.DeployServerMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 发布任务执行器：原子领取 PENDING 任务，调用 ansible-playbook，记录状态与日志。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeployJobWorker {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_RUNNING = "RUNNING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final int MESSAGE_MAX_LENGTH = 60_000;

    private final DeployJobMapper jobMapper;
    private final DeployServerMapper serverMapper;
    private final DeployReleaseMapper releaseMapper;
    private final DeployWorkerProperties properties;
    private final DeployCommandFactory commandFactory;

    private String workerId;

    @PostConstruct
    void init() {
        if (properties.getWorkerId() != null && !properties.getWorkerId().isBlank()) {
            workerId = properties.getWorkerId();
            return;
        }
        try {
            workerId = InetAddress.getLocalHost().getHostName() + "-" + ProcessHandle.current().pid();
        } catch (Exception e) {
            workerId = "deploy-worker-" + ProcessHandle.current().pid();
        }
    }

    @Scheduled(fixedDelayString = "${game.deploy.worker.poll-interval-ms:5000}", initialDelay = 2000)
    public void poll() {
        if (!properties.isEnabled()) {
            return;
        }
        DeployJob job = jobMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DeployJob>()
                .eq("status", STATUS_PENDING)
                .orderByAsc("id")
                .last("limit 1"));
        if (job == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        int claimed = jobMapper.update(null, new LambdaUpdateWrapper<DeployJob>()
                .eq(DeployJob::getId, job.getId())
                .eq(DeployJob::getStatus, STATUS_PENDING)
                .set(DeployJob::getStatus, STATUS_RUNNING)
                .set(DeployJob::getWorkerId, workerId)
                .set(DeployJob::getStartedAt, now));
        if (claimed != 1) {
            return;
        }
        job.setStatus(STATUS_RUNNING);
        job.setWorkerId(workerId);
        job.setStartedAt(now);
        execute(job);
    }

    private void execute(DeployJob job) {
        DeployServer server = serverMapper.selectById(job.getTargetId());
        DeployRelease release = releaseMapper.selectById(job.getReleaseId());
        Path logFile = null;
        Path jobDir = null;
        try {
            if (server == null || release == null) {
                throw new IOException("发布任务缺少目标服务器或发布版本");
            }
            Path playbook = commandFactory.playbookPath();
            if (!Files.isRegularFile(playbook)) {
                throw new IOException("Ansible playbook 不存在: " + playbook);
            }
            Path logDir = Path.of(properties.getLogDir()).toAbsolutePath().normalize();
            Files.createDirectories(logDir);
            jobDir = logDir.resolve("job-" + job.getId());
            logFile = logDir.resolve("job-" + job.getId() + ".log");
            Files.createDirectories(jobDir);
            DeployCommandFactory.PreparedDeploy prepared = commandFactory.prepare(job, server, release, jobDir);

            List<String> command = List.of(
                    properties.getAnsibleCommand(),
                    "-i", prepared.inventory().toString(),
                    playbook.toString(),
                    "--extra-vars", "@" + prepared.vars());
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(new File(System.getProperty("user.dir")));
            builder.redirectErrorStream(true);
            builder.redirectOutput(ProcessBuilder.Redirect.appendTo(logFile.toFile()));
            Process process = builder.start();
            boolean finished = process.waitFor(properties.getTimeoutSeconds(), TimeUnit.SECONDS);
            int exitCode;
            if (!finished) {
                process.destroyForcibly();
                exitCode = -1;
            } else {
                exitCode = process.exitValue();
            }
            String output = tail(logFile);
            if (exitCode == 0) {
                finish(job, STATUS_SUCCESS, "发布成功", logFile);
            } else {
                finish(job, STATUS_FAILED,
                        (finished ? "发布失败，退出码 " + exitCode : "发布超时") + "\n" + output, logFile);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            finish(job, STATUS_FAILED, "发布被中断: " + e.getMessage(), logFile);
        } catch (Exception e) {
            log.error("发布任务执行失败 job={}", job.getId(), e);
            finish(job, STATUS_FAILED, "发布失败: " + e.getMessage(), logFile);
        } finally {
            deleteSilently(jobDir == null ? null : jobDir.resolve("inventory.ini"));
            deleteSilently(jobDir == null ? null : jobDir.resolve("vars.json"));
        }
    }

    private void finish(DeployJob job, String status, String message, Path logFile) {
        job.setStatus(status);
        job.setMessage(cap(message));
        job.setLogPath(logFile == null ? "" : logFile.toString());
        job.setFinishedAt(LocalDateTime.now());
        try {
            jobMapper.updateById(job);
        } catch (Exception e) {
            log.error("更新发布任务状态失败 job={}", job.getId(), e);
        }
        log.info("发布任务结束 job={} status={} worker={}", job.getId(), status, workerId);
    }

    private String tail(Path logFile) {
        try {
            String content = Files.readString(logFile, StandardCharsets.UTF_8);
            return content.length() <= 8_000 ? content : content.substring(content.length() - 8_000);
        } catch (IOException e) {
            return "";
        }
    }

    private String cap(String message) {
        if (message == null) {
            return "";
        }
        return message.length() <= MESSAGE_MAX_LENGTH ? message : message.substring(0, MESSAGE_MAX_LENGTH);
    }

    private void deleteSilently(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // 临时文件清理失败不影响发布结果。
        }
    }
}
