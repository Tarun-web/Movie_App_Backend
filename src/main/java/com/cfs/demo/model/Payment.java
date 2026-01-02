package com.cfs.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data // Lombok annotation to generate getters and setters
@NoArgsConstructor // Lombok annotation to generate no-args constructor
@AllArgsConstructor // Lombok annotation to generate all-args constructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String transactionId;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDateTime paymentTime;

    @Column(nullable = false)
    private String paymentMethod; // e.g., CREDIT_CARD, DEBIT_CARD, UPI, etc.

    @Column(nullable = false)
    private String status; // e.g., SUCCESS, FAILED, PENDING

    @OneToOne(mappedBy = "payment")
    private Booking booking;

}
