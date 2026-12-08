
package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.postgres.mapper.ClosetMapper;
import com.weather.WeatherToWear.vo.MemberClothingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClosetServiceImpl implements ClosetService {
    private final ClosetMapper closetMapper;

    @Override
    public void insertClothing(MemberClothingVO memberClothingVO, String memberId) {

        if (memberClothingVO.getCategory_code() == null ||
                !List.of("01", "02", "03", "04").contains(memberClothingVO.getCategory_code())) {
            throw new IllegalArgumentException("올바르지 않은 의류 카테고리입니다.");
        }

        if (memberClothingVO.getClothing_name() == null ||
                memberClothingVO.getClothing_name().isBlank()) {
            throw new IllegalArgumentException("의류 이름을 입력해 주세요.");
        }

        if (memberClothingVO.getClothing_name().length() > 100) {
            throw new IllegalArgumentException("의류 이름은 100자 이하로 입력해 주세요.");
        }

        if (memberClothingVO.getDescription() != null &&
                memberClothingVO.getDescription().length() > 500) {
            throw new IllegalArgumentException("의류 설명은 500자 이하로 입력해 주세요.");
        }

        memberClothingVO.setMember_id(memberId);

        int result = closetMapper.insertClothing(memberClothingVO);

        if (result == 0) {
            throw new IllegalArgumentException("의류 등록에 실패했습니다.");
        }
    }

    @Override
    public List<MemberClothingVO> getMyClothing(String memberId, String sort) {

        if (sort == null ||
                !List.of("category", "name", "date").contains(sort)) {
            sort = "date";
        }

        return closetMapper.getMyClothing(memberId, sort);
    }

    @Override
    public void deleteClothing(Long closetId, String memberId) {

        if (closetId == null || closetId <= 0) {
            throw new IllegalArgumentException("존재하지 않는 의류 데이터입니다.");
        }

        int result = closetMapper.deleteClothing(closetId, memberId);

        if (result == 0) {
            throw new IllegalArgumentException("삭제할 의류를 찾을 수 없거나 삭제 권한이 없습니다.");
        }
    }
}
