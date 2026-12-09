
package com.weather.WeatherToWear.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MemberClothingVO {
    private Long closet_id;
    private String member_id;
    private String category_code;
    private String clothing_name;
    private String description;
    private LocalDateTime created_at;

    //ai embedding 용도
    private List<Float> embedding;
}
