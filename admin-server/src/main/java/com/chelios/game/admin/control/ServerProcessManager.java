package com.chelios.game.admin.control;

import com.chelios.game.admin.config.AdminControlProperties;
import com.chelios.game.admin.config.AdminRuntimeProperties;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 单机进程托管：通过 ProcessBuilder 启动、停止登录服、游戏服与推送服。
 *
 * <p>仅适用于 admin-server 与服务运行在同一台机器的部署方式；进程退出后不会自动重启。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServerProcessManager {

    private static final List<String> START_ORDER = List.of("login", "game", "push");

    private final AdminControlProperties properties;
    private final AdminRuntimeProperties runtimeProperties;
    private final ServiceHealthMonitor healthMonitor;

    private final Map<String, Process> processes = new ConcurrentHashMap<>();

    public List<ServiceStatusVO> statuses() {
        List<ServiceStatusVO> result = new ArrayList<>();
        for (String name : START_ORDER) {
            result.add(status(name));
        }
        return result;
    }

    public ServiceStatusVO status(String name) {
        AdminControlProperties.Service service = service(name);
        Process process = processes.get(name);
        Long pid = null;
        if (process != null && process.isAlive()) {
            pid = process.pid();
        }
        boolean managed = pid != null;
        ServiceStatusVO status = healthMonitor.status(name, managed, pid);
        if (status == null) {
            return new ServiceStatusVO(name, service.getTitle(), false, false, managed, pid,
                    0, 0, 0, "等待首次检查");
        }
        return status;
    }

    public ServiceStatusVO start(String name) {
        return start(name, true);
    }

    public ServiceStatusVO stop(String name) {
        service(name);
        Process process = processes.get(name);
        if (process == null || !process.isAlive()) {
            processes.remove(name);
            if (healthMonitor.checkNow(name)) {
                throw new BizException(ErrorCode.PARAM_INVALID,
                        "该服务由外部进程启动，后台无法直接停止，请使用原启动方式停止");
            }
            return status(name);
        }
        process.destroy();
        try {
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
        }
        processes.remove(name);
        deletePidFile(name);
        log.info("已停止服务: {}", name);
        return status(name);
    }

    public ServiceStatusVO restart(String name) {
        service(name);
        Process owned = processes.get(name);
        if (owned != null && owned.isAlive()) {
            stopIfManaged(name);
            sleep(500);
            return start(name, false);
        }
        if (healthMonitor.isHealthy(name)) {
            throw new BizException(ErrorCode.PARAM_INVALID,
                    "服务当前由外部进程运行，后台无法直接重启，请先停止外部进程");
        }
        return start(name, true);
    }

    public List<ServiceStatusVO> startAll() {
        for (int i = 0; i < START_ORDER.size(); i++) {
            String name = START_ORDER.get(i);
            if (!healthMonitor.isHealthy(name)) {
                start(name, true);
            }
            if (i < START_ORDER.size() - 1) {
                sleep(2500);
            }
        }
        return statuses();
    }

    public List<ServiceStatusVO> stopAll() {
        List<String> reverse = new ArrayList<>(START_ORDER);
        java.util.Collections.reverse(reverse);
        for (String name : reverse) {
            stopIfManaged(name);
        }
        return statuses();
    }

    private ServiceStatusVO start(String name, boolean checkExternal) {
        AdminControlProperties.Service service = service(name);
        Process existing = processes.get(name);
        if (existing != null && existing.isAlive()) {
            return status(name);
        }
        if (checkExternal && healthMonitor.checkNow(name)) {
            throw new BizException(ErrorCode.PARAM_INVALID,
                    "该服务已在运行（外部进程），请先停止外部进程再托管");
        }

        Path workDir = Path.of(properties.getWorkDir()).toAbsolutePath().normalize();
        Path jar = workDir.resolve(service.getJar()).normalize();
        if (!Files.isRegularFile(jar)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务 jar 不存在: " + jar);
        }
        Path logDir = workDir.resolve("logs");
        Path logFile = logDir.resolve("managed-" + name + ".log");
        try {
            Files.createDirectories(logDir);
            Files.createDirectories(logDir.resolve("pids"));
            ProcessBuilder builder = new ProcessBuilder(
                    properties.getJavaCommand(), "-jar", jar.toString());
            builder.directory(workDir.toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(ProcessBuilder.Redirect.appendTo(logFile.toFile()));
            applyRuntimeEnv(builder.environment());
            Process process = builder.start();
            processes.put(name, process);
            Files.writeString(logDir.resolve("pids").resolve(name + ".pid"),
                    String.valueOf(process.pid()));
            log.info("已启动服务: {} pid={} jar={}", name, process.pid(), jar);
        } catch (IOException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "启动服务失败: " + e.getMessage());
        }
        return status(name);
    }

    private void applyRuntimeEnv(Map<String, String> env) {
        AdminRuntimeProperties.Mysql mysql = runtimeProperties.getMysql();
        env.put("MYSQL_HOST", mysql.getHost());
        env.put("MYSQL_PORT", String.valueOf(mysql.getPort()));
        env.put("MYSQL_DB", mysql.getDatabase());
        env.put("MYSQL_USER", mysql.getUsername());
        env.put("MYSQL_PASSWORD", mysql.getPassword() == null ? "" : mysql.getPassword());
        AdminRuntimeProperties.Redis redis = runtimeProperties.getRedis();
        env.put("REDIS_HOST", redis.getHost());
        env.put("REDIS_PORT", String.valueOf(redis.getPort()));
        env.put("REDIS_PASSWORD", redis.getPassword() == null ? "" : redis.getPassword());
        env.put("REDIS_DB", String.valueOf(redis.getDatabase()));
    }

    private void stopIfManaged(String name) {
        Process process = processes.get(name);
        if (process != null && process.isAlive()) {
            try {
                process.destroy();
                if (!process.waitFor(3, TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
            }
            processes.remove(name);
            deletePidFile(name);
        }
    }

    private void deletePidFile(String name) {
        try {
            Files.deleteIfExists(Path.of(properties.getWorkDir())
                    .resolve("logs").resolve("pids").resolve(name + ".pid"));
        } catch (IOException ignored) {
            // PID 文件仅用于诊断，删除失败不影响服务状态。
        }
    }

    private AdminControlProperties.Service service(String name) {
        return switch (name) {
            case "login" -> properties.getLogin();
            case "game" -> properties.getGame();
            case "push" -> properties.getPush();
            default -> throw new BizException(ErrorCode.PARAM_INVALID, "未知服务: " + name);
        };
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
