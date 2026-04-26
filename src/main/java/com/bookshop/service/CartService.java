package com.bookshop.service;

import com.bookshop.model.Book;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class CartService {
    private static final String CART_KEY = "CART_ITEMS";

    private final BookService bookService;
    private final HttpSession httpSession;

    public CartService(BookService bookService, HttpSession httpSession) {
        this.bookService = bookService;
        this.httpSession = httpSession;
    }

    public CartView getCart() {
        Map<Long, Integer> rawItems = getRawItems();
        List<CartLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        boolean changed = false;

        for (Map.Entry<Long, Integer> entry : rawItems.entrySet()) {
            Book book = bookService.findOptionalById(entry.getKey()).orElse(null);
            if (book == null) {
                changed = true;
                continue;
            }
            int quantity = entry.getValue();
            if (quantity > book.getStock()) {
                quantity = Math.max(book.getStock(), 0);
                changed = true;
            }
            if (quantity <= 0) {
                changed = true;
                continue;
            }
            BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(quantity));
            lines.add(new CartLine(book, quantity, subtotal));
            total = total.add(subtotal);
        }

        if (changed) {
            Map<Long, Integer> normalizedItems = new LinkedHashMap<>();
            for (CartLine line : lines) {
                normalizedItems.put(line.book().getId(), line.quantity());
            }
            httpSession.setAttribute(CART_KEY, normalizedItems);
        }

        return new CartView(lines, total);
    }

    public void addBook(Long bookId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "So luong khong hop le.");
        }

        Book book = bookService.findById(bookId);
        Map<Long, Integer> rawItems = getRawItems();
        int newQuantity = rawItems.getOrDefault(bookId, 0) + quantity;
        if (newQuantity > book.getStock()) {
            throw new ResponseStatusException(BAD_REQUEST, "So luong vuot qua ton kho.");
        }

        rawItems.put(bookId, newQuantity);
        httpSession.setAttribute(CART_KEY, rawItems);
    }

    public void updateQuantity(Long bookId, int quantity) {
        Book book = bookService.findById(bookId);
        Map<Long, Integer> rawItems = getRawItems();

        if (quantity <= 0) {
            rawItems.remove(bookId);
        } else {
            if (quantity > book.getStock()) {
                throw new ResponseStatusException(BAD_REQUEST, "So luong vuot qua ton kho.");
            }
            rawItems.put(bookId, quantity);
        }

        httpSession.setAttribute(CART_KEY, rawItems);
    }

    public void removeBook(Long bookId) {
        Map<Long, Integer> rawItems = getRawItems();
        rawItems.remove(bookId);
        httpSession.setAttribute(CART_KEY, rawItems);
    }

    public void clear() {
        httpSession.removeAttribute(CART_KEY);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getRawItems() {
        Object attribute = httpSession.getAttribute(CART_KEY);
        if (attribute instanceof Map<?, ?> map) {
            return new LinkedHashMap<>((Map<Long, Integer>) map);
        }
        return new LinkedHashMap<>();
    }

    public record CartLine(Book book, int quantity, BigDecimal subtotal) implements Serializable {
    }

    public record CartView(List<CartLine> items, BigDecimal total) implements Serializable {
        public int itemCount() {
            return items.stream().mapToInt(CartLine::quantity).sum();
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }
    }
}
