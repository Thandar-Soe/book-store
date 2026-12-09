package com.example.book.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.book.domain.Book;

import jakarta.persistence.LockModeType;

public interface BookRepository extends JpaRepository<Book, Long> {
	Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    List<Book> findByAvailableTrueAndStockGreaterThan(int stock);

    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    Page<Book> findAll(Pageable pageable);

    Page<Book> findByAvailableTrue(Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(b.isbn, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Book> searchAll(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            WHERE b.available = true AND b.stock > 0
              AND (LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(COALESCE(b.isbn, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Book> searchAvailable(@Param("keyword") String keyword, Pageable pageable);

    Page<Book> findByAvailableTrueAndStockGreaterThan(int stock, Pageable pageable);
}
