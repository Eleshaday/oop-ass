package com.bookstore.controller;

import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.service.BookService;
import com.bookstore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class IndexController {
    private final BookService bookService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String index(Model model) {
        List<Book> featuredBooks = bookService.getFeaturedBooks(4);
        List<Book> bestsellers = bookService.getBestsellerBooks(4);
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("featuredBooks", featuredBooks);
        model.addAttribute("bestsellers", bestsellers);
        model.addAttribute("categories", categories);
        
        return "index";
    }
}

