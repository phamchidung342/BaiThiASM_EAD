package com.travel.controller;

import com.travel.dto.CommentDTO;
import com.travel.security.JwtUtil;
import com.travel.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.extractUserId(token);
    }

    @GetMapping("/place/{placeId}")
    public ResponseEntity<List<CommentDTO>> getCommentsByPlace(@PathVariable Long placeId) {
        return ResponseEntity.ok(commentService.getCommentsByPlace(placeId));
    }

    @GetMapping("/image/{imageId}")
    public ResponseEntity<List<CommentDTO>> getCommentsByImage(@PathVariable Long imageId) {
        return ResponseEntity.ok(commentService.getCommentsByImage(imageId));
    }

    @PostMapping
    public ResponseEntity<CommentDTO> createComment(@RequestBody CommentDTO commentDTO, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            CommentDTO created = commentService.createComment(commentDTO, userId);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentDTO> updateComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            CommentDTO updated = commentService.updateComment(id, commentDTO, userId);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromRequest(request);
            commentService.deleteComment(id, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

