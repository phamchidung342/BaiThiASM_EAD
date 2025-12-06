package com.travel.controller;

import com.travel.dto.RatingDTO;
import com.travel.security.JwtUtil;
import com.travel.service.RatingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "*")
public class RatingController {
    @Autowired
    private RatingService ratingService;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping("/place/{placeId}")
    public ResponseEntity<List<RatingDTO>> getRatingsByPlace(@PathVariable Long placeId) {
        return ResponseEntity.ok(ratingService.getRatingsByPlace(placeId));
    }

    @GetMapping("/image/{imageId}")
    public ResponseEntity<List<RatingDTO>> getRatingsByImage(@PathVariable Long imageId) {
        return ResponseEntity.ok(ratingService.getRatingsByImage(imageId));
    }

    @PostMapping
    public ResponseEntity<RatingDTO> createOrUpdateRating(@RequestBody RatingDTO ratingDTO, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            RatingDTO result = ratingService.createOrUpdateRating(ratingDTO, userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            ratingService.deleteRating(id, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

