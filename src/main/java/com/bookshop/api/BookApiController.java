package com.bookshop.api;

import com.bookshop.model.Book;
import com.bookshop.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookApiController {
    private final BookService bookService;

    public BookApiController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public BookPageResponse list(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "6") int size) {
        Page<Book> result = bookService.search(keyword, category, Math.max(page, 0), Math.min(Math.max(size, 1), 30));
        return new BookPageResponse(
                result.getContent().stream().map(BookItemResponse::from).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    @GetMapping("/{id}")
    public BookItemResponse detail(@PathVariable Long id) {
        return BookItemResponse.from(bookService.findById(id));
    }

    public record BookPageResponse(List<BookItemResponse> items, int page, int totalPages, long totalElements) {
    }

    public record BookItemResponse(Long id, String title, String author, String category, String imageUrl,
                                   BigDecimal price, int stock, String description) {
        static BookItemResponse from(Book book) {
            return new BookItemResponse(
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getImageUrl(),
                    book.getPrice(),
                    book.getStock(),
                    book.getDescription()
            );
        }
    }
}
