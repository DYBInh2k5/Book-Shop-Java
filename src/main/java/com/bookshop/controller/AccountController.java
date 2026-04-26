package com.bookshop.controller;

import com.bookshop.dto.AccountUpdateForm;
import com.bookshop.dto.CustomerRegistrationForm;
import com.bookshop.service.CustomerAccountService;
import com.bookshop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class AccountController {
    private final CustomerAccountService customerAccountService;
    private final OrderService orderService;

    public AccountController(CustomerAccountService customerAccountService, OrderService orderService) {
        this.customerAccountService = customerAccountService;
        this.orderService = orderService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationForm", new CustomerRegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") CustomerRegistrationForm form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        if (customerAccountService.usernameExists(form.getUsername())) {
            bindingResult.addError(new FieldError("registrationForm", "username", "Ten dang nhap da ton tai."));
        }
        if (customerAccountService.phoneExists(form.getPhone())) {
            bindingResult.addError(new FieldError("registrationForm", "phone", "So dien thoai da duoc su dung."));
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        customerAccountService.register(form);
        redirectAttributes.addFlashAttribute("successMessage", "Dang ky thanh cong. Ban co the dang nhap ngay.");
        return "redirect:/login";
    }

    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        var profile = customerAccountService.getProfile(authentication.getName());
        if (!model.containsAttribute("accountUpdateForm")) {
            AccountUpdateForm form = new AccountUpdateForm();
            form.setFullName(profile.fullName());
            form.setPhone(profile.phone());
            form.setAddress(profile.address());
            model.addAttribute("accountUpdateForm", form);
        }
        model.addAttribute("profile", profile);
        model.addAttribute("orders", orderService.findOrdersForCustomer(authentication.getName()));
        return "account";
    }

    @PostMapping("/account/profile")
    public String updateProfile(@Valid @ModelAttribute("accountUpdateForm") AccountUpdateForm form,
                                BindingResult bindingResult,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()
                && customerAccountService.phoneExistsForAnotherUser(form.getPhone(), authentication.getName())) {
            bindingResult.addError(new FieldError("accountUpdateForm", "phone", "So dien thoai da duoc su dung."));
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("profile", customerAccountService.getProfile(authentication.getName()));
            model.addAttribute("orders", orderService.findOrdersForCustomer(authentication.getName()));
            return "account";
        }

        try {
            customerAccountService.updateProfile(authentication.getName(), form);
        } catch (ResponseStatusException exception) {
            model.addAttribute("profile", customerAccountService.getProfile(authentication.getName()));
            model.addAttribute("orders", orderService.findOrdersForCustomer(authentication.getName()));
            bindingResult.addError(new FieldError("accountUpdateForm", "phone", exception.getReason()));
            return "account";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat ho so thanh cong.");
        return "redirect:/account";
    }
}
