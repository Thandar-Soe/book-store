package com.example.book.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.book.domain.Book;
import com.example.book.domain.Category;
import com.example.book.exception.ResourceNotFoundException;
import com.example.book.repository.BookRepository;
import com.example.book.repository.CategoryRepository;

import jakarta.transaction.Transactional;

@Service
public class BookService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final Path uploadDir;

    public BookService(BookRepository bookRepository,
                       CategoryRepository categoryRepository,
                       @Value("${app.upload.dir:uploads/books}") String uploadDir) throws IOException {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public List<Book> findAvailableBooks() {
        return bookRepository.findByAvailableTrueAndStockGreaterThan(0);
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    @Transactional
    public Book save(Book book, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String storedPath = storeBookImage(imageFile);
            book.setImageUrl(storedPath);
        }
        return bookRepository.save(book);
    }

    private String storeBookImage(MultipartFile imageFile) throws IOException {
        String contentType = imageFile.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported image type. Allowed: JPEG, PNG, WebP.");
        }

        String extension = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };

        String fileName = UUID.randomUUID() + extension;
        Path targetPath = uploadDir.resolve(fileName).normalize();

        if (!targetPath.startsWith(uploadDir)) {
            throw new SecurityException("Invalid destination path.");
        }

        Files.copy(imageFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/books/" + fileName;
    }
    
    public Book update(Long id, Book updated) {
        Book existing = findById(id);
        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setIsbn(updated.getIsbn());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        existing.setAvailable(updated.isAvailable() && updated.getStock() != null && updated.getStock() > 0);
        return bookRepository.save(existing);
    }

    @Transactional
    public Book update(Long id, Book updated, MultipartFile imageFile) throws IOException {
        Book existing = update(id, updated);
        if (imageFile != null && !imageFile.isEmpty()) {
            String storedPath = storeBookImage(imageFile);
            existing.setImageUrl(storedPath);
            existing = bookRepository.save(existing);
        }
        return existing;
    }

    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public Page<Book> findAllPage(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Page<Book> searchAll(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll(pageable);
        }
        return bookRepository.searchAll(keyword.trim(), pageable);
    }

    public Page<Book> findAvailablePage(Pageable pageable) {
        return bookRepository.findByAvailableTrueAndStockGreaterThan(0, pageable);
    }

    public Page<Book> searchAvailable(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findByAvailableTrueAndStockGreaterThan(0, pageable);
        }
        return bookRepository.searchAvailable(keyword.trim(), pageable);
    }

    @Transactional
    public Book setCategories(Long bookId, List<Long> categoryIds) {
        Book book = findById(bookId);
        Set<Category> categories = new HashSet<>();
        if (categoryIds != null) {
            categories.addAll(categoryRepository.findAllById(categoryIds));
        }
        book.setCategories(categories);
        return bookRepository.save(book);
    }
}
