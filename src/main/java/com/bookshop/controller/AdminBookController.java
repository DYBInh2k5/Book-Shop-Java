package com.bookshop.controller;

import com.bookshop.dto.BookForm;
import com.bookshop.service.BookService;
import com.bookshop.service.ImageStorageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {
    private final BookService bookService;
    private final ImageStorageService imageStorageService;

    public AdminBookController(BookService bookService, ImageStorageService imageStorageService) {
        this.bookService = bookService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "admin/books";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("pageTitle", "Them sach");
        model.addAttribute("formAction", "/admin/books");
        return "admin/book-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("bookForm") BookForm form,
                         @org.springframework.web.bind.annotation.RequestParam(name = "coverImage", required = false) MultipartFile coverImage,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        applyUploadedImage(form, coverImage);
        validateImage(form, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Them sach");
            model.addAttribute("formAction", "/admin/books");
            return "admin/book-form";
        }

        bookService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Da them sach moi.");
        return "redirect:/admin/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("bookForm", bookService.getFormById(id));
        model.addAttribute("pageTitle", "Cap nhat sach");
        model.addAttribute("formAction", "/admin/books/" + id);
        return "admin/book-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("bookForm") BookForm form,
                         @org.springframework.web.bind.annotation.RequestParam(name = "coverImage", required = false) MultipartFile coverImage,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        applyUploadedImage(form, coverImage);
        if ((form.getImageUrl() == null || form.getImageUrl().isBlank())) {
            form.setImageUrl(bookService.findById(id).getImageUrl());
        }
        validateImage(form, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Cap nhat sach");
            model.addAttribute("formAction", "/admin/books/" + id);
            return "admin/book-form";
        }

        bookService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat sach.");
        return "redirect:/admin/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Da xoa sach.");
        return "redirect:/admin/books";
    }

    private void applyUploadedImage(BookForm form, MultipartFile coverImage) {
        if (coverImage != null && !coverImage.isEmpty()) {
            form.setImageUrl(imageStorageService.store(coverImage));
        }
    }

    private void validateImage(BookForm form, BindingResult bindingResult) {
        if (form.getImageUrl() == null || form.getImageUrl().isBlank()) {
            bindingResult.rejectValue("imageUrl", "bookForm.imageUrl", "Can nhap URL anh bia hoac upload file.");
        }
    }
}
