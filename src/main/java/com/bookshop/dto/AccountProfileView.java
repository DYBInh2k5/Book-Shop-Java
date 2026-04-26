package com.bookshop.dto;

public record AccountProfileView(String username,
                                 String fullName,
                                 String phone,
                                 String address,
                                 String role) {
}
