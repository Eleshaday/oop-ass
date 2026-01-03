package com.bookstore.controller;

import com.bookstore.entity.Order;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class AccountController {
    private final OrderService orderService;

    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }

        // Extract user ID from authentication
        // UUID userId = ((UserPrincipal) authentication.getPrincipal()).getId();
        // List<Order> orders = orderService.getOrdersByUserId(userId);
        // model.addAttribute("orders", orders);
        
        return "account";
    }

    @GetMapping("/order-confirmation/{orderId}")
    public String orderConfirmation(@PathVariable UUID orderId, Model model) {
        return orderService.getOrderById(orderId)
                .map(order -> {
                    model.addAttribute("order", order);
                    return "order-confirmation";
                })
                .orElse("redirect:/");
    }
}

