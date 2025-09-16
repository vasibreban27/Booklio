package com.booklio.booklio.web;

import com.booklio.booklio.domain.Book;
import com.booklio.booklio.domain.User;
import com.booklio.booklio.service.AuthService;
import com.booklio.booklio.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Pageable;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;
    private final AuthService authService;

    public BookController(BookService bookService, AuthService authService) {
        this.bookService = bookService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<?> getAllBooks(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10")int size){
        Pageable pageable = (Pageable) PageRequest.of(page,size);
        Page<Book> books = bookService.findAllBooks((org.springframework.data.domain.Pageable) pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableBooks() {
        return ResponseEntity.ok(bookService.findAvailableBooks());
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchBooks(@RequestParam String title) {
        return ResponseEntity.ok(bookService.searchAvailableBooksByTitle(title));
    }

    @GetMapping("/my-books")
    public ResponseEntity<?> getMyBooks() {
        UUID currentUserId = authService.getCurrentUserId();
        if(currentUserId == null) {
            return ResponseEntity.status(401).body(Map.of("error","Not authenticated."));
        }
        return ResponseEntity.ok(bookService.findBooksByOwner(currentUserId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable UUID id) {
        return bookService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createBook(@Valid @RequestBody Book book) {
        try{
            User owner = authService.getCurrentUser();
            if(owner == null) {
                return ResponseEntity.status(401).body(Map.of("error","Not authenticated."));
            }
            Book createdBook = bookService.createBook(book, owner);
            return ResponseEntity.ok(createdBook);
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable UUID id, @Valid @RequestBody Book bookDetails) {
        try{
            UUID currentUserId = authService.getCurrentUserId();
            if(currentUserId == null) {
                return ResponseEntity.status(401).body(Map.of("error","Not authenticated."));
            }
            if(!bookService.isBookOwnedBy(id, currentUserId)) {
                return ResponseEntity.status(401).body(Map.of("error","Not authorized to update this book."));
            }
            Book updatedBook = bookService.updateBook(id, bookDetails);
            return ResponseEntity.ok(updatedBook);
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable UUID id) {
        try{
            UUID currentUserId = authService.getCurrentUserId();
            if(currentUserId == null) {
                return ResponseEntity.status(401).body(Map.of("error","Not authenticated."));
            }
            if(!bookService.isBookOwnedBy(id, currentUserId)) {
                return ResponseEntity.status(401).body(Map.of("error","Not authorized to delete this book."));
            }
            bookService.deleteBook(id);
            return ResponseEntity.ok(Map.of("message","Book deleted successfully"));
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkAvailability(@PathVariable UUID id) {
        boolean isAvailable = bookService.isBookAvailable(id);
        return ResponseEntity.ok(Map.of("available", isAvailable));
    }
}
