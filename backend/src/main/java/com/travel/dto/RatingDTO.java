package com.travel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RatingDTO {
    private Long id;
    private Integer score;
    private Long userId;
    private String username;
    private Long placeId;
    private Long imageId;
    private LocalDateTime createdAt;
}

