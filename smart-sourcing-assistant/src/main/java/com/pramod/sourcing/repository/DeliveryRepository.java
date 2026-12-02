package com.pramod.sourcing.repository;

import com.pramod.sourcing.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findBySupplierIdOrderByPromisedDateAsc(Long supplierId);
}
