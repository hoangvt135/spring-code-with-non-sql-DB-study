package com.example.demo.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.example.demo.category.Category;

@Getter
@Setter
@Entity
@Table(name="Product")
public class Product{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    private Double price;

    @Column(length = 2000)
    private String description;

    private String imagePath;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    public Product() {}
}