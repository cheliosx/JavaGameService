package com.chelios.game.admin.control;

import com.chelios.game.admin.config.AdminControlProperties;
import com.chelios.game.admin.config.AdminRuntimeProperties;
import com.chelios.game.common.api.BizException;
import com.chelios.game.common.api.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * 进程托管守卫单元测试，覆盖未知服务、外部进程冲突与 jar 缺失。
 */
@ExtendWith(MockitoExtension.class)
class ServerProcessManagerTest {

    @Mock
    private ServiceHealthMonitor healthMonitor;

    @TempDir
    Path tempDir;

    @Test
    void unknownServiceShouldBeRejected() {
        ServerProcessManager manager = manager();
        BizException error = assertThrows(BizException.class, () -> manager.start("unknown"));
        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
    }

    @Test
    void externallyRunningServiceShouldNotBeStartedAgain() {
        ServerProcessManager manager = manager();
        when(healthMonitor.checkNow("login")).thenReturn(true);

        BizException error = assertThrows(BizException.class, () -> manager.start("login"));
        assertEquals(ErrorCode.PARAM_INVALID, error.getErrorCode());
        assertTrue(error.getMessage().contains("外部进程"));
    }

    @Test
    void missingJarShouldBeRejected() {
        ServerProcessManager manager = manager();
        when(healthMonitor.checkNow("login")).thenReturn(false);

        BizException error = assertThrows(BizException.class, () -> manager.start("login"));
        assertTrue(error.getMessage().contains("jar 不存在"));
    }

    private ServerProcessManager manager() {
        AdminControlProperties properties = new AdminControlProperties();
        properties.setWorkDir(tempDir.toString());
        properties.getLogin().setJar("missing-login.jar");
        return new ServerProcessManager(properties, new AdminRuntimeProperties(), healthMonitor);
    }
}
