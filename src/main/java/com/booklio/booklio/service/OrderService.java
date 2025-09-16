package com.booklio.booklio.service;

import com.booklio.booklio.domain.*;
import com.booklio.booklio.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final BookService bookService;
    private final UserService userService;

    public OrderService(OrderRepository orderRepository, BookService bookService, UserService userService) {
        this.orderRepository = orderRepository;
        this.bookService = bookService;
        this.userService = userService;
    }
    public Optional<Order> findById(UUID id) {
        return orderRepository.findById(id);
    }

    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> findOrdersByBuyer(UUID buyerId) {
        User buyer = userService.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
        return orderRepository.findByBuyer(buyer);
    }

    public List<Order> findOrdersBySeller(UUID sellerId) {
        User seller = userService.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        return orderRepository.findBySeller(seller);
    }

    public List<Order> findOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order createOrder(UUID bookId, UUID buyerId) {
        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        User buyer = userService.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        User seller = book.getOwner();


        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new RuntimeException("Book is not available for purchase");
        }

        if (buyer.getId().equals(seller.getId())) {
            throw new RuntimeException("Cannot buy your own book");
        }

        if (buyer.getBalance() < book.getPrice()) {
            throw new RuntimeException("Insufficient balance");
        }

        Order order = new Order();
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setBook(book);
        order.setStatus(OrderStatus.PENDING);

        return orderRepository.save(order);
    }

    @Transactional
    public Order completeOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order cannot be completed");
        }

        User buyer = order.getBuyer();
        User seller = order.getSeller();
        Book book = order.getBook();
        Integer price = book.getPrice();

        // transfer money
        userService.updateBalance(buyer, -price);
        userService.updateBalance(seller, price);

        //mark book as sold
        bookService.markAsSold(book.getId());

        // update status
        order.setStatus(OrderStatus.COMPLETED);

        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order cannot be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Transactional
    public void processPendingOrders() {
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);

        for (Order order : pendingOrders) {
            try {
                completeOrder(order.getId());
            } catch (Exception e) {
                System.err.println("Failed to process order " + order.getId() + ": " + e.getMessage());
            }
        }
    }

    public boolean canUserCancelOrder(UUID orderId, UUID userId) {
        return orderRepository.findById(orderId)
                .map(order -> order.getBuyer().getId().equals(userId) &&
                        order.getStatus() == OrderStatus.PENDING)
                .orElse(false);
    }
}