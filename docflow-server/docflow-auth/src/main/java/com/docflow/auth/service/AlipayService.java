package com.docflow.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class AlipayService {

    @Value("${docflow.alipay.app-id:}")
    private String appId;

    public String buildAuthUrl(String redirectUri) {
        return "https://openauth.alipay.com/oauth2/publicAppAuthorize.htm"
                + "?app_id=" + appId
                + "&redirect_uri=" + redirectUri
                + "&scope=auth_user";
    }

    public Map<String, Object> getUserInfo(String authCode) {
        log.info("Alipay OAuth2 login with auth_code: {} (mock)", authCode);
        return Map.of(
                "userId", "alipay_" + authCode,
                "nickname", "支付宝用户",
                "avatar", ""
        );
    }
}
