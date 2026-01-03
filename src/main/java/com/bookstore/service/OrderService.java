package com.bookstore.service;

import com.bookstore.dto.CartItem;
import com.bookstore.dto.CheckoutForm;
import com.bookstore.entity.*;
import com.bookstore.entity.enums.OrderStatus;
import com.bookstore.entity.enums.PaymentMethod;
import com.bookstore.entity.enums.PaymentStatus;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderItemRepository;
import com.bookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;

    public List<Order> getOrdersByUserId(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> getOrdersByGuestEmail(String email) {
        return orderRepository.findByGuestEmailOrderByCreatedAtDesc(email);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Order> getOrderById(UUID id) {
        return orderRepository.findById(id);
    }

    public Order createOrder(List<CartItem> cartItems, CheckoutForm form, UUID userId) {
        // Calculate totals
        BigDecimal subtotal = cartItems.stream()
                .map(item -> item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal shippingCost = BigDecimal.ZERO; // Free shipping
        BigDecimal total = subtotal.add(shippingCost);

        // Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setGuestEmail(userId == null ? form.getEmail() : null);
        order.setGuestPhone(userId == null ? form.getPhone() : null);
        order.setPaymentMethod(PaymentMethod.valueOf(form.getPaymentMethod().toUpperCase()));
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.PENDING);
        order.setSubtotal(subtotal);
        order.setShippingCost(shippingCost);
        order.setTotal(total);
        order.setShippingFullName(form.getFullName());
        order.setShippingPhone(form.getPhone());
        order.setShippingAddressLine1(form.getAddressLine1());
        order.setShippingAddressLine2(form.getAddressLine2());
        order.setShippingCity(form.getCity());
        order.setShippingState(form.getState());
        order.setShippingPostalCode(form.getPostalCode());
        order.setShippingCountry(form.getCountry() != null ? form.getCountry() : "Egypt");
        order.setNotes(form.getNotes());

        Order savedOrder = orderRepository.save(order);

        // Create order items and update stock
        List<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
            OrderItem item = new OrderItem();
            item.setOrder(savedOrder);
            item.setBook(cartItem.getBook());
            item.setBookId(cartItem.getBook().getId());
            item.setBookTitle(cartItem.getBook().getTitle());
            item.setBookAuthor(cartItem.getBook().getAuthor());
            item.setQuantity(cartItem.getQuantity());
            item.setUnitPrice(cartItem.getBook().getPrice());
            item.setTotalPrice(cartItem.getBook().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

            // Update stock
            Book book = cartItem.getBook();
            book.setStockQuantity(book.getStockQuantity() - cartItem.getQuantity());
            bookRepository.save(book);

            return item;
        }).collect(Collectors.toList());

        orderItemRepository.saveAll(orderItems);
        savedOrder.setOrderItems(orderItems);

        return savedOrder;
    }

    public Order updateOrderStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}

