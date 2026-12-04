package com.weather.WeatherToWear.dto;

import com.weather.WeatherToWear.vo.MemberVO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MemberInfoResponse {

    private String member_id;
    private String nickname;
    private String gender;
    private String region_code;
    private LocalDateTime created_at;

    public MemberInfoResponse(MemberVO member) {
        this.member_id = member.getMember_id();
        this.nickname = member.getNickname();
        this.gender = member.getGender();
        this.region_code = member.getRegion_code();
        this.created_at = member.getCreated_at();
    }
}