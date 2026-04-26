package com.bookshop.controller;

import com.bookshop.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StoreController {
    private static final int PAGE_SIZE = 6;

    private final BookService bookService;

    public StoreController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<com.bookshop.model.Book> bookPage = bookService.search(keyword, category, Math.max(page, 0), PAGE_SIZE);
        model.addAttribute("bookPage", bookPage);
        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("categories", bookService.findCategories());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("category", category == null ? "" : category);
        model.addAttribute("currentPage", bookPage.getNumber());
        model.addAttribute("totalPages", bookPage.getTotalPages());
        return "index";
    }

    @GetMapping("/books/{bookId}")
    public String detail(@PathVariable Long bookId, Model model) {
        com.bookshop.model.Book book = bookService.findById(bookId);
        model.addAttribute("book", book);
        model.addAttribute("relatedBook", bookService.findRelatedBook(book).orElse(null));
        return "book-detail";
    }
}
