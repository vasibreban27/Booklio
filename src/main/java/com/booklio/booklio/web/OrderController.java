package com.booklio.booklio.web;

import com.booklio.booklio.domain.Order;
import com.booklio.booklio.domain.OrderStatus;
import com.booklio.booklio.service.AuthService;
import com.booklio.booklio.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")

public class OrderController {
    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderService.findAllOrders());
    }

    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders() {
        UUID currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        return ResponseEntity.ok(Map.of(
                "asBuyer", orderService.findOrdersByBuyer(currentUserId),
                "asSeller", orderService.findOrdersBySeller(currentUserId)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable UUID id) {
        return orderService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, UUID> request) {
        try {
            UUID bookId = request.get("bookId");
            UUID currentUserId = authService.getCurrentUserId();

            if (currentUserId == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
            }

            Order order = orderService.createOrder(bookId, currentUserId);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable UUID id) {
        try {
            Order order = orderService.completeOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable UUID id) {
        try {
            UUID currentUserId = authService.getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
            }

            if (!orderService.canUserCancelOrder(id, currentUserId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Not authorized to cancel this order"));
            }

            Order order = orderService.cancelOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status/pending")
    public ResponseEntity<?> getPendingOrders() {
        return ResponseEntity.ok(orderService.findOrdersByStatus(OrderStatus.PENDING));
    }

    @PostMapping("/process-pending")
    public ResponseEntity<?> processPendingOrders() {
        try {
            orderService.processPendingOrders();
            return ResponseEntity.ok(Map.of("message", "Pending orders processed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}