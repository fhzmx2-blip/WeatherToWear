package com.weather.WeatherToWear.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String accessToken;
    private String member_id;
    private String nickname;
    private String region_code;

    public LoginResponse(
            String accessToken,
            String member_id,
            String nickname,
            String region_code
    ) {
        this.accessToken = accessToken;
        this.member_id = member_id;
        this.nickname = nickname;
        this.region_code = region_code;
    }
}