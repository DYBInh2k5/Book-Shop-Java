package com.bookshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AccountUpdateForm {
    @NotBlank(message = "Ho ten khong duoc de trong.")
    @Size(min = 2, max = 100, message = "Ho ten phai tu 2 den 100 ky tu.")
    private String fullName;

    @NotBlank(message = "So dien thoai khong duoc de trong.")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9,10}$", message = "So dien thoai khong dung dinh dang.")
    private String phone;

    @NotBlank(message = "Dia chi khong duoc de trong.")
    @Size(min = 10, max = 255, message = "Dia chi phai tu 10 den 255 ky tu.")
    private String address;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
