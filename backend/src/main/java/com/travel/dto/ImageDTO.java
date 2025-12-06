package com.travel.dto;

import lombok.Data;

@Data
public class ImageDTO {
    private Long id;
    private String url;
    private String caption;
    private Long placeId;
    private Double averageRating;
    private Integer totalRatings;
    private Integer totalComments;
}

