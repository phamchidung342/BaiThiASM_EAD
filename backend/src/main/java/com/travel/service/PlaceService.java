package com.travel.service;

import com.travel.dto.PlaceDTO;
import com.travel.dto.ImageDTO;
import com.travel.dto.CommentDTO;
import com.travel.model.Place;
import com.travel.model.User;
import com.travel.repository.PlaceRepository;
import com.travel.repository.UserRepository;
import com.travel.repository.RatingRepository;
import com.travel.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlaceService {
    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Transactional
    public PlaceDTO createPlace(PlaceDTO placeDTO, Long guideId) {
        User guide = userRepository.findById(guideId)
            .orElseThrow(() -> new RuntimeException("Guide not found"));

        Place place = new Place();
        place.setName(placeDTO.getName());
        place.setDescription(placeDTO.getDescription());
        place.setLocation(placeDTO.getLocation());
        place.setCategory(placeDTO.getCategory());
        place.setGuide(guide);

        place = placeRepository.save(place);
        return convertToDTO(place);
    }

    @Transactional
    public PlaceDTO updatePlace(Long id, PlaceDTO placeDTO, Long guideId) {
        Place place = placeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Place not found"));

        if (!place.getGuide().getId().equals(guideId)) {
            throw new RuntimeException("Unauthorized: You can only update your own places");
        }

        place.setName(placeDTO.getName());
        place.setDescription(placeDTO.getDescription());
        place.setLocation(placeDTO.getLocation());
        place.setCategory(placeDTO.getCategory());

        place = placeRepository.save(place);
        return convertToDTO(place);
    }

    @Transactional
    public void deletePlace(Long id, Long guideId) {
        Place place = placeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Place not found"));

        if (!place.getGuide().getId().equals(guideId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own places");
        }

        placeRepository.delete(place);
    }

    public PlaceDTO getPlaceById(Long id) {
        Place place = placeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Place not found"));
        return convertToDTO(place);
    }

    public List<PlaceDTO> getAllPlaces() {
        return placeRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<PlaceDTO> searchPlaces(String keyword) {
        return placeRepository.searchPlaces(keyword).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<PlaceDTO> getPlacesByGuide(Long guideId) {
        return placeRepository.findByGuideId(guideId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private PlaceDTO convertToDTO(Place place) {
        PlaceDTO dto = new PlaceDTO();
        dto.setId(place.getId());
        dto.setName(place.getName());
        dto.setDescription(place.getDescription());
        dto.setLocation(place.getLocation());
        dto.setCategory(place.getCategory());
        dto.setGuideId(place.getGuide().getId());
        dto.setGuideUsername(place.getGuide().getUsername());
        dto.setCreatedAt(place.getCreatedAt());

        // Convert images
        if (place.getImages() != null) {
            dto.setImages(place.getImages().stream()
                .map(img -> {
                    ImageDTO imgDTO = new ImageDTO();
                    imgDTO.setId(img.getId());
                    imgDTO.setUrl(img.getUrl());
                    imgDTO.setCaption(img.getCaption());
                    imgDTO.setPlaceId(img.getPlace().getId());
                    if (img.getRatings() != null && !img.getRatings().isEmpty()) {
                        imgDTO.setAverageRating(img.getRatings().stream()
                            .mapToInt(r -> r.getScore())
                            .average().orElse(0.0));
                        imgDTO.setTotalRatings(img.getRatings().size());
                    }
                    if (img.getComments() != null) {
                        imgDTO.setTotalComments(img.getComments().size());
                    }
                    return imgDTO;
                })
                .collect(Collectors.toList()));
        }

        // Convert comments
        if (place.getComments() != null) {
            dto.setComments(place.getComments().stream()
                .map(comment -> {
                    CommentDTO commentDTO = new CommentDTO();
                    commentDTO.setId(comment.getId());
                    commentDTO.setContent(comment.getContent());
                    commentDTO.setUserId(comment.getUser().getId());
                    commentDTO.setUsername(comment.getUser().getUsername());
                    commentDTO.setPlaceId(comment.getPlace().getId());
                    commentDTO.setCreatedAt(comment.getCreatedAt());
                    return commentDTO;
                })
                .collect(Collectors.toList()));
        }

        // Calculate average rating
        if (place.getRatings() != null && !place.getRatings().isEmpty()) {
            dto.setAverageRating(place.getRatings().stream()
                .mapToInt(r -> r.getScore())
                .average().orElse(0.0));
            dto.setTotalRatings(place.getRatings().size());
        }

        if (place.getComments() != null) {
            dto.setTotalComments(place.getComments().size());
        }

        return dto;
    }
}

