package com.bookshop.service;

import com.bookshop.dto.BookForm;
import com.bookshop.model.Book;
import com.bookshop.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public Page<Book> search(String keyword, String category, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "title"));
        return bookRepository.search(normalize(keyword), normalize(category), pageRequest);
    }

    public List<String> findCategories() {
        return bookRepository.findDistinctCategories();
    }

    public long countBooks() {
        return bookRepository.count();
    }

    public long totalStock() {
        return bookRepository.totalStock();
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Khong tim thay sach."));
    }

    public Optional<Book> findOptionalById(Long id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> findRelatedBook(Book book) {
        return bookRepository.findFirstByCategoryAndIdNotOrderByIdAsc(book.getCategory(), book.getId());
    }

    public BookForm getFormById(Long id) {
        Book book = findById(id);
        BookForm form = new BookForm();
        form.setTitle(book.getTitle());
        form.setAuthor(book.getAuthor());
        form.setCategory(book.getCategory());
        form.setImageUrl(book.getImageUrl());
        form.setPrice(book.getPrice());
        form.setStock(book.getStock());
        form.setDescription(book.getDescription());
        return form;
    }

    @Transactional
    public Book create(BookForm form) {
        Book book = new Book();
        applyForm(book, form);
        return bookRepository.save(book);
    }

    @Transactional
    public Book update(Long id, BookForm form) {
        Book book = findById(id);
        applyForm(book, form);
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id) {
        bookRepository.delete(findById(id));
    }

    private void applyForm(Book book, BookForm form) {
        book.setTitle(form.getTitle());
        book.setAuthor(form.getAuthor());
        book.setCategory(form.getCategory());
        book.setImageUrl(form.getImageUrl() == null ? null : form.getImageUrl().trim());
        book.setPrice(form.getPrice());
        book.setStock(form.getStock());
        book.setDescription(form.getDescription());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
