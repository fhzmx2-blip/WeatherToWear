package com.weather.WeatherToWear.dto;

import lombok.Data;

@Data
public class UpdateMyInfoRequest {

    private String nickname;
    private String gender;
    private String region_code;

    // 비밀번호 변경 시에만 입력
    private String currentPassword;
    private String newPassword;
}