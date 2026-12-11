package com.example.book.dto.response;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.example.book.domain.Book;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        Integer stock,
        boolean available,
        BigDecimal price,
        String imageUrl,
        List<CategoryResponse> categories
) {
    public static BookResponse from(Book book) {
        List<CategoryResponse> categories = book.getCategories().stream()
                .map(CategoryResponse::from)
                .sorted(Comparator.comparing(CategoryResponse::name, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getStock(),
                book.isAvailable(),
                book.getPrice(),
                book.getImageUrl(),
                categories
        );
    }
}
