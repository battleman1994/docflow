package com.docflow.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class WechatService {

    @Value("${docflow.wechat.app-id:}")
    private String appId;

    @Value("${docflow.wechat.app-secret:}")
    private String appSecret;

    public String buildQrConnectUrl(String redirectUri) {
        return "https://open.weixin.qq.com/connect/qrconnect"
                + "?appid=" + appId
                + "&redirect_uri=" + redirectUri
                + "&response_type=code"
                + "&scope=snsapi_login"
                + "&state=STATE#wechat_redirect";
    }

    public Map<String, Object> getUserInfo(String code) {
        log.info("WeChat OAuth2 login with code: {} (mock)", code);
        return Map.of(
                "unionId", "wx_" + code,
                "nickname", "微信用户",
                "avatar", ""
        );
    }
}
