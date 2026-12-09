package com.example.book.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.book.dto.ReviewRequest;
import com.example.book.dto.ReviewResponse;
import com.example.book.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books/{bookId}/reviews")
public class ReviewApiController {

    private final ReviewService reviewService;

    public ReviewApiController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> getReviews(@PathVariable Long bookId) {
        return reviewService.getBookReviews(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse saveReview(@PathVariable Long bookId,
                                     @Valid @RequestBody ReviewRequest request,
                                     Authentication authentication) {
        return reviewService.saveReview(authentication.getName(), bookId, request);
    }

    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long reviewId,
                             Authentication authentication) {
        reviewService.deleteReview(authentication.getName(), reviewId);
    }
}
