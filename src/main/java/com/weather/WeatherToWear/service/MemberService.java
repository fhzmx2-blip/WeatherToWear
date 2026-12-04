package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.dto.*;
import com.weather.WeatherToWear.vo.MemberVO;

public interface MemberService {
    MemberVO findByMemberId(String memberId);
    public LoginResponse login(LoginRequest loginRequest);
    void signup(SignupRequest signupRequest);
    void withdraw(String memberId);

    MemberInfoResponse getMyInfo(String memberId);
    void updateMyInfo(UpdateMyInfoRequest request, String memberId);
}