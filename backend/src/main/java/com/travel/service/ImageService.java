package com.travel.service;

import com.travel.dto.ImageDTO;
import com.travel.model.Image;
import com.travel.model.Place;
import com.travel.repository.ImageRepository;
import com.travel.repository.PlaceRepository;
import com.travel.repository.RatingRepository;
import com.travel.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ImageService {
    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Transactional
    public ImageDTO createImage(ImageDTO imageDTO, Long placeId, Long guideId) {
        Place place = placeRepository.findById(placeId)
            .orElseThrow(() -> new RuntimeException("Place not found"));

        if (!place.getGuide().getId().equals(guideId)) {
            throw new RuntimeException("Unauthorized: You can only add images to your own places");
        }

        Image image = new Image();
        image.setUrl(imageDTO.getUrl());
        image.setCaption(imageDTO.getCaption());
        image.setPlace(place);

        image = imageRepository.save(image);
        return convertToDTO(image);
    }

    @Transactional
    public ImageDTO updateImage(Long id, ImageDTO imageDTO, Long guideId) {
        Image image = imageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!image.getPlace().getGuide().getId().equals(guideId)) {
            throw new RuntimeException("Unauthorized: You can only update images of your own places");
        }

        image.setUrl(imageDTO.getUrl());
        image.setCaption(imageDTO.getCaption());

        image = imageRepository.save(image);
        return convertToDTO(image);
    }

    @Transactional
    public void deleteImage(Long id, Long guideId) {
        Image image = imageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!image.getPlace().getGuide().getId().equals(guideId)) {
            throw new RuntimeException("Unauthorized: You can only delete images of your own places");
        }

        imageRepository.delete(image);
    }

    public ImageDTO getImageById(Long id) {
        Image image = imageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Image not found"));
        return convertToDTO(image);
    }

    public List<ImageDTO> getImagesByPlace(Long placeId) {
        return imageRepository.findByPlaceId(placeId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private ImageDTO convertToDTO(Image image) {
        ImageDTO dto = new ImageDTO();
        dto.setId(image.getId());
        dto.setUrl(image.getUrl());
        dto.setCaption(image.getCaption());
        dto.setPlaceId(image.getPlace().getId());

        if (image.getRatings() != null && !image.getRatings().isEmpty()) {
            dto.setAverageRating(image.getRatings().stream()
                .mapToInt(r -> r.getScore())
                .average().orElse(0.0));
            dto.setTotalRatings(image.getRatings().size());
        }

        if (image.getComments() != null) {
            dto.setTotalComments(image.getComments().size());
        }

        return dto;
    }
}

