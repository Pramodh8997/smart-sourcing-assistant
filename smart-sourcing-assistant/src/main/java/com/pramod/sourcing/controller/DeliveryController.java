package com.pramod.sourcing.controller;

import com.pramod.sourcing.model.Delivery;
import com.pramod.sourcing.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    public record DeliveryRequest(@NotNull Long supplierId, @NotNull Long productId,
                                  @NotNull LocalDate promisedDate, LocalDate deliveredDate) {}

    private final DeliveryRepository deliveries;
    private final SupplierRepository suppliers;
    private final ProductRepository products;

    public DeliveryController(DeliveryRepository deliveries, SupplierRepository suppliers, ProductRepository products) {
        this.deliveries = deliveries; this.suppliers = suppliers; this.products = products;
    }

    @GetMapping public List<Delivery> all() { return deliveries.findAll(); }

    @PostMapping
    public Delivery create(@Valid @RequestBody DeliveryRequest r) {
        Delivery d = new Delivery();
        d.setSupplier(suppliers.findById(r.supplierId()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Supplier not found")));
        d.setProduct(products.findById(r.productId()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found")));
        d.setPromisedDate(r.promisedDate());
        d.setDeliveredDate(r.deliveredDate());
        return deliveries.save(d);
    }
}
