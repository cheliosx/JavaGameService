package com.chelios.setup;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 初始化引导配置单元测试，验证 bootstrap.yml、完成标记与关键配置项。
 */
class BootstrapConfigStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void writeShouldCreateConfigAndMarker() throws Exception {
        BootstrapConfigStore store = new BootstrapConfigStore(tempDir);
        assertFalse(store.isInitialized());

        store.write(request());

        assertTrue(store.isInitialized());
        assertTrue(Files.isRegularFile(store.configFile()));
        String yaml = Files.readString(store.configFile());
        assertTrue(yaml.contains("jdbc:mysql://db.example.com:3307/chelios"));
        assertTrue(yaml.contains("bootstrap-ready: true"));
        assertTrue(yaml.contains("http://127.0.0.1:8081/api/meta/health"));
        assertTrue(yaml.contains("enabled: true"));
        assertTrue(yaml.contains("to@example.com"));
    }

    @Test
    void configShouldNotExistBeforeWrite() {
        BootstrapConfigStore store = new BootstrapConfigStore(tempDir);
        assertFalse(Files.exists(store.configFile()));
        assertFalse(store.isInitialized());
    }

    private SetupRequest request() {
        return new SetupRequest(
                new SetupRequest.AdminAccount("admin", "password123", "超级管理员"),
                new SetupRequest.MysqlConfig("db.example.com", 3307, "chelios", "chelios", "secret"),
                new SetupRequest.RedisConfig("redis.example.com", 6380, "redis-secret", 1),
                new SetupRequest.EmailConfig(true, "smtp.example.com", 465, "alert@example.com",
                        "smtp-secret", "from@example.com", List.of("to@example.com"), "SSL"),
                new SetupRequest.ServiceConfig("http://127.0.0.1:8081/api/meta/health", "http://127.0.0.1:8082/api/game/health", "http://127.0.0.1:8093/actuator/health"));
    }
}
