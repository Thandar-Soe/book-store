package com.example.book.controller.api;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.book.domain.Book;
import com.example.book.dto.request.BookRequest;
import com.example.book.dto.response.BookResponse;
import com.example.book.service.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class AdminBookApiController {

    private final BookService bookService;

    public AdminBookApiController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@Valid @RequestPart("book") BookRequest request,
                                   @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        Book saved = bookService.save(request.toBook(), image);
        if (request.categoryIds() != null) {
            saved = bookService.setCategories(saved.getId(), request.categoryIds());
        }
        return BookResponse.from(saved);
    }

    @PutMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        Book updated = bookService.update(id, request.toBook());
        if (request.categoryIds() != null) {
            updated = bookService.setCategories(updated.getId(), request.categoryIds());
        }
        return BookResponse.from(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
    }
}