package com.bookstore.repository;

import com.bookstore.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {
    List<Book> findByCategoryId(UUID categoryId);
    
    List<Book> findByIsFeaturedTrue();
    
    List<Book> findByIsBestsellerTrue();
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0")
    List<Book> findAvailableBooks();
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0 AND b.isFeatured = true")
    List<Book> findAvailableFeaturedBooks();
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0 AND b.isBestseller = true")
    List<Book> findAvailableBestsellerBooks();
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0 AND " +
           "(LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Book> searchBooks(@Param("search") String search);
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0 AND b.categoryId = :categoryId")
    List<Book> findByCategoryIdAndAvailable(@Param("categoryId") UUID categoryId);
    
    @Query("SELECT b FROM Book b WHERE b.stockQuantity > 0 AND b.isFeatured = true AND b.categoryId = :categoryId")
    List<Book> findFeaturedByCategoryId(@Param("categoryId") UUID categoryId);
}

