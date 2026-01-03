package com.bookstore.controller;

import com.bookstore.dto.CartItem;
import com.bookstore.service.BookService;
import com.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final BookService bookService;

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> items = cartService.getCartItems(session);
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.getTotal(session));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam UUID bookId, @RequestParam(defaultValue = "1") Integer quantity, HttpSession session) {
        try {
            cartService.addToCart(session, bookId, quantity);
            return "redirect:/cart?success=added";
        } catch (IllegalArgumentException e) {
            return "redirect:/books/" + bookId + "?error=" + e.getMessage();
        }
    }

    @PostMapping("/cart/update")
    public String updateQuantity(@RequestParam UUID bookId, @RequestParam Integer quantity, HttpSession session) {
        try {
            cartService.updateQuantity(session, bookId, quantity);
            return "redirect:/cart?success=updated";
        } catch (IllegalArgumentException e) {
            return "redirect:/cart?error=" + e.getMessage();
        }
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam UUID bookId, HttpSession session) {
        cartService.removeFromCart(session, bookId);
        return "redirect:/cart?success=removed";
    }
}

