package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.config.JwtTokenProvider;
import com.weather.WeatherToWear.dto.*;
import com.weather.WeatherToWear.mapper.MemberMapper;
import com.weather.WeatherToWear.vo.MemberVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    private static final String MEMBER_ID_PATTERN = "^[a-zA-Z0-9]{3,10}$";
    private static final String PASSWORD_PATTERN = "^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?`~]{4,18}$";


    @Override
    public MemberVO findByMemberId(String memberId) {
        return memberMapper.findByMemberId(memberId);
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        MemberVO member = memberMapper.findByMemberId(loginRequest.getMember_id());
        if (member == null ||
                !passwordEncoder.matches(loginRequest.getPassword(), member.getPassword())) {
            throw new BadCredentialsException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        String accessToken = jwtTokenProvider.createAccessToken(member.getMember_id());

        return new LoginResponse(accessToken, member.getMember_id(),member.getNickname(), member.getRegion_code());
    }

    @Override
    public void signup(SignupRequest signupRequest) {

        String memberId = signupRequest.getMember_id();
        String password = signupRequest.getPassword();
        String nickname = signupRequest.getNickname();
        String gender = signupRequest.getGender();
        String regionCode = signupRequest.getRegion_code();

        if (memberId == null || !memberId.matches(MEMBER_ID_PATTERN)) {
            throw new IllegalArgumentException("아이디는 영문과 숫자를 사용해 3~10자로 입력해 주세요.");
        }
        if (password == null || !password.matches(PASSWORD_PATTERN)) {
            throw new IllegalArgumentException("비밀번호는 영문, 숫자, 특수문자를 사용해 4~18자로 입력해 주세요.");
        }
        if (nickname == null || nickname.isBlank() || nickname.length() > 10) {
            throw new IllegalArgumentException("닉네임은 1~10자로 입력해 주세요.");
        }
        if (memberMapper.findByMemberId(memberId) != null) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        if (gender == null || gender.isBlank()) {
            throw new IllegalArgumentException("성별을 선택해 주세요.");
        }
        if (regionCode == null || regionCode.isBlank()) {
            throw new IllegalArgumentException("지역을 선택해 주세요.");
        }

        String encodedPassword = passwordEncoder.encode(password);

        MemberVO member = new MemberVO();
        member.setMember_id(memberId);
        member.setPassword(encodedPassword);
        member.setNickname(nickname);
        member.setGender(signupRequest.getGender());
        member.setRegion_code(regionCode);

        memberMapper.insertMember(member);
    }

    @Override
    public void withdraw(String memberId) {
        int result = memberMapper.deleteMember(memberId);

        if (result == 0) {
            throw new IllegalArgumentException("탈퇴할 회원 정보를 찾을 수 없습니다.");
        }
    }

    @Override
    public MemberInfoResponse getMyInfo(String memberId) {
        MemberVO member = memberMapper.findByMemberId(memberId);

        if (member == null) {
            throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
        }

        return new MemberInfoResponse(member);
    }

    @Override
    public void updateMyInfo(UpdateMyInfoRequest request, String memberId) {

        if (request.getNickname() == null ||
                request.getNickname().isBlank() ||
                request.getNickname().length() > 10) {
            throw new IllegalArgumentException("닉네임은 1~10자로 입력해 주세요.");
        }

        if (request.getGender() == null || request.getGender().isBlank()) {
            throw new IllegalArgumentException("성별을 선택해 주세요.");
        }

        if (request.getRegion_code() == null || request.getRegion_code().isBlank()) {
            throw new IllegalArgumentException("지역을 선택해 주세요.");
        }

        MemberVO member = new MemberVO();
        member.setNickname(request.getNickname());
        member.setGender(request.getGender());
        member.setRegion_code(request.getRegion_code());

        String currentPassword = request.getCurrentPassword();
        String newPassword = request.getNewPassword();

        // 비밀번호 변경을 요청한 경우에만 검증
        if ((currentPassword != null && !currentPassword.isBlank()) ||
                (newPassword != null && !newPassword.isBlank())) {

            if (currentPassword == null || currentPassword.isBlank()) {
                throw new IllegalArgumentException("현재 비밀번호를 입력해 주세요.");
            }

            MemberVO existingMember = memberMapper.findByMemberId(memberId);

            if (existingMember == null) {
                throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
            }

            // 현재 비밀번호 확인
            if (!passwordEncoder.matches(currentPassword, existingMember.getPassword())) {
                throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
            }

            // 새 비밀번호 검증
            if (newPassword == null || !newPassword.matches(PASSWORD_PATTERN)) {
                throw new IllegalArgumentException("새 비밀번호는 영문, 숫자, 특수문자를 사용해 4~18자로 입력해 주세요.");
            }

            if (passwordEncoder.matches(newPassword, existingMember.getPassword())) {
                throw new IllegalArgumentException("기존 비밀번호와 다른 비밀번호를 입력해 주세요.");
            }

            member.setPassword(passwordEncoder.encode(newPassword));
        }

        member.setMember_id(memberId);

        int result = memberMapper.updateMyInfo(member);

        if (result == 0) {
            throw new IllegalArgumentException("회원정보 수정에 실패했습니다.");
        }
    }
}