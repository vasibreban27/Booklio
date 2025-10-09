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
    @Setter
    @Getter
    @Id
    @GeneratedValue
    private UUID id;
    @Setter
    @Getter
    @Column(unique = true, nullable = false)
    private String username;

    @Setter
    @Getter
    @Column(unique = true, nullable = false)
    private String email;

    @Setter
    @Getter
    @Column(nullable = false)
    private String password;

    @Setter
    @Getter
    @Builder.Default
    @Column(nullable = false)
    private Integer balance = 0;

    @Setter
    @Getter
    @Builder.Default
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Book> booksForSale = new ArrayList<>();

    @Setter
    @Getter
    @Builder.Default
    @OneToMany(mappedBy = "buyer")
    private List<Order> ordersAsBuyer = new ArrayList<>();

    @Setter
    @Getter
    @Builder.Default
    @OneToMany(mappedBy = "seller")
    private List<Order> ordersAsSeller = new ArrayList<>();

    @Builder.Default
    @Column(nullable = false)
    private Boolean enabled = false; // becomes true after user validate email

    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmailConfirmationToken> confirmationTokens = new ArrayList<>();

}
