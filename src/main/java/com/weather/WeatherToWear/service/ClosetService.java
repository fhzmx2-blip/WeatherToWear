
package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.vo.MemberClothingVO;

import java.util.List;

public interface ClosetService {
    void insertClothing(MemberClothingVO memberClothingVO, String memberId);
    List<MemberClothingVO> getMyClothing(String memberId, String sort);
    void deleteClothing(Long closetId, String memberId);
}
