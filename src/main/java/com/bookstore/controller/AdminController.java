package com.bookstore.controller;

import com.bookstore.dto.AdminStats;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.entity.Order;
import com.bookstore.entity.enums.OrderStatus;
import com.bookstore.service.AdminService;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;
    private final OrderService orderService;

    @GetMapping
    public String dashboard(Model model) {
        AdminStats stats = adminService.getStats();
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }

    @GetMapping("/books")
    public String books(Model model) {
        List<Book> books = adminService.getAllBooksForAdmin();
        model.addAttribute("books", books);
        return "admin/books";
    }

    @PostMapping("/books")
    public String createBook(@ModelAttribute Book book) {
        adminService.createBook(book);
        return "redirect:/admin/books";
    }

    @PostMapping("/books/{id}")
    public String updateBook(@PathVariable UUID id, @ModelAttribute Book book) {
        book.setId(id);
        adminService.updateBook(book);
        return "redirect:/admin/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable UUID id) {
        adminService.deleteBook(id);
        return "redirect:/admin/books";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        List<Order> orders = adminService.getAllOrdersForAdmin();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable UUID id, @RequestParam String status) {
        try {
            adminService.updateOrderStatus(id, OrderStatus.valueOf(status.toUpperCase()));
            return "redirect:/admin/orders?success=updated";
        } catch (IllegalArgumentException e) {
            return "redirect:/admin/orders?error=" + e.getMessage();
        }
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        List<Category> categories = adminService.getAllCategoriesForAdmin();
        model.addAttribute("categories", categories);
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String createCategory(@ModelAttribute Category category) {
        adminService.createCategory(category);
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}")
    public String updateCategory(@PathVariable UUID id, @ModelAttribute Category category) {
        category.setId(id);
        adminService.updateCategory(category);
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable UUID id) {
        adminService.deleteCategory(id);
        return "redirect:/admin/categories";
    }
}

