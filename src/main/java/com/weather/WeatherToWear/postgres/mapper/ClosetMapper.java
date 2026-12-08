
package com.weather.WeatherToWear.postgres.mapper;

import com.weather.WeatherToWear.vo.MemberClothingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClosetMapper {
    int insertClothing(MemberClothingVO memberClothingVO);
    List<MemberClothingVO> getMyClothing(@Param("member_id") String member_id, @Param("sort") String sort);
    int deleteClothing(@Param("closet_id") Long closet_id, @Param("member_id") String member_id);
}
