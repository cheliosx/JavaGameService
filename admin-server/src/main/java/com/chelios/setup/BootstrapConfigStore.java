package com.chelios.setup;

import com.chelios.game.common.security.HmacSigner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 将初始化向导配置写入外部 bootstrap.yml，并写入完成标记。
 *
 * <p>配置包含 Spring 数据源、Redis、服务托管与监控邮件设置，敏感信息只保存在本机文件。</p>
 */
@Slf4j
@Component
public class BootstrapConfigStore {

    private final Path configDir;

    public BootstrapConfigStore() {
        this(BootstrapFiles.CONFIG_DIR);
    }

    public BootstrapConfigStore(Path configDir) {
        this.configDir = configDir.toAbsolutePath().normalize();
    }

    public Path configFile() {
        return configDir.resolve("bootstrap.yml");
    }

    public Path markerFile() {
        return configDir.resolve(".initialized");
    }

    public boolean isInitialized() {
        return Files.isRegularFile(markerFile());
    }

    /**
     * 先原子写入配置文件，成功后再写入初始化标记；标记存在才允许进入完整后台。
     */
    public synchronized void write(SetupRequest request) throws IOException {
        Files.createDirectories(configDir);
        Path target = configFile();
        Path temp = configDir.resolve("bootstrap.yml.tmp");
        Files.writeString(temp, new Yaml().dump(buildDocument(request)), StandardCharsets.UTF_8);
        restrictPermissions(temp);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.writeString(markerFile(), "initialized at " + System.currentTimeMillis(), StandardCharsets.UTF_8);
        log.info("初始化配置已写入: {}", target);
    }

    private Map<String, Object> buildDocument(SetupRequest request) {
        SetupRequest.MysqlConfig mysql = request.mysql();
        SetupRequest.RedisConfig redis = request.redis();
        SetupRequest.ServiceConfig services = request.services();
        SetupRequest.EmailConfig email = request.email();

        String host = text(mysql.host(), "127.0.0.1");
        int port = mysql.port() == null ? 3306 : mysql.port();
        String database = text(mysql.database(), "chelios");
        String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
                + "&useSSL=false&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true";

        Map<String, Object> datasource = new LinkedHashMap<>();
        datasource.put("url", jdbcUrl);
        datasource.put("username", text(mysql.username(), "chelios"));
        datasource.put("password", text(mysql.password(), ""));
        datasource.put("driver-class-name", "com.mysql.cj.jdbc.Driver");

        Map<String, Object> redisMap = new LinkedHashMap<>();
        redisMap.put("host", text(redis.host(), "127.0.0.1"));
        redisMap.put("port", redis.port() == null ? 6379 : redis.port());
        redisMap.put("password", text(redis.password(), ""));
        redisMap.put("database", redis.database() == null ? 0 : redis.database());
        redisMap.put("timeout", "3s");

        Map<String, Object> spring = new LinkedHashMap<>();
        spring.put("datasource", datasource);
        spring.put("data", Map.of("redis", redisMap));

        Map<String, Object> control = new LinkedHashMap<>();
        control.put("java-command", text(services.javaCommand(), "java"));
        control.put("work-dir", text(services.workDir(), "."));
        control.put("login", service("登录服", text(services.loginJar(),
                "login-server/target/login-server.jar"), "http://127.0.0.1:8081/api/meta/health"));
        control.put("game", service("游戏服", text(services.gameJar(),
                "game-server/target/game-server.jar"), "http://127.0.0.1:8082/api/game/health"));
        control.put("push", service("推送服", text(services.pushJar(),
                "push-server/target/push-server.jar"), "http://127.0.0.1:8093/actuator/health"));

        Map<String, Object> monitor = new LinkedHashMap<>();
        monitor.put("interval-ms", 15_000);
        monitor.put("timeout-ms", 3_000);
        monitor.put("failure-threshold", 2);
        monitor.put("email", emailDocument(email));
        control.put("monitor", monitor);

        Map<String, Object> runtime = new LinkedHashMap<>();
        runtime.put("mysql", Map.of(
                "host", host,
                "port", port,
                "database", database,
                "username", text(mysql.username(), "chelios"),
                "password", text(mysql.password(), "")));
        runtime.put("redis", Map.of(
                "host", text(redis.host(), "127.0.0.1"),
                "port", redis.port() == null ? 6379 : redis.port(),
                "password", text(redis.password(), ""),
                "database", redis.database() == null ? 0 : redis.database()));

        Map<String, Object> admin = new LinkedHashMap<>();
        admin.put("bootstrap-ready", true);
        admin.put("jwt-secret", HmacSigner.randomSecret());
        admin.put("control", control);
        admin.put("runtime", runtime);

        Map<String, Object> game = new LinkedHashMap<>();
        game.put("admin", admin);

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("spring", spring);
        root.put("game", game);
        return root;
    }

    private Map<String, Object> service(String title, String jar, String healthUrl) {
        Map<String, Object> service = new LinkedHashMap<>();
        service.put("title", title);
        service.put("jar", jar);
        service.put("health-url", healthUrl);
        return service;
    }

    private Map<String, Object> emailDocument(SetupRequest.EmailConfig email) {
        Map<String, Object> result = new LinkedHashMap<>();
        boolean enabled = email != null && email.enabled();
        result.put("enabled", enabled);
        result.put("host", text(email == null ? null : email.host(), ""));
        result.put("port", email == null || email.port() == null ? 465 : email.port());
        result.put("username", text(email == null ? null : email.username(), ""));
        result.put("password", text(email == null ? null : email.password(), ""));
        result.put("from", text(email == null ? null : email.from(), ""));
        result.put("encryption", text(email == null ? null : email.encryption(), "SSL"));
        List<String> recipients = new ArrayList<>();
        if (email != null && email.to() != null) {
            for (String item : email.to()) {
                if (item != null && !item.isBlank()) {
                    recipients.add(item.trim());
                }
            }
        }
        result.put("to", recipients);
        return result;
    }

    private String text(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private void restrictPermissions(Path file) {
        try {
            Files.setPosixFilePermissions(file, Set.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows 等文件系统不支持 POSIX 权限，保留默认权限。
        }
    }
}
