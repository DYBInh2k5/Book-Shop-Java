package com.bookshop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public class BookForm {
    @NotBlank(message = "Ten sach khong duoc de trong.")
    private String title;

    @NotBlank(message = "Tac gia khong duoc de trong.")
    private String author;

    @NotBlank(message = "Danh muc khong duoc de trong.")
    private String category;

    @Pattern(regexp = "^$|https?://.*|/uploads/.*", message = "Anh bia phai la URL hop le hoac file upload noi bo.")
    private String imageUrl;

    @NotNull(message = "Gia khong duoc de trong.")
    @DecimalMin(value = "0.0", inclusive = false, message = "Gia phai lon hon 0.")
    private BigDecimal price;

    @Min(value = 0, message = "Ton kho khong duoc am.")
    private int stock;

    @NotBlank(message = "Mo ta khong duoc de trong.")
    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
