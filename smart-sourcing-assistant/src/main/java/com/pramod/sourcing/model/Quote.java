package com.pramod.sourcing.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Quote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Supplier supplier;
    @ManyToOne(optional = false)
    private Product product;
    private double price;
    private LocalDate quotedOn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public LocalDate getQuotedOn() { return quotedOn; }
    public void setQuotedOn(LocalDate quotedOn) { this.quotedOn = quotedOn; }
}
