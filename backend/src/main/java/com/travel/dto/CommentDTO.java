package com.travel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long id;
    private String content;
    private Long userId;
    private String username;
    private Long placeId;
    private Long imageId;
    private LocalDateTime createdAt;
}

