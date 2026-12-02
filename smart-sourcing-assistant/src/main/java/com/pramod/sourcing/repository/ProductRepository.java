package com.pramod.sourcing.repository;

import com.pramod.sourcing.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {}
