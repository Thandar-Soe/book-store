package com.example.book.domain;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "book_title_snapshot", nullable = false)
    private String bookTitleSnapshot;

    @Column(name = "author_snapshot", nullable = false)
    private String authorSnapshot;

    @Column(name = "unit_price_snapshot", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPriceSnapshot;

    public OrderItem() {}

    public OrderItem(Book book, Integer quantity) {
        this.book = book;
        this.quantity = quantity;
        this.bookTitleSnapshot = book.getTitle();
        this.authorSnapshot = book.getAuthor();
        this.unitPriceSnapshot = book.getPrice() != null ? book.getPrice() : BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getBookTitleSnapshot() { return bookTitleSnapshot; }
    public void setBookTitleSnapshot(String bookTitleSnapshot) { this.bookTitleSnapshot = bookTitleSnapshot; }

    public String getAuthorSnapshot() { return authorSnapshot; }
    public void setAuthorSnapshot(String authorSnapshot) { this.authorSnapshot = authorSnapshot; }

    public BigDecimal getUnitPriceSnapshot() { return unitPriceSnapshot; }
    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) { this.unitPriceSnapshot = unitPriceSnapshot; }

    public BigDecimal getLineTotal() {
        BigDecimal price = unitPriceSnapshot != null ? unitPriceSnapshot : BigDecimal.ZERO;
        return price.multiply(BigDecimal.valueOf(quantity == null ? 0 : quantity));
    }
}