package com.bookshop.config;

import com.bookshop.model.AppUser;
import com.bookshop.model.Book;
import com.bookshop.repository.AppUserRepository;
import com.bookshop.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final BookRepository bookRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(BookRepository bookRepository,
                           AppUserRepository appUserRepository,
                           PasswordEncoder passwordEncoder) {
        this.bookRepository = bookRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedBooks();
        seedAdmin();
    }

    private void seedBooks() {
        if (bookRepository.count() > 0) {
            return;
        }

        List<Book> books = List.of(
                new Book("Clean Code", "Robert C. Martin", "Programming",
                        "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("185000"), 10,
                        "Best practices for writing readable and maintainable code."),
                new Book("Effective Java", "Joshua Bloch", "Programming",
                        "https://images.unsplash.com/photo-1516979187457-637abb4f9353?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("215000"), 8,
                        "Practical guidance for building robust Java applications."),
                new Book("Head First Java", "Kathy Sierra", "Programming",
                        "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("175000"), 12,
                        "Friendly and visual introduction to Java fundamentals."),
                new Book("Spring in Action", "Craig Walls", "Backend",
                        "https://images.unsplash.com/photo-1521587760476-6c12a4b040da?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("245000"), 6,
                        "Hands-on book for building Spring and Spring Boot applications."),
                new Book("Atomic Habits", "James Clear", "Self Help",
                        "https://images.unsplash.com/photo-1519682337058-a94d519337bc?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("145000"), 20,
                        "Strategies for building better habits and breaking bad ones."),
                new Book("The Pragmatic Programmer", "Andrew Hunt", "Programming",
                        "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=900&q=80",
                        new BigDecimal("225000"), 7,
                        "Timeless engineering lessons for modern software development.")
        );
        bookRepository.saveAll(books);
    }

    private void seedAdmin() {
        appUserRepository.findByUsername("admin").ifPresentOrElse(
                ignored -> {
                },
                () -> {
                    AppUser admin = new AppUser();
                    admin.setUsername("admin");
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    admin.setRole("ROLE_ADMIN");
                    admin.setFullName("System Admin");
                    admin.setPhone("0900000000");
                    admin.setAddress("BookNest HQ");
                    appUserRepository.save(admin);
                }
        );
    }
}
