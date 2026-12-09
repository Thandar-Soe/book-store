package com.example.book.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.domain.Book;
import com.example.book.domain.Review;
import com.example.book.domain.User;
import com.example.book.dto.ReviewRequest;
import com.example.book.dto.ReviewResponse;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.BookRepository;
import com.example.book.repository.ReviewRepository;
import com.example.book.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         BookRepository bookRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getBookReviews(Long bookId) {
        Book book = getBook(bookId);
        return reviewRepository.findByBookOrderByCreatedAtDesc(book).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse saveReview(String username, Long bookId, ReviewRequest request) {
        Book book = getBook(bookId);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Review review = reviewRepository.findByBookAndUser(book, user)
                .orElseGet(Review::new);
        review.setBook(book);
        review.setUser(user);
        review.setRating(request.getRating());
        review.setComment(request.getComment().trim());

        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(String username, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));

        if (!review.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("You cannot delete another user's review.");
        }
        reviewRepository.delete(review);
    }

    private Book getBook(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getUser().getUsername(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
