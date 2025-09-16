package com.booklio.booklio.service;

import com.booklio.booklio.domain.Book;
import com.booklio.booklio.domain.BookStatus;
import com.booklio.booklio.domain.User;
import com.booklio.booklio.repository.BookRepository;
import jakarta.validation.constraints.AssertFalse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {
    private final BookRepository bookRepository;
    //private final UserService userService;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book save(Book book) {
        return bookRepository.save(book);
    }

    public Optional<Book> findById(UUID id) {
        return bookRepository.findById(id);
    }

    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    public Page<Book> findAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public List<Book> findAvailableBooks() {
        return bookRepository.findByStatus(BookStatus.AVAILABLE);
    }

    public List<Book> findBooksByOwner(UUID owner) {
        return bookRepository.findByOwnerId(owner);
    }

    public List<Book> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Book> searchAvailableBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .filter(book -> book.getStatus() == BookStatus.AVAILABLE)
                .toList();
    }

    @Transactional
    public Book createBook(Book book, User owner) {
        book.setOwner(owner);
        book.setStatus(BookStatus.AVAILABLE);
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(UUID bookId, Book bookDetails) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (bookDetails.getTitle() != null) {
            book.setTitle(bookDetails.getTitle());
        }
        if (bookDetails.getAuthor() != null) {
            book.setAuthor(bookDetails.getAuthor());
        }
        if (bookDetails.getPublisher() != null) {
            book.setPublisher(bookDetails.getPublisher());
        }
        if (bookDetails.getConditionLabel() != null) {
            book.setConditionLabel(bookDetails.getConditionLabel());
        }
        if (bookDetails.getPrice() != null) {
            book.setPrice(bookDetails.getPrice());
        }

        return bookRepository.save(book);
    }

    @Transactional
    public void markAsSold(UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setStatus(BookStatus.SOLD);
        bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        bookRepository.delete(book);
    }

    public boolean isBookAvailable(UUID bookId) {
        return bookRepository.findById(bookId)
                .map(book -> book.getStatus() == BookStatus.AVAILABLE)
                .orElse(false);
    }

    public boolean isBookOwnedBy(UUID bookId, UUID userId) {
        return bookRepository.findById(bookId)
                .map(book -> book.getOwner().getId().equals(userId))
                .orElse(false);
    }
}

