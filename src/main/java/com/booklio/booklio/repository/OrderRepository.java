package com.booklio.booklio.repository;

import com.booklio.booklio.domain.Order;
import com.booklio.booklio.domain.OrderStatus;
import com.booklio.booklio.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByBuyer(User buyer);
    List<Order> findBySeller(User seller);
    List<Order> findByStatus(OrderStatus status);
}
