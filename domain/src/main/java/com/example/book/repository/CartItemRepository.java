package com.example.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.book.domain.Book;
import com.example.book.domain.CartItem;
import com.example.book.domain.User;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserOrderByIdAsc(User user);

    Optional<CartItem> findByUserAndBook(User user, Book book);

    Optional<CartItem> findByIdAndUser(Long id, User user);

    void deleteByUser(User user);

    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.user = :user")
    int sumQuantityByUser(@Param("user") User user);
}
