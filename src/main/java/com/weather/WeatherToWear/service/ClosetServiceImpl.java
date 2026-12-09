
package com.weather.WeatherToWear.service;

import com.weather.WeatherToWear.postgres.mapper.ClosetMapper;
import com.weather.WeatherToWear.vo.MemberClothingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ClosetServiceImpl implements ClosetService {
    private final ClosetMapper closetMapper;
    private final EmbeddingService embeddingService;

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

        String embeddingText = memberClothingVO.getClothing_name();

        if (memberClothingVO.getDescription() != null &&
                !memberClothingVO.getDescription().isBlank()) {
            embeddingText += " " + memberClothingVO.getDescription();
        }

        List<Float> embedding = embeddingService.generateEmbedding(
                embeddingText,
                "RETRIEVAL_DOCUMENT"
        );

        memberClothingVO.setEmbedding(embedding);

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


    @Override
    public List<MemberClothingVO> searchSimilarClothing(String memberId, List<Float> embedding, int limit) {

        if (embedding == null || embedding.isEmpty()) {
            throw new IllegalArgumentException("검색 임베딩이 비어 있습니다.");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("검색 개수는 1 이상이어야 합니다.");
        }

        return closetMapper.searchSimilarClothing(memberId, embedding, limit);
    }


    @Override
    public Map<String, Object> getMyClothingPage(String memberId, String sort, int page) {

        if (sort == null ||
                !List.of("category", "name", "date").contains(sort)) {
            sort = "date";
        }

        int pageSize = 10;
        int blockSize = 10;
        int totalCount = closetMapper.countMyClothing(memberId);

        int[] pageInfo = pagination(page, pageSize, blockSize, totalCount);

        List<MemberClothingVO> list = closetMapper.getMyClothingPage(
                memberId, sort, pageSize, pageInfo[4]
        );

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", list);
        result.put("currentPage", pageInfo[0]);
        result.put("totalPage", pageInfo[1]);
        result.put("startPage", pageInfo[2]);
        result.put("endPage", pageInfo[3]);

        return result;
    }

    private int[] pagination(int page, int pageSize, int blockSize, int totalCount) {
        int totalPage = (totalCount + pageSize - 1) / pageSize;

        int currentPage = page;
        if (currentPage < 1) {
            currentPage = 1;
        }
        if (totalPage > 0 && currentPage > totalPage) {
            currentPage = totalPage;
        }

        int startPage = ((currentPage - 1) / blockSize) * blockSize + 1;

        int endPage = startPage + blockSize - 1;
        if (endPage > totalPage) {
            endPage = totalPage;
        }

        int offset = (currentPage - 1) * pageSize;

        return new int[]{currentPage, totalPage, startPage, endPage, offset};
    }
}
