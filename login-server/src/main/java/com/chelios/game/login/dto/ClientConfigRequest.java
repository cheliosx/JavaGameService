package com.chelios.game.login.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

/**
 * 客户端启动配置请求。字段均可选，未传时由默认规则兜底。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientConfigRequest {

    @Size(max = 32, message = "渠道过长")
    private String channel;

    @Size(max = 32, message = "平台过长")
    private String platform;

    @Size(max = 64, message = "推广码过长")
    private String promoCode;

    @Size(max = 64, message = "推广渠道过长")
    private String promoChannel;

    @Size(max = 32, message = "客户端版本过长")
    private String appVersion;

    @Size(max = 64, message = "设备标识过长")
    private String deviceId;

    /** 预留扩展参数，后续匹配规则时可继续使用。 */
    private Map<String, String> extra;
}
