package com.chelios.game.admin.deploy;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import com.chelios.game.common.mapper.DeployJobMapper;
import com.chelios.game.common.mapper.DeployReleaseMapper;
import com.chelios.game.common.mapper.DeployServerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 发布配置与任务管理。实际执行由独立 deploy-worker 通过 Ansible 完成。
 */
@Service
@RequiredArgsConstructor
public class DeployAdminService {

    private static final Set<String> SERVICES = Set.of("login", "game", "push");
    private static final Set<String> ACTIONS = Set.of("DEPLOY", "ROLLBACK");
    private static final Set<String> ACTIVE_STATUSES = Set.of("PENDING", "RUNNING");

    private final DeployServerMapper serverMapper;
    private final DeployReleaseMapper releaseMapper;
    private final DeployJobMapper jobMapper;

    public List<DeployServer> servers() {
        return serverMapper.selectList(new QueryWrapper<DeployServer>().orderByAsc("id"));
    }

    @Transactional
    public DeployServer createServer(DeployServer server) {
        validateServer(server);
        server.setId(null);
        server.setStatus(server.getStatus() == null ? 1 : server.getStatus());
        serverMapper.insert(server);
        return server;
    }

    @Transactional
    public DeployServer updateServer(Long id, DeployServer input) {
        DeployServer existing = serverMapper.selectById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "发布服务器不存在");
        }
        input.setId(id);
        input.setCreatedAt(existing.getCreatedAt());
        validateServer(input);
        serverMapper.updateById(input);
        return input;
    }

    public List<DeployRelease> releases() {
        return releaseMapper.selectList(new QueryWrapper<DeployRelease>().orderByDesc("id"));
    }

    @Transactional
    public DeployRelease createRelease(DeployRelease release) {
        validateRelease(release);
        release.setId(null);
        release.setSha256(release.getSha256().toLowerCase());
        releaseMapper.insert(release);
        return release;
    }

    public List<DeployJob> jobs() {
        return jobMapper.selectList(new QueryWrapper<DeployJob>()
                .orderByDesc("id")
                .last("limit 100"));
    }

    public DeployJob job(Long id) {
        DeployJob job = jobMapper.selectById(id);
        if (job == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "发布任务不存在");
        }
        return job;
    }

    @Transactional
    public DeployJob createJob(DeployJobRequest request) {
        if (request == null || request.getTargetId() == null || request.getReleaseId() == null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "请选择目标服务器和发布版本");
        }
        if (!SERVICES.contains(request.getService())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务类型只能是 login/game/push");
        }
        String action = request.getJobAction() == null ? "DEPLOY" : request.getJobAction().toUpperCase();
        if (!ACTIONS.contains(action)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "发布动作只能是 DEPLOY/ROLLBACK");
        }
        DeployServer server = serverMapper.selectById(request.getTargetId());
        if (server == null || server.getStatus() == null || server.getStatus() != 1) {
            throw new BizException(ErrorCode.PARAM_INVALID, "目标服务器不存在或已禁用");
        }
        if (!containsCsv(server.getServices(), request.getService())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "目标服务器未启用该服务");
        }
        DeployRelease release = releaseMapper.selectById(request.getReleaseId());
        if (release == null || !request.getService().equals(release.getService())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "发布版本与服务类型不匹配");
        }
        String healthUrl = request.getHealthUrl();
        if (healthUrl == null || !healthUrl.startsWith("http")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "请填写 HTTP(S) 健康检查地址");
        }
        long active = jobMapper.selectCount(new QueryWrapper<DeployJob>()
                .eq("target_id", request.getTargetId())
                .eq("service", request.getService())
                .in("status", ACTIVE_STATUSES));
        if (active > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "该服务器已有未完成的发布任务");
        }

        DeployJob job = new DeployJob();
        job.setTargetId(request.getTargetId());
        job.setReleaseId(request.getReleaseId());
        job.setService(request.getService());
        job.setJobAction(action);
        job.setHealthUrl(healthUrl);
        job.setStatus("PENDING");
        job.setMessage("");
        job.setLogPath("");
        job.setWorkerId("");
        job.setCreatedAt(LocalDateTime.now());
        jobMapper.insert(job);
        return job;
    }

    private void validateServer(DeployServer server) {
        if (server == null || isBlank(server.getName()) || isBlank(server.getHost())
                || isBlank(server.getDeployUser()) || isBlank(server.getSshKeyName())
                || isBlank(server.getServices()) || isBlank(server.getWorkDir())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务器名称、地址、用户、密钥、服务和工作目录不能为空");
        }
        if (!server.getHost().matches("[A-Za-z0-9.:_-]{1,128}")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务器地址格式不合法");
        }
        int port = server.getSshPort() == null ? 22 : server.getSshPort();
        if (port < 1 || port > 65535) {
            throw new BizException(ErrorCode.PARAM_INVALID, "SSH 端口不合法");
        }
        server.setSshPort(port);
        if (!server.getSshKeyName().matches("[A-Za-z0-9._-]{1,128}")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "SSH 密钥文件名不合法");
        }
        if (!server.getWorkDir().startsWith("/")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "工作目录必须是绝对路径");
        }
        for (String service : server.getServices().split(",")) {
            if (!SERVICES.contains(service.trim())) {
                throw new BizException(ErrorCode.PARAM_INVALID, "服务类型只能是 login/game/push");
            }
        }
    }

    private void validateRelease(DeployRelease release) {
        if (release == null || isBlank(release.getService()) || isBlank(release.getVersion())
                || isBlank(release.getArtifactUrl()) || isBlank(release.getSha256())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务、版本、制品地址和 SHA256 不能为空");
        }
        if (!SERVICES.contains(release.getService())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "服务类型只能是 login/game/push");
        }
        if (!release.getVersion().matches("[A-Za-z0-9._-]{1,64}")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "版本号格式不合法");
        }
        if (!release.getArtifactUrl().startsWith("http")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "制品地址必须是 HTTP(S) URL");
        }
        if (!release.getSha256().matches("[a-fA-F0-9]{64}")) {
            throw new BizException(ErrorCode.PARAM_INVALID, "SHA256 必须是 64 位十六进制");
        }
    }

    private boolean containsCsv(String csv, String value) {
        if (csv == null) {
            return false;
        }
        for (String item : csv.split(",")) {
            if (item.trim().equals(value)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
