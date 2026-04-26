package com.bookshop.service;

import com.bookshop.dto.BookForm;
import com.bookshop.model.Book;
import com.bookshop.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookServiceTests {
    private final BookRepository bookRepository = Mockito.mock(BookRepository.class);
    private final BookService bookService = new BookService(bookRepository);

    @Test
    void searchDelegatesToRepositoryWithFilters() {
        Page<Book> page = new PageImpl<>(List.of(sampleBook()));
        when(bookRepository.search(eq("java"), eq("Programming"), any(Pageable.class))).thenReturn(page);

        Page<Book> result = bookService.search("java", "Programming", 0, 6);

        assertThat(result.getContent()).hasSize(1);
        verify(bookRepository).search(eq("java"), eq("Programming"), any(Pageable.class));
    }

    @Test
    void getFormByIdMapsImageUrl() {
        Book book = sampleBook();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookForm form = bookService.getFormById(1L);

        assertThat(form.getImageUrl()).isEqualTo(book.getImageUrl());
    }

    @Test
    void createCopiesFormFieldsToEntity() {
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        bookService.create(sampleForm());

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getImageUrl()).isEqualTo("https://example.com/book.jpg");
    }

    private Book sampleBook() {
        Book book = new Book("Effective Java", "Joshua Bloch", "Programming",
                "https://example.com/effective-java.jpg", new BigDecimal("215000"), 4, "desc");
        setId(book, 1L);
        return book;
    }

    private BookForm sampleForm() {
        BookForm form = new BookForm();
        form.setTitle("Clean Architecture");
        form.setAuthor("Robert C. Martin");
        form.setCategory("Programming");
        form.setImageUrl("https://example.com/book.jpg");
        form.setPrice(new BigDecimal("199000"));
        form.setStock(9);
        form.setDescription("Architecture practices.");
        return form;
    }

    private void setId(Book book, Long id) {
        try {
            var field = Book.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(book, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
