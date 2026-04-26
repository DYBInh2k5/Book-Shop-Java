package com.bookshop.dto;

import java.math.BigDecimal;

public record AdminDashboardStats(long bookCount,
                                  long totalStock,
                                  long orderCount,
                                  long todayOrderCount,
                                  BigDecimal totalRevenue) {
}
