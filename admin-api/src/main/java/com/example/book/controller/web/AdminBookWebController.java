package com.example.book.controller.web;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.book.domain.Book;
import com.example.book.service.BookService;
import com.example.book.service.CategoryService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/books")
public class AdminBookWebController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public AdminBookWebController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listBooks(Model model,
                            @RequestParam(required = false, defaultValue = "") String keyword,
                            @RequestParam(required = false) String sortBy,
                            @RequestParam(required = false, defaultValue = "asc") String sortDir,
                            @RequestParam(required = false, defaultValue = "0") int page,
                            @RequestParam(required = false, defaultValue = "12") int size) {
        if (page < 0) page = 0;
        if (size < 1) size = 12;
        if (sortBy == null || sortBy.isBlank()
                || !Set.of("id", "title", "author", "price", "stock").contains(sortBy)) {
            sortBy = "id";
        }
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Page<Book> bookPage = bookService.searchAll(keyword, PageRequest.of(page, size, sort));

        model.addAttribute("bookPage", bookPage);
        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("size", size);
        model.addAttribute("isAdmin", true);
        return "admin/books";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("formTitle", "Add New Book");
        model.addAttribute("categories", categoryService.findAll());
        return "admin/book-form";
    }

    @PostMapping
    public String createBook(@Valid @ModelAttribute("book") Book book, BindingResult result,
                             @RequestParam(value = "image", required = false) MultipartFile image,
                             @RequestParam(value = "categoryIds", required = false) List<Long> categoryIds,
                             Model model) throws IOException {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Add New Book");
            model.addAttribute("categories", categoryService.findAll());
            return "admin/book-form";
        }
        Book saved = bookService.save(book, image);
        bookService.setCategories(saved.getId(), categoryIds);
        return "redirect:/admin/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.findById(id));
        model.addAttribute("formTitle", "Edit Book");
        model.addAttribute("categories", categoryService.findAll());
        return "admin/book-form";
    }

    @PostMapping("/update/{id}")
    public String updateBook(@PathVariable Long id, @Valid @ModelAttribute("book") Book book,
                             BindingResult result,
                             @RequestParam(value = "image", required = false) MultipartFile image,
                             @RequestParam(value = "categoryIds", required = false) List<Long> categoryIds,
                             Model model) throws IOException {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Edit Book");
            model.addAttribute("categories", categoryService.findAll());
            return "admin/book-form";
        }
        Book updated = bookService.update(id, book, image);
        bookService.setCategories(updated.getId(), categoryIds);
        return "redirect:/admin/books";
    }

    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
        return "redirect:/admin/books";
    }
}