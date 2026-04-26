package com.bookshop.service;

import com.bookshop.dto.CheckoutForm;
import com.bookshop.model.Book;
import com.bookshop.model.Order;
import com.bookshop.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import org.springframework.web.server.ResponseStatusException;

class OrderServiceTests {
    private final OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    private final CartService cartService = Mockito.mock(CartService.class);
    private final BookService bookService = Mockito.mock(BookService.class);
    private final CustomerAccountService customerAccountService = Mockito.mock(CustomerAccountService.class);
    private final OrderService orderService = new OrderService(orderRepository, cartService, bookService, customerAccountService);

    @Test
    void placeOrderLoadsManagedBookAndDecreasesStock() {
        Book detachedBook = new Book("Effective Java", "Joshua Bloch", "Programming",
                "https://example.com/effective-java.jpg", new BigDecimal("215000"), 8, "desc");
        setId(detachedBook, 1L);
        Book managedBook = new Book("Effective Java", "Joshua Bloch", "Programming",
                "https://example.com/effective-java.jpg", new BigDecimal("215000"), 8, "desc");
        setId(managedBook, 1L);

        when(cartService.getCart()).thenReturn(new CartService.CartView(
                List.of(new CartService.CartLine(detachedBook, 2, new BigDecimal("430000"))),
                new BigDecimal("430000")
        ));
        when(bookService.findById(1L)).thenReturn(managedBook);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order order = orderService.placeOrder(sampleCheckoutForm(), null);

        assertThat(order.getItems()).hasSize(1);
        assertThat(managedBook.getStock()).isEqualTo(6);
        assertThat(order.getAccessToken()).isNotBlank();
        verify(cartService).clear();
    }

    @Test
    void findPublicOrderRequiresMatchingToken() {
        when(orderRepository.findByIdAndAccessToken(1L, "good-token")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findPublicOrder(1L, "good-token"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining(String.valueOf(NOT_FOUND.value()));
    }

    @Test
    void placeOrderRejectsEmptyCart() {
        when(cartService.getCart()).thenReturn(new CartService.CartView(List.of(), BigDecimal.ZERO));

        assertThatThrownBy(() -> orderService.placeOrder(sampleCheckoutForm(), null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining(String.valueOf(BAD_REQUEST.value()));
    }

    @Test
    void findByIdAndPhoneReturnsMatchingOrder() {
        Order order = new Order();
        order.setCustomerName("Nguyen Van A");
        when(orderRepository.findByIdAndPhone(12L, "0912345678")).thenReturn(Optional.of(order));

        Order found = orderService.findByIdAndPhone(12L, "0912345678");

        assertThat(found.getCustomerName()).isEqualTo("Nguyen Van A");
    }

    @Test
    void getDashboardStatsAggregatesRepositoryValues() {
        when(orderRepository.count()).thenReturn(8L);
        when(orderRepository.countTodayOrders()).thenReturn(3L);
        when(orderRepository.totalRevenue()).thenReturn(new BigDecimal("890000"));

        var stats = orderService.getDashboardStats(6L, 63L);

        assertThat(stats.bookCount()).isEqualTo(6L);
        assertThat(stats.totalStock()).isEqualTo(63L);
        assertThat(stats.orderCount()).isEqualTo(8L);
        assertThat(stats.todayOrderCount()).isEqualTo(3L);
        assertThat(stats.totalRevenue()).isEqualByComparingTo("890000");
    }

    private CheckoutForm sampleCheckoutForm() {
        CheckoutForm form = new CheckoutForm();
        form.setCustomerName("Nguyen Van A");
        form.setPhone("0912345678");
        form.setAddress("123 Duong Nguyen Trai, Quan 1, TP HCM");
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
