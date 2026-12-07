package com.chelios.game.common.api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 统一响应与分页响应模型单元测试，覆盖成功、失败与空记录归一化。
 */
class ApiResultTest {

    @Test
    void okShouldCarryDataAndSuccessCode() {
        ApiResult<String> result = ApiResult.ok("payload");
        assertEquals(ErrorCode.SUCCESS.getCode(), result.code());
        assertEquals("ok", result.message());
        assertEquals("payload", result.data());
        assertTrue(result.timestamp() > 0);
    }

    @Test
    void failShouldUseErrorCodeAndMessage() {
        ApiResult<Void> result = ApiResult.fail(ErrorCode.PARAM_INVALID, "参数错误");
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), result.code());
        assertEquals("参数错误", result.message());
        assertNull(result.data());
    }

    @Test
    void pageResultShouldNormalizeNullRecords() {
        PageResult<String> result = PageResult.of(0, 1, 10, null);
        assertEquals(0, result.total());
        assertEquals(List.of(), result.records());
    }
}
