package com.myagent.novelmate.application.dto.response;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType
) {
    public TokenResponse(String accessToken, String refreshToken) {
        this(accessToken, refreshToken, "bearer");
    }
}