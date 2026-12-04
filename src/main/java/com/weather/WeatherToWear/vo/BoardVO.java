package com.weather.WeatherToWear.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BoardVO {

    private Long board_id;
    //아래는 게시판 표시용 board_number
    private Long board_number;
    private String member_id;
    private String nickname;
    private String title;
    private String content;
    private int view_count;

    private String image_url;
    private String image_public_id;
    private Long image_size;

    private LocalDateTime created_at;
    private LocalDateTime updated_at;
}