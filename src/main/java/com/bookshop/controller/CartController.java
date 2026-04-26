package com.bookshop.controller;

import com.bookshop.service.CartService;
import jakarta.validation.constraints.Min;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add/{bookId}")
    public String addToCart(@PathVariable Long bookId,
                            @RequestParam(defaultValue = "1") @Min(1) int quantity,
                            RedirectAttributes redirectAttributes) {
        cartService.addBook(bookId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Da them sach vao gio hang.");
        return "redirect:/";
    }

    @GetMapping
    public String viewCart() {
        return "cart";
    }

    @PostMapping("/update/{bookId}")
    public String update(@PathVariable Long bookId,
                         @RequestParam int quantity,
                         RedirectAttributes redirectAttributes) {
        cartService.updateQuantity(bookId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat gio hang.");
        return "redirect:/cart";
    }

    @PostMapping("/remove/{bookId}")
    public String remove(@PathVariable Long bookId, RedirectAttributes redirectAttributes) {
        cartService.removeBook(bookId);
        redirectAttributes.addFlashAttribute("successMessage", "Da xoa sach khoi gio hang.");
        return "redirect:/cart";
    }
}
