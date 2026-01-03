package com.bookstore.service;

import com.bookstore.dto.AdminStats;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.entity.Order;
import com.bookstore.entity.enums.OrderStatus;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    public AdminStats getStats() {
        List<Book> books = bookRepository.findAll();
        List<Order> orders = orderRepository.findAll();

        long totalBooks = books.size();
        long totalOrders = orders.size();
        long totalCategories = categoryRepository.count();
        
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long lowStockBooks = books.stream()
                .filter(b -> b.getStockQuantity() < 5)
                .count();
        
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);

        return new AdminStats(
                totalBooks,
                totalOrders,
                totalCategories,
                totalRevenue,
                lowStockBooks,
                pendingOrders
        );
    }

    public List<Book> getAllBooksForAdmin() {
        return bookRepository.findAll();
    }

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Book book) {
        return bookRepository.save(book);
    }

    public void deleteBook(UUID bookId) {
        bookRepository.deleteById(bookId);
    }

    public List<Category> getAllCategoriesForAdmin() {
        return categoryRepository.findAll();
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Category updateCategory(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(UUID categoryId) {
        categoryRepository.deleteById(categoryId);
    }

    public List<Order> getAllOrdersForAdmin() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Order updateOrderStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}

