package com.weather.WeatherToWear.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String accessToken;
    private String nickname;
    private String region_code;

    public LoginResponse(String accessToken, String nickname, String region_code) {
        this.accessToken = accessToken;
        this.nickname = nickname;
        this.region_code = region_code;
    }
}