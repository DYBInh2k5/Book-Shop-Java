package com.bookshop.service;

import com.bookshop.dto.CheckoutForm;
import com.bookshop.dto.AdminDashboardStats;
import com.bookshop.model.AppUser;
import com.bookshop.model.Book;
import com.bookshop.model.Order;
import com.bookshop.model.OrderItem;
import com.bookshop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OrderService {
    public static final java.util.List<String> ORDER_STATUSES =
            java.util.List.of("PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED");

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final BookService bookService;
    private final CustomerAccountService customerAccountService;

    public OrderService(OrderRepository orderRepository,
                        CartService cartService,
                        BookService bookService,
                        CustomerAccountService customerAccountService) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.bookService = bookService;
        this.customerAccountService = customerAccountService;
    }

    @Transactional
    public Order placeOrder(CheckoutForm form, String username) {
        CartService.CartView cart = cartService.getCart();
        if (cart.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "Gio hang dang trong.");
        }

        Order order = new Order();
        order.setCustomerName(form.getCustomerName());
        order.setPhone(form.getPhone());
        order.setAddress(form.getAddress());
        order.setStatus("PENDING");
        order.setAccessToken(UUID.randomUUID().toString().replace("-", ""));
        order.setTotalAmount(cart.total());
        order.setCreatedAt(LocalDateTime.now());
        if (username != null && !username.isBlank()) {
            AppUser user = customerAccountService.findByUsername(username);
            order.setCustomerAccount(user);
        }

        for (CartService.CartLine line : cart.items()) {
            Book book = bookService.findById(line.book().getId());
            if (book.getStock() < line.quantity()) {
                throw new ResponseStatusException(BAD_REQUEST, "Sach khong du ton kho.");
            }

            book.setStock(book.getStock() - line.quantity());

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setBookTitle(book.getTitle());
            item.setQuantity(line.quantity());
            item.setUnitPrice(book.getPrice());
            order.getItems().add(item);
        }

        Order savedOrder = orderRepository.save(order);
        cartService.clear();
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Khong tim thay don hang."));
    }

    @Transactional(readOnly = true)
    public Order findPublicOrder(Long id, String accessToken) {
        return orderRepository.findByIdAndAccessToken(id, accessToken)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Khong tim thay don hang."));
    }

    @Transactional(readOnly = true)
    public Order findByIdAndPhone(Long id, String phone) {
        return orderRepository.findByIdAndPhone(id, phone)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Khong tim thay don hang voi thong tin da nhap."));
    }

    @Transactional(readOnly = true)
    public java.util.List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public java.util.List<Order> findOrdersForCustomer(String username) {
        return orderRepository.findByCustomerAccountUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional
    public Order updateStatus(Long orderId, String status) {
        if (!ORDER_STATUSES.contains(status)) {
            throw new ResponseStatusException(BAD_REQUEST, "Trang thai don hang khong hop le.");
        }

        Order order = findById(orderId);
        order.setStatus(status);
        return order;
    }

    @Transactional(readOnly = true)
    public long countOrders() {
        return orderRepository.count();
    }

    @Transactional(readOnly = true)
    public AdminDashboardStats getDashboardStats(long bookCount, long totalStock) {
        return new AdminDashboardStats(
                bookCount,
                totalStock,
                orderRepository.count(),
                orderRepository.countTodayOrders(),
                orderRepository.totalRevenue()
        );
    }
}
