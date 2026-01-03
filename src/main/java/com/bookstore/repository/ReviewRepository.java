package com.bookstore.repository;

import com.bookstore.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByBookIdOrderByCreatedAtDesc(UUID bookId);
    List<Review> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Review> findByBookIdAndUserId(UUID bookId, UUID userId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.bookId = :bookId")
    Double findAverageRatingByBookId(@Param("bookId") UUID bookId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.bookId = :bookId")
    Long countByBookId(@Param("bookId") UUID bookId);
}

