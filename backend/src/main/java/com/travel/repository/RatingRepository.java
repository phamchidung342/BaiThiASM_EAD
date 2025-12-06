package com.travel.repository;

import com.travel.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByPlaceId(Long placeId);
    List<Rating> findByImageId(Long imageId);
    Optional<Rating> findByUserIdAndPlaceId(Long userId, Long placeId);
    Optional<Rating> findByUserIdAndImageId(Long userId, Long imageId);
}

