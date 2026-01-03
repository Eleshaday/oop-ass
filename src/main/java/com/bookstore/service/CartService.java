package com.bookstore.service;

import com.bookstore.dto.CartItem;
import com.bookstore.entity.Book;
import com.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final BookRepository bookRepository;
    private static final String CART_SESSION_KEY = "cart_items";

    @SuppressWarnings("unchecked")
    public List<CartItem> getCartItems(HttpSession session) {
        List<CartItem> items = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        return items != null ? items : new ArrayList<>();
    }

    public void addToCart(HttpSession session, UUID bookId, Integer quantity) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isEmpty()) {
            throw new IllegalArgumentException("Book not found");
        }

        Book book = bookOpt.get();
        if (book.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough stock. Only " + book.getStockQuantity() + " copies available");
        }

        List<CartItem> items = getCartItems(session);
        Optional<CartItem> existingItem = items.stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;
            if (newQuantity > book.getStockQuantity()) {
                throw new IllegalArgumentException("Not enough stock. Only " + book.getStockQuantity() + " copies available");
            }
            item.setQuantity(newQuantity);
        } else {
            items.add(new CartItem(book, quantity));
        }

        session.setAttribute(CART_SESSION_KEY, items);
    }

    public void removeFromCart(HttpSession session, UUID bookId) {
        List<CartItem> items = getCartItems(session);
        items.removeIf(item -> item.getBook().getId().equals(bookId));
        session.setAttribute(CART_SESSION_KEY, items);
    }

    public void updateQuantity(HttpSession session, UUID bookId, Integer quantity) {
        if (quantity < 1) {
            removeFromCart(session, bookId);
            return;
        }

        List<CartItem> items = getCartItems(session);
        Optional<CartItem> itemOpt = items.stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (quantity > item.getBook().getStockQuantity()) {
                throw new IllegalArgumentException("Not enough stock. Only " + item.getBook().getStockQuantity() + " copies available");
            }
            item.setQuantity(quantity);
            session.setAttribute(CART_SESSION_KEY, items);
        }
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public BigDecimal getTotal(HttpSession session) {
        return getCartItems(session).stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getItemCount(HttpSession session) {
        return getCartItems(session).stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}

