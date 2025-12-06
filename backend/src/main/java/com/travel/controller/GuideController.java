package com.travel.controller;

import com.travel.dto.PlaceDTO;
import com.travel.dto.ImageDTO;
import com.travel.security.JwtUtil;
import com.travel.service.PlaceService;
import com.travel.service.ImageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guides")
@CrossOrigin(origins = "*")
public class GuideController {
    @Autowired
    private PlaceService placeService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping("/places")
    public ResponseEntity<List<PlaceDTO>> getMyPlaces(HttpServletRequest request) {
        try {
            Long guideId = getUserIdFromRequest(request);
            return ResponseEntity.ok(placeService.getPlacesByGuide(guideId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/places/{placeId}/images")
    public ResponseEntity<ImageDTO> addImage(@PathVariable Long placeId, @RequestBody ImageDTO imageDTO, HttpServletRequest request) {
        try {
            Long guideId = getUserIdFromRequest(request);
            ImageDTO created = imageService.createImage(imageDTO, placeId, guideId);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/images/{id}")
    public ResponseEntity<ImageDTO> updateImage(@PathVariable Long id, @RequestBody ImageDTO imageDTO, HttpServletRequest request) {
        try {
            Long guideId = getUserIdFromRequest(request);
            ImageDTO updated = imageService.updateImage(id, imageDTO, guideId);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/images/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long guideId = getUserIdFromRequest(request);
            imageService.deleteImage(id, guideId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

