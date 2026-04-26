package com.bookshop.controller;

import com.bookshop.service.BookService;
import com.bookshop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final BookService bookService;
    private final OrderService orderService;

    public AdminDashboardController(BookService bookService, OrderService orderService) {
        this.bookService = bookService;
        this.orderService = orderService;
    }

    @GetMapping
    public String dashboard(Model model) {
        long bookCount = bookService.countBooks();
        long totalStock = bookService.totalStock();
        model.addAttribute("stats", orderService.getDashboardStats(bookCount, totalStock));
        model.addAttribute("recentOrders", orderService.findAll().stream().limit(5).toList());
        return "admin/dashboard";
    }
}
