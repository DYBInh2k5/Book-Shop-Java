package com.bookshop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
@Controller
public class ErrorPageController {
    @ExceptionHandler(ResponseStatusException.class)
    public String handleResponseStatusException(ResponseStatusException exception, Model model) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        model.addAttribute("status", status == null ? 500 : status.value());
        model.addAttribute("error", status == null ? "Error" : status.getReasonPhrase());
        model.addAttribute("message", exception.getReason());
        return "error";
    }
}
