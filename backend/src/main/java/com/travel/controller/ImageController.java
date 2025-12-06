package com.travel.controller;

import com.travel.dto.ImageDTO;
import com.travel.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/images")
@CrossOrigin(origins = "*")
public class ImageController {
    @Autowired
    private ImageService imageService;

    @GetMapping("/place/{placeId}")
    public ResponseEntity<List<ImageDTO>> getImagesByPlace(@PathVariable Long placeId) {
        return ResponseEntity.ok(imageService.getImagesByPlace(placeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImageDTO> getImageById(@PathVariable Long id) {
        try {
            ImageDTO image = imageService.getImageById(id);
            return ResponseEntity.ok(image);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

