package com.travel.service;

import com.travel.dto.RatingDTO;
import com.travel.model.Rating;
import com.travel.model.User;
import com.travel.model.Place;
import com.travel.model.Image;
import com.travel.repository.RatingRepository;
import com.travel.repository.UserRepository;
import com.travel.repository.PlaceRepository;
import com.travel.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {
    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Transactional
    public RatingDTO createOrUpdateRating(RatingDTO ratingDTO, Long userId) {
        if (ratingDTO.getScore() < 1 || ratingDTO.getScore() > 5) {
            throw new RuntimeException("Rating score must be between 1 and 5");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Rating rating = null;

        if (ratingDTO.getPlaceId() != null) {
            Place place = placeRepository.findById(ratingDTO.getPlaceId())
                .orElseThrow(() -> new RuntimeException("Place not found"));

            rating = ratingRepository.findByUserIdAndPlaceId(userId, ratingDTO.getPlaceId())
                .orElse(new Rating());

            rating.setUser(user);
            rating.setPlace(place);
            rating.setScore(ratingDTO.getScore());
        } else if (ratingDTO.getImageId() != null) {
            Image image = imageRepository.findById(ratingDTO.getImageId())
                .orElseThrow(() -> new RuntimeException("Image not found"));

            rating = ratingRepository.findByUserIdAndImageId(userId, ratingDTO.getImageId())
                .orElse(new Rating());

            rating.setUser(user);
            rating.setImage(image);
            rating.setScore(ratingDTO.getScore());
        } else {
            throw new RuntimeException("Either placeId or imageId must be provided");
        }

        rating = ratingRepository.save(rating);
        return convertToDTO(rating);
    }

    @Transactional
    public void deleteRating(Long id, Long userId) {
        Rating rating = ratingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Rating not found"));

        if (!rating.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own ratings");
        }

        ratingRepository.delete(rating);
    }

    public List<RatingDTO> getRatingsByPlace(Long placeId) {
        return ratingRepository.findByPlaceId(placeId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<RatingDTO> getRatingsByImage(Long imageId) {
        return ratingRepository.findByImageId(imageId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private RatingDTO convertToDTO(Rating rating) {
        RatingDTO dto = new RatingDTO();
        dto.setId(rating.getId());
        dto.setScore(rating.getScore());
        dto.setUserId(rating.getUser().getId());
        dto.setUsername(rating.getUser().getUsername());
        dto.setCreatedAt(rating.getCreatedAt());

        if (rating.getPlace() != null) {
            dto.setPlaceId(rating.getPlace().getId());
        }
        if (rating.getImage() != null) {
            dto.setImageId(rating.getImage().getId());
        }

        return dto;
    }
}

