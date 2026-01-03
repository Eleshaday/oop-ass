package com.bookstore.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminStats {
    private long totalBooks;
    private long totalOrders;
    private long totalCategories;
    private BigDecimal totalRevenue;
    private long lowStockBooks;
    private long pendingOrders;
}

