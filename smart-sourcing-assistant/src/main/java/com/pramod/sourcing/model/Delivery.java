package com.pramod.sourcing.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Delivery {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Supplier supplier;
    @ManyToOne(optional = false)
    private Product product;
    private LocalDate promisedDate;
    private LocalDate deliveredDate; // null = not delivered yet

    public boolean isLate() {
        return deliveredDate != null && deliveredDate.isAfter(promisedDate);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public LocalDate getPromisedDate() { return promisedDate; }
    public void setPromisedDate(LocalDate promisedDate) { this.promisedDate = promisedDate; }
    public LocalDate getDeliveredDate() { return deliveredDate; }
    public void setDeliveredDate(LocalDate deliveredDate) { this.deliveredDate = deliveredDate; }
}
