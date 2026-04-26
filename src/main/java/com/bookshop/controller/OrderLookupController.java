package com.bookshop.controller;

import com.bookshop.dto.OrderLookupForm;
import com.bookshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OrderLookupController {
    private final OrderService orderService;

    public OrderLookupController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/order-lookup")
    public String lookupPage(Model model) {
        model.addAttribute("orderLookupForm", new OrderLookupForm());
        return "order-lookup";
    }

    @PostMapping("/order-lookup")
    public String lookup(@Valid @ModelAttribute("orderLookupForm") OrderLookupForm form,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            return "order-lookup";
        }

        model.addAttribute("lookupOrder", orderService.findByIdAndPhone(form.getOrderId(), form.getPhone()));
        return "order-lookup";
    }
}
