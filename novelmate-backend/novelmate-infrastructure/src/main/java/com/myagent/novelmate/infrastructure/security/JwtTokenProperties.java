package com.myagent.novelmate.infrastructure.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "app.jwt")
public class JwtTokenProperties {

    private String secretKey = "your-secret-key-change-in-production-minimum-256-bits";

    private Duration accessTokenExpiration = Duration.ofDays(1);

    private Duration refreshTokenExpiration = Duration.ofDays(7);
}