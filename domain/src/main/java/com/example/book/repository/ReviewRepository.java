package com.example.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.book.domain.Book;
import com.example.book.domain.Review;
import com.example.book.domain.User;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByBookOrderByCreatedAtDesc(Book book);
    Optional<Review> findByBookAndUser(Book book, User user);
    boolean existsByBookAndUser(Book book, User user);
}
