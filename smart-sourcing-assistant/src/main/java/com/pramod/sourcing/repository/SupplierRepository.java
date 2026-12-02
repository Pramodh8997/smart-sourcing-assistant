package com.pramod.sourcing.repository;

import com.pramod.sourcing.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {}
