package com.chelios.game.deployworker;

import com.chelios.game.common.entity.DeployJob;
import com.chelios.game.common.entity.DeployRelease;
import com.chelios.game.common.entity.DeployServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ansible 参数生成单元测试，覆盖 inventory、extra-vars 与输入白名单。
 */
class DeployCommandFactoryTest {

    @TempDir
    Path tempDir;

    @Test
    void prepareShouldGenerateInventoryAndVariables() throws Exception {
        Path key = tempDir.resolve("game-1.pem");
        Files.writeString(key, "dummy");
        DeployCommandFactory factory = factory();

        DeployCommandFactory.PreparedDeploy prepared = factory.prepare(job("game"), server(), release(), tempDir.resolve("job"));

        String inventory = Files.readString(prepared.inventory());
        String vars = Files.readString(prepared.vars());
        assertTrue(inventory.contains("ansible_host=10.0.1.12"));
        assertTrue(inventory.contains(key.toString()));
        assertTrue(vars.contains("\"version\":\"1.0.0\""));
        assertTrue(vars.contains("\"service_unit\":\"chelios-game\""));
    }

    @Test
    void unsupportedServiceShouldBeRejected() throws Exception {
        Path key = tempDir.resolve("game-1.pem");
        Files.writeString(key, "dummy");
        DeployCommandFactory factory = factory();

        assertThrows(Exception.class, () -> factory.prepare(job("admin"), server(), release(), tempDir.resolve("job")));
    }

    private DeployCommandFactory factory() {
        DeployWorkerProperties properties = new DeployWorkerProperties();
        properties.setSshKeyDir(tempDir.toString());
        properties.setServiceUnitPrefix("chelios-");
        return new DeployCommandFactory(properties);
    }

    private DeployJob job(String service) {
        DeployJob job = new DeployJob();
        job.setId(1L);
        job.setService(service);
        job.setHealthUrl("http://10.0.1.12:8082/api/game/health");
        return job;
    }

    private DeployServer server() {
        DeployServer server = new DeployServer();
        server.setHost("10.0.1.12");
        server.setSshPort(22);
        server.setDeployUser("deploy");
        server.setSshKeyName("game-1.pem");
        server.setServices("login,game,push");
        server.setWorkDir("/opt/chelios");
        server.setStatus(1);
        return server;
    }

    private DeployRelease release() {
        DeployRelease release = new DeployRelease();
        release.setVersion("1.0.0");
        release.setArtifactUrl("https://oss.example.com/game-1.0.0.jar");
        release.setSha256("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        return release;
    }
}
