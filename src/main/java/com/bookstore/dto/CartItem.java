package com.bookstore.dto;

import com.bookstore.entity.Book;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Book book;
    private Integer quantity;
    
    public BigDecimal getTotalPrice() {
        return book.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}

