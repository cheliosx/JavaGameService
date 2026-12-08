package com.chelios.game.admin.deploy;

import com.chelios.game.common.api.BizException;
import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import com.chelios.game.common.mapper.DeployJobMapper;
import com.chelios.game.common.mapper.DeployReleaseMapper;
import com.chelios.game.common.mapper.DeployServerMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 发布任务管理单元测试，覆盖服务匹配与并发任务保护。
 */
@ExtendWith(MockitoExtension.class)
class DeployAdminServiceTest {

    @Mock
    private DeployServerMapper serverMapper;

    @Mock
    private DeployReleaseMapper releaseMapper;

    @Mock
    private DeployJobMapper jobMapper;

    private DeployAdminService service;

    @BeforeEach
    void setUp() {
        service = new DeployAdminService(serverMapper, releaseMapper, jobMapper);
    }

    @Test
    void createJobShouldPersistPendingTask() {
        when(serverMapper.selectById(1L)).thenReturn(server());
        when(releaseMapper.selectById(2L)).thenReturn(release());
        when(jobMapper.selectCount(any())).thenReturn(0L);

        DeployJob job = service.createJob(request());

        assertEquals("PENDING", job.getStatus());
        assertEquals("game", job.getService());
        assertEquals("DEPLOY", job.getJobAction());
    }

    @Test
    void activeJobShouldBlockNewTask() {
        when(serverMapper.selectById(1L)).thenReturn(server());
        when(releaseMapper.selectById(2L)).thenReturn(release());
        when(jobMapper.selectCount(any())).thenReturn(1L);

        BizException error = assertThrows(BizException.class, () -> service.createJob(request()));
        assertEquals("该服务器已有未完成的发布任务", error.getMessage());
    }

    @Test
    void releaseServiceMismatchShouldBeRejected() {
        DeployRelease release = release();
        release.setService("login");
        when(serverMapper.selectById(1L)).thenReturn(server());
        when(releaseMapper.selectById(2L)).thenReturn(release);

        BizException error = assertThrows(BizException.class, () -> service.createJob(request()));
        assertEquals("发布版本与服务类型不匹配", error.getMessage());
    }

    private DeployServer server() {
        DeployServer server = new DeployServer();
        server.setId(1L);
        server.setName("game-1");
        server.setHost("10.0.1.12");
        server.setStatus(1);
        server.setServices("login,game,push");
        server.setWorkDir("/opt/chelios");
        return server;
    }

    private DeployRelease release() {
        DeployRelease release = new DeployRelease();
        release.setId(2L);
        release.setService("game");
        release.setVersion("1.0.0");
        return release;
    }

    private DeployJobRequest request() {
        DeployJobRequest request = new DeployJobRequest();
        request.setTargetId(1L);
        request.setReleaseId(2L);
        request.setService("game");
        request.setHealthUrl("http://10.0.1.12:8082/api/game/health");
        return request;
    }
}
