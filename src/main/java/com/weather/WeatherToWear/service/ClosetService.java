
package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.vo.MemberClothingVO;

import java.util.List;
import java.util.Map;

public interface ClosetService {
    void insertClothing(MemberClothingVO memberClothingVO, String memberId);
    List<MemberClothingVO> getMyClothing(String memberId, String sort);
    void deleteClothing(Long closetId, String memberId);

    Map<String, Object> getMyClothingPage(String memberId, String sort, int page);

    List<MemberClothingVO> searchSimilarClothing(String memberId, List<Float> embedding, int limit);
}
