package com.example.book.dto.request;

import java.math.BigDecimal;
import java.util.List;

import com.example.book.domain.Book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        String isbn,
        @NotNull(message = "Price is required") BigDecimal price,
        @NotNull(message = "Stock is required") @Min(value = 0, message = "Stock cannot be negative") Integer stock,
        boolean available,
        List<Long> categoryIds
) {
    public Book toBook() {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPrice(price);
        book.setStock(stock);
        book.setAvailable(available && stock != null && stock > 0);
        return book;
    }
}
