package com.booklio.booklio.repository;

import com.booklio.booklio.domain.Book;
import com.booklio.booklio.domain.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {
    List<Book> findByStatus(BookStatus status);
    List<Book> findByOwnerId(UUID ownerId);
    List<Book> findByTitleContainingIgnoreCase(String title);
}
