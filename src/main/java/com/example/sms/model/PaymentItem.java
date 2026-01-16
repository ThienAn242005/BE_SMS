package com.example.sms.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "payment_items")
public class PaymentItem {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Payment payment;

    @ManyToOne
    private Course course;

    private Integer credits;
    private Double amount;

    private String status; // UNPAID | PAID
}
