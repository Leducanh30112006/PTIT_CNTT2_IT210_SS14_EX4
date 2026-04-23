package com.ra.ptit_cntt2_it210_ss14_ex4;



import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_name")
    private String productName;

    private int stock;

    public Product() {}

    public Product(String productName, int stock) {
        this.productName = productName;
        this.stock = stock;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}