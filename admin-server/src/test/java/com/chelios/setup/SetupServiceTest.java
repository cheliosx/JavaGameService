package com.chelios.setup;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 初始化服务参数校验测试，确保无效配置在触碰数据库前被拒绝。
 */
class SetupServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void nullRequestShouldBeRejected() {
        SetupService service = new SetupService(new BootstrapConfigStore(tempDir));
        SetupException error = assertThrows(SetupException.class, () -> service.complete(null));
        assertEquals("管理员、MySQL、Redis 配置不能为空", error.getMessage());
    }

    @Test
    void invalidAdminUsernameShouldBeRejected() {
        SetupService service = new SetupService(new BootstrapConfigStore(tempDir));
        SetupRequest request = new SetupRequest(
                new SetupRequest.AdminAccount("ab", "password123", "管理员"),
                new SetupRequest.MysqlConfig("127.0.0.1", 3306, "chelios", "chelios", "secret"),
                new SetupRequest.RedisConfig("127.0.0.1", 6379, "", 0),
                new SetupRequest.EmailConfig(false, "", 465, "", "", "", null, "SSL"),
                new SetupRequest.ServiceConfig("http://127.0.0.1:8081/api/meta/health", "http://127.0.0.1:8082/api/game/health", "http://127.0.0.1:8093/actuator/health"));

        SetupException error = assertThrows(SetupException.class, () -> service.complete(request));
        assertEquals("管理员用户名需为 4-32 位字母、数字或下划线", error.getMessage());
    }

    @Test
    void disabledEmailShouldNotBeTestable() {
        SetupService service = new SetupService(new BootstrapConfigStore(tempDir));
        SetupException error = assertThrows(SetupException.class,
                () -> service.testEmail(new SetupRequest.EmailConfig(false, "", 465, "", "", "", null, "SSL")));
        assertEquals("请先启用邮件告警", error.getMessage());
    }
}
