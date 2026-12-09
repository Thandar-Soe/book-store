package com.example.book.controller.web;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.book.domain.Book;
import com.example.book.service.BookService;
import com.example.book.service.CartOrderService;

@Controller
@RequestMapping("/books")
public class BookWebController {

	private final BookService bookService;
	private final CartOrderService cartOrderService;

	public BookWebController(BookService bookService, CartOrderService cartOrderService) {
		this.bookService = bookService;
		this.cartOrderService = cartOrderService;
	}

	@GetMapping
	public String listBooks(Model model, Authentication authentication,
							@RequestParam(required = false, defaultValue = "") String keyword,
							@RequestParam(required = false) String sortBy,
							@RequestParam(required = false, defaultValue = "asc") String sortDir,
							@RequestParam(required = false, defaultValue = "0") int page,
							@RequestParam(required = false, defaultValue = "12") int size) {
		String username = authentication != null ? authentication.getName() : "";
		if (page < 0) page = 0;
		if (size < 1) size = 12;
		if (sortBy == null || sortBy.isBlank()
				|| !Set.of("id", "title", "author", "price", "stock").contains(sortBy)) {
			sortBy = "title";
		}

		Sort sort = "desc".equalsIgnoreCase(sortDir)
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();
		Pageable pageable = PageRequest.of(page, size, sort);
		Page<Book> bookPage = bookService.searchAvailable(keyword, pageable);

		model.addAttribute("bookPage", bookPage);
		model.addAttribute("books", bookPage.getContent());
		model.addAttribute("keyword", keyword);
		model.addAttribute("sortBy", sortBy);
		model.addAttribute("sortDir", sortDir);
		model.addAttribute("size", size);
		model.addAttribute("isAdmin", false);
		model.addAttribute("username", username);
		model.addAttribute("cartCount", authentication != null ? cartOrderService.getCartCount(username) : 0);
		return "user/books";
	}
}