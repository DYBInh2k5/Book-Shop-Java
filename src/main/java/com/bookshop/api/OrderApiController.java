package com.bookshop.api;

import com.bookshop.dto.OrderLookupForm;
import com.bookshop.model.Order;
import com.bookshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderApiController {
    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders/lookup")
    public OrderResponse lookup(@Valid @RequestBody OrderLookupForm form) {
        return OrderResponse.from(orderService.findByIdAndPhone(form.getOrderId(), form.getPhone()));
    }

    @GetMapping("/account/orders")
    public List<OrderResponse> myOrders(Authentication authentication) {
        return orderService.findOrdersForCustomer(authentication.getName()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    public record OrderResponse(Long id, String customerName, String phone, String address,
                                String status, BigDecimal totalAmount, String createdAt, List<OrderItemResponse> items) {
        static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getCustomerName(),
                    order.getPhone(),
                    order.getAddress(),
                    order.getStatus(),
                    order.getTotalAmount(),
                    order.getCreatedAt().toString(),
                    order.getItems().stream().map(item -> new OrderItemResponse(
                            item.getBookTitle(),
                            item.getQuantity(),
                            item.getUnitPrice()
                    )).toList()
            );
        }
    }

    public record OrderItemResponse(String bookTitle, int quantity, BigDecimal unitPrice) {
    }
}
