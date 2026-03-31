package com.cafe.management.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne // PHẢI CÓ DÒNG NÀY
    @JoinColumn(name = "user_id") // Khóa ngoại liên kết sang bảng User
    private User user;

    private LocalDateTime orderDate;
    private Double totalAmount;
    private String status;
}