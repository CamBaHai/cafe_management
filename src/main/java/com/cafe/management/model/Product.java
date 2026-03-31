package com.cafe.management.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "products")
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double price;
    private String category; // Ví dụ: Đồ uống, Đồ ăn sáng...
    private String imageUrl; // Lưu đường dẫn ảnh hoặc để trống nếu dùng ảnh mặc định
}