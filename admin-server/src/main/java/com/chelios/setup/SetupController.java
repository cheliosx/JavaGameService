package com.chelios.setup;

import com.chelios.game.common.api.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 首次初始化接口。所有写操作都需要控制台打印的一次性令牌。
 */
@RestController
@RequestMapping("/api/setup")
@RequiredArgsConstructor
public class SetupController {

    public static final String SETUP_TOKEN_HEADER = "X-Setup-Token";

    private final SetupService setupService;
    private final SetupTokenService tokenService;
    private final BootstrapConfigStore configStore;

    @GetMapping("/status")
    public ApiResult<Map<String, Object>> status() {
        boolean initialized = configStore.isInitialized();
        return ApiResult.ok(Map.of(
                "required", !initialized,
                "initialized", initialized,
                "mode", "setup"));
    }

    @PostMapping("/test/mysql")
    public ApiResult<Void> testMysql(@RequestHeader(value = SETUP_TOKEN_HEADER, required = false) String token,
                                     @RequestBody SetupRequest.MysqlConfig config) {
        verifyToken(token);
        setupService.testMysql(config);
        return ApiResult.ok();
    }

    @PostMapping("/test/redis")
    public ApiResult<Void> testRedis(@RequestHeader(value = SETUP_TOKEN_HEADER, required = false) String token,
                                     @RequestBody SetupRequest.RedisConfig config) {
        verifyToken(token);
        setupService.testRedis(config);
        return ApiResult.ok();
    }

    @PostMapping("/test/email")
    public ApiResult<Void> testEmail(@RequestHeader(value = SETUP_TOKEN_HEADER, required = false) String token,
                                     @RequestBody SetupRequest.EmailConfig config) {
        verifyToken(token);
        setupService.testEmail(config);
        return ApiResult.ok();
    }

    @PostMapping("/complete")
    public ApiResult<SetupService.SetupResult> complete(
            @RequestHeader(value = SETUP_TOKEN_HEADER, required = false) String token,
            @RequestBody SetupRequest request) {
        verifyToken(token);
        return ApiResult.ok(setupService.complete(request));
    }

    private void verifyToken(String token) {
        if (!tokenService.verify(token)) {
            throw new SetupException("初始化令牌无效，请查看 admin-server 启动控制台");
        }
    }
}
