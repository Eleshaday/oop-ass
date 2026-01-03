package com.bookstore.service;

import com.bookstore.entity.Book;
import com.bookstore.entity.Profile;
import com.bookstore.entity.Review;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.ProfileRepository;
import com.bookstore.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final ProfileRepository profileRepository;

    public List<Review> getReviewsByBookId(UUID bookId) {
        return reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId);
    }

    public List<Review> getReviewsByUserId(UUID userId) {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<Review> getReviewByBookIdAndUserId(UUID bookId, UUID userId) {
        return reviewRepository.findByBookIdAndUserId(bookId, userId);
    }

    public Review createReview(UUID bookId, UUID userId, Integer rating, String title, String content) {
        // Check if review already exists
        Optional<Review> existingReview = reviewRepository.findByBookIdAndUserId(bookId, userId);
        if (existingReview.isPresent()) {
            throw new IllegalStateException("You have already reviewed this book");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        Profile user = profileRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Review review = new Review();
        review.setBook(book);
        review.setUser(user);
        review.setRating(rating);
        review.setTitle(title);
        review.setContent(content);
        review.setIsVerifiedPurchase(false);

        Review savedReview = reviewRepository.save(review);
        updateBookRating(bookId);

        return savedReview;
    }

    public Review updateReview(UUID reviewId, UUID userId, Integer rating, String title, String content) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        if (!review.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only update your own reviews");
        }

        review.setRating(rating);
        review.setTitle(title);
        review.setContent(content);

        Review savedReview = reviewRepository.save(review);
        updateBookRating(review.getBookId());

        return savedReview;
    }

    public void deleteReview(UUID reviewId, UUID userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found"));

        if (!review.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only delete your own reviews");
        }

        UUID bookId = review.getBookId();
        reviewRepository.delete(review);
        updateBookRating(bookId);
    }

    private void updateBookRating(UUID bookId) {
        Double avgRating = reviewRepository.findAverageRatingByBookId(bookId);
        Long totalReviews = reviewRepository.countByBookId(bookId);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        book.setAverageRating(avgRating != null ? 
                BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO);
        book.setTotalReviews(totalReviews != null ? totalReviews.intValue() : 0);

        bookRepository.save(book);
    }
}

