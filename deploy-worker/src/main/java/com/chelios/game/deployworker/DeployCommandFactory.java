package com.chelios.game.deployworker;

import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 生成 Ansible inventory 与 extra-vars，所有字段在执行前做白名单校验。
 */
@Component
@RequiredArgsConstructor
public class DeployCommandFactory {

    private static final Set<String> ALLOWED_SERVICES = Set.of("login", "game", "push");
    private static final String INVENTORY_FILE = "inventory.ini";
    private static final String VARS_FILE = "vars.json";

    private final DeployWorkerProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Path playbookPath() {
        return Path.of(properties.getPlaybook()).toAbsolutePath().normalize();
    }

    public PreparedDeploy prepare(DeployJob job, DeployServer server, DeployRelease release,
                                  Path jobDir) throws IOException {
        validate(job, server, release);
        Files.createDirectories(jobDir);
        Path keyFile = resolveKeyFile(server.getSshKeyName());
        if (!Files.isRegularFile(keyFile)) {
            throw new IOException("SSH 密钥不存在: " + keyFile);
        }
        Path inventory = jobDir.resolve(INVENTORY_FILE);
        Path vars = jobDir.resolve(VARS_FILE);
        Files.writeString(inventory, inventory(server, keyFile), StandardCharsets.UTF_8);
        Files.writeString(vars, objectMapper.writeValueAsString(variables(job, server, release)),
                StandardCharsets.UTF_8);
        return new PreparedDeploy(inventory, vars);
    }

    private String inventory(DeployServer server, Path keyFile) {
        StringBuilder builder = new StringBuilder();
        builder.append("[targets]\n");
        builder.append("target ansible_host=").append(server.getHost())
                .append(" ansible_port=").append(server.getSshPort())
                .append(" ansible_user=").append(server.getDeployUser())
                .append(" ansible_ssh_private_key_file='").append(keyFile).append("'\n");
        String knownHosts = properties.getKnownHostsFile();
        if (knownHosts != null && !knownHosts.isBlank()) {
            builder.append("\n[targets:vars]\n");
            builder.append("ansible_ssh_common_args='-o UserKnownHostsFile=")
                    .append(Path.of(knownHosts).toAbsolutePath().normalize())
                    .append(" -o StrictHostKeyChecking=yes'\n");
        }
        return builder.toString();
    }

    private Map<String, Object> variables(DeployJob job, DeployServer server, DeployRelease release) {
        Map<String, Object> vars = new LinkedHashMap<>();
        vars.put("service_name", job.getService());
        vars.put("service_unit", properties.getServiceUnitPrefix() + job.getService());
        vars.put("version", release.getVersion());
        vars.put("artifact_url", release.getArtifactUrl());
        vars.put("artifact_sha256", release.getSha256());
        vars.put("work_dir", server.getWorkDir());
        vars.put("health_url", job.getHealthUrl());
        return vars;
    }

    private Path resolveKeyFile(String keyName) throws IOException {
        if (keyName == null || !keyName.matches("[A-Za-z0-9._-]{1,128}")) {
            throw new IOException("SSH 密钥名称不合法");
        }
        Path keyDir = Path.of(properties.getSshKeyDir()).toAbsolutePath().normalize();
        Path key = keyDir.resolve(keyName).normalize();
        if (!key.startsWith(keyDir)) {
            throw new IOException("SSH 密钥路径越界");
        }
        return key;
    }

    private void validate(DeployJob job, DeployServer server, DeployRelease release) throws IOException {
        if (job == null || server == null || release == null) {
            throw new IOException("发布任务缺少目标或版本信息");
        }
        if (!ALLOWED_SERVICES.contains(job.getService())) {
            throw new IOException("不支持的服务: " + job.getService());
        }
        if (server.getStatus() == null || server.getStatus() != 1) {
            throw new IOException("目标服务器已禁用");
        }
        String services = server.getServices() == null ? "" : server.getServices();
        if (!containsCsv(services, job.getService())) {
            throw new IOException("目标服务器未启用服务: " + job.getService());
        }
        if (server.getHost() == null || !server.getHost().matches("[A-Za-z0-9.:_-]{1,128}")) {
            throw new IOException("服务器地址不合法");
        }
        if (server.getSshPort() == null || server.getSshPort() < 1 || server.getSshPort() > 65535) {
            throw new IOException("SSH 端口不合法");
        }
        if (server.getDeployUser() == null || !server.getDeployUser().matches("[A-Za-z0-9._-]{1,64}")) {
            throw new IOException("部署用户不合法");
        }
        if (server.getWorkDir() == null || !server.getWorkDir().startsWith("/")) {
            throw new IOException("工作目录必须是绝对路径");
        }
        if (release.getVersion() == null || !release.getVersion().matches("[A-Za-z0-9._-]{1,64}")) {
            throw new IOException("发布版本号不合法");
        }
        if (job.getHealthUrl() == null || !job.getHealthUrl().startsWith("http")) {
            throw new IOException("健康检查地址必须是 HTTP(S) URL");
        }
        if (release.getArtifactUrl() == null || !release.getArtifactUrl().startsWith("http")) {
            throw new IOException("制品下载地址必须是 HTTP(S) URL");
        }
        if (release.getSha256() == null || !release.getSha256().matches("[a-fA-F0-9]{64}")) {
            throw new IOException("SHA256 格式不合法");
        }
    }

    public record PreparedDeploy(Path inventory, Path vars) {
    }

    private boolean containsCsv(String csv, String value) {
        for (String item : csv.split(",")) {
            if (item.trim().equals(value)) {
                return true;
            }
        }
        return false;
    }
}
