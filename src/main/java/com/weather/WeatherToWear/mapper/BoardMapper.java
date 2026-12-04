package com.weather.WeatherToWear.mapper;

import com.weather.WeatherToWear.vo.BoardVO;
import com.weather.WeatherToWear.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BoardMapper {
    int countBoardList(@Param("searchType") String searchType, @Param("keyword") String keyword, @Param("memberId") String memberId);
    default int countBoardList(String searchType, String keyword) {
        return countBoardList(searchType, keyword, null);
    }
    List<BoardVO> selectBoardList(@Param("searchType") String searchType, @Param("keyword") String keyword,
            @Param("pageSize") int pageSize, @Param("offset") int offset, @Param("memberId") String memberId);
    default List<BoardVO> selectBoardList(
            String searchType, String keyword, int pageSize, int offset
    ) {
        return selectBoardList(searchType, keyword, pageSize, offset, null);
    }
    BoardVO selectBoardDetail(@Param("boardId") Long boardId);
    int insertBoard(BoardVO board);
    int updateBoard(BoardVO board);
    int deleteBoard(@Param("boardId") Long boardId, @Param("memberId") String memberId);
    void updateViewCount(Long board_id);

    int countCommentList(@Param("boardId") Long boardId);
    List<CommentVO> selectCommentList(@Param("boardId") Long boardId, @Param("pageSize") int pageSize, @Param("offset") int offset);
    int insertComment(CommentVO comment);
    int deleteComment(@Param("commentId") Long commentId, @Param("memberId") String memberId);

    int countMyCommentList(@Param("memberId") String memberId);
    List<CommentVO> selectMyCommentList(@Param("memberId") String memberId, @Param("pageSize") int pageSize, @Param("offset") int offset);
}