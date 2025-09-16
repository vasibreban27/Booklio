package com.booklio.booklio.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue
    private UUID id;
    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Builder.Default
    @Column(nullable = false)
    private Integer balance = 0;

    @Builder.Default
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Book> booksForSale = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "buyer")
    private List<Order> ordersAsBuyer = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "seller")
    private List<Order> ordersAsSeller = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getBalance() {
        return balance;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    public List<Book> getBooksForSale() {
        return booksForSale;
    }

    public void setBooksForSale(List<Book> booksForSale) {
        this.booksForSale = booksForSale;
    }

    public List<Order> getOrdersAsBuyer() {
        return ordersAsBuyer;
    }

    public void setOrdersAsBuyer(List<Order> ordersAsBuyer) {
        this.ordersAsBuyer = ordersAsBuyer;
    }

    public List<Order> getOrdersAsSeller() {
        return ordersAsSeller;
    }

    public void setOrdersAsSeller(List<Order> ordersAsSeller) {
        this.ordersAsSeller = ordersAsSeller;
    }
}
