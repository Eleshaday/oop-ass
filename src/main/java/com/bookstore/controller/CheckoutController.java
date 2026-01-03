package com.bookstore.controller;

import com.bookstore.dto.CartItem;
import com.bookstore.dto.CheckoutForm;
import com.bookstore.entity.Order;
import com.bookstore.service.CartService;
import com.bookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CheckoutController {
    private final CartService cartService;
    private final OrderService orderService;

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, Authentication authentication) {
        List<CartItem> items = cartService.getCartItems(session);
        
        if (items.isEmpty()) {
            return "redirect:/cart";
        }

        CheckoutForm form = new CheckoutForm();
        if (authentication != null && authentication.isAuthenticated()) {
            // Pre-fill with user data if authenticated
            // You can add user details here
        }
        
        model.addAttribute("checkoutForm", form);
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.getTotal(session));
        model.addAttribute("isAuthenticated", authentication != null && authentication.isAuthenticated());
        
        return "checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(
            @Valid @ModelAttribute CheckoutForm form,
            BindingResult bindingResult,
            HttpSession session,
            Authentication authentication,
            Model model) {
        
        List<CartItem> items = cartService.getCartItems(session);
        
        if (items.isEmpty()) {
            return "redirect:/cart";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("items", items);
            model.addAttribute("total", cartService.getTotal(session));
            model.addAttribute("isAuthenticated", authentication != null && authentication.isAuthenticated());
            return "checkout";
        }

        try {
            UUID userId = null;
            if (authentication != null && authentication.isAuthenticated()) {
                // Extract user ID from authentication
                // userId = ((UserPrincipal) authentication.getPrincipal()).getId();
            }

            Order order = orderService.createOrder(items, form, userId);
            cartService.clearCart(session);
            
            return "redirect:/order-confirmation/" + order.getId();
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("items", items);
            model.addAttribute("total", cartService.getTotal(session));
            model.addAttribute("isAuthenticated", authentication != null && authentication.isAuthenticated());
            return "checkout";
        }
    }
}

