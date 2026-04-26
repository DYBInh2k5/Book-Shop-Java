package com.bookshop.controller;

import com.bookshop.dto.CheckoutForm;
import com.bookshop.dto.AccountProfileView;
import com.bookshop.model.Order;
import com.bookshop.service.CustomerAccountService;
import com.bookshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CheckoutController {
    private final OrderService orderService;
    private final CustomerAccountService customerAccountService;

    public CheckoutController(OrderService orderService, CustomerAccountService customerAccountService) {
        this.orderService = orderService;
        this.customerAccountService = customerAccountService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(Model model, Authentication authentication) {
        CheckoutForm form = new CheckoutForm();
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            AccountProfileView profile = customerAccountService.getProfile(authentication.getName());
            form.setCustomerName(profile.fullName());
            form.setPhone(profile.phone());
            form.setAddress(profile.address());
        }
        model.addAttribute("checkoutForm", form);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                             BindingResult bindingResult,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "checkout";
        }

        String username = authentication == null ? null : authentication.getName();
        Order order = orderService.placeOrder(form, "anonymousUser".equals(username) ? null : username);
        redirectAttributes.addFlashAttribute("successMessage", "Dat hang thanh cong. Ma don: #" + order.getId());
        return "redirect:/orders/" + order.getId() + "?token=" + order.getAccessToken();
    }

    @GetMapping("/orders/{orderId}")
    public String orderDetails(@org.springframework.web.bind.annotation.PathVariable Long orderId,
                               @RequestParam String token,
                               Model model) {
        model.addAttribute("order", orderService.findPublicOrder(orderId, token));
        return "order-success";
    }
}
