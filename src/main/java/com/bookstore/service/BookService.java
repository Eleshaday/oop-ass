package com.bookstore.service;

import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAvailableBooks();
    }

    public List<Book> getFeaturedBooks(int limit) {
        List<Book> books = bookRepository.findAvailableFeaturedBooks();
        if (limit > 0 && books.size() > limit) {
            return books.subList(0, limit);
        }
        return books;
    }

    public List<Book> getBestsellerBooks(int limit) {
        List<Book> books = bookRepository.findAvailableBestsellerBooks();
        if (limit > 0 && books.size() > limit) {
            return books.subList(0, limit);
        }
        return books;
    }

    public List<Book> getBooksByCategory(String categorySlug) {
        Optional<Category> category = categoryRepository.findBySlug(categorySlug);
        if (category.isPresent()) {
            return bookRepository.findByCategoryIdAndAvailable(category.get().getId());
        }
        return List.of();
    }

    public List<Book> searchBooks(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(searchTerm.trim());
    }

    public Optional<Book> getBookById(UUID id) {
        return bookRepository.findById(id);
    }

    public List<Book> getBooksWithFilters(String categorySlug, String search, Boolean featured, Boolean bestseller, Integer limit) {
        List<Book> books;

        if (categorySlug != null && !categorySlug.isEmpty()) {
            books = getBooksByCategory(categorySlug);
        } else if (search != null && !search.isEmpty()) {
            books = searchBooks(search);
        } else if (featured != null && featured) {
            books = getFeaturedBooks(limit != null ? limit : 0);
        } else if (bestseller != null && bestseller) {
            books = getBestsellerBooks(limit != null ? limit : 0);
        } else {
            books = getAllBooks();
        }

        // Apply limit if specified
        if (limit != null && limit > 0 && books.size() > limit) {
            books = books.subList(0, limit);
        }

        return books;
    }
}

