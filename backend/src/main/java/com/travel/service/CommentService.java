package com.travel.service;

import com.travel.dto.CommentDTO;
import com.travel.model.Comment;
import com.travel.model.User;
import com.travel.model.Place;
import com.travel.model.Image;
import com.travel.repository.CommentRepository;
import com.travel.repository.UserRepository;
import com.travel.repository.PlaceRepository;
import com.travel.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Transactional
    public CommentDTO createComment(CommentDTO commentDTO, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = new Comment();
        comment.setContent(commentDTO.getContent());
        comment.setUser(user);

        if (commentDTO.getPlaceId() != null) {
            Place place = placeRepository.findById(commentDTO.getPlaceId())
                .orElseThrow(() -> new RuntimeException("Place not found"));
            comment.setPlace(place);
        }

        if (commentDTO.getImageId() != null) {
            Image image = imageRepository.findById(commentDTO.getImageId())
                .orElseThrow(() -> new RuntimeException("Image not found"));
            comment.setImage(image);
        }

        comment = commentRepository.save(comment);
        return convertToDTO(comment);
    }

    @Transactional
    public CommentDTO updateComment(Long id, CommentDTO commentDTO, Long userId) {
        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only update your own comments");
        }

        comment.setContent(commentDTO.getContent());
        comment = commentRepository.save(comment);
        return convertToDTO(comment);
    }

    @Transactional
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    public List<CommentDTO> getCommentsByPlace(Long placeId) {
        return commentRepository.findByPlaceId(placeId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<CommentDTO> getCommentsByImage(Long imageId) {
        return commentRepository.findByImageId(imageId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private CommentDTO convertToDTO(Comment comment) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setUserId(comment.getUser().getId());
        dto.setUsername(comment.getUser().getUsername());
        dto.setCreatedAt(comment.getCreatedAt());

        if (comment.getPlace() != null) {
            dto.setPlaceId(comment.getPlace().getId());
        }
        if (comment.getImage() != null) {
            dto.setImageId(comment.getImage().getId());
        }

        return dto;
    }
}

