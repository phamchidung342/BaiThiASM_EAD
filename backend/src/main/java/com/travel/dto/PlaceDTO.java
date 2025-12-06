package com.travel.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PlaceDTO {
    private Long id;
    private String name;
    private String description;
    private String location;
    private String category;
    private Long guideId;
    private String guideUsername;
    private List<ImageDTO> images;
    private LocalDateTime createdAt;
    private Double averageRating;
    private Integer totalRatings;
    private Integer totalComments;
    private List<CommentDTO> comments;
}

