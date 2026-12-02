package com.pramod.sourcing.controller;

import com.pramod.sourcing.model.*;
import com.pramod.sourcing.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class QuoteController {

    public record QuoteRequest(@NotNull Long supplierId, @NotNull Long productId,
                               @Positive double price, LocalDate quotedOn) {}
    public record PricePoint(LocalDate date, double price) {}

    private final QuoteRepository quotes;
    private final SupplierRepository suppliers;
    private final ProductRepository products;

    public QuoteController(QuoteRepository quotes, SupplierRepository suppliers, ProductRepository products) {
        this.quotes = quotes; this.suppliers = suppliers; this.products = products;
    }

    @PostMapping("/quotes")
    public Quote create(@Valid @RequestBody QuoteRequest r) {
        Quote q = new Quote();
        q.setSupplier(suppliers.findById(r.supplierId()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Supplier not found")));
        q.setProduct(products.findById(r.productId()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found")));
        q.setPrice(r.price());
        q.setQuotedOn(r.quotedOn() != null ? r.quotedOn() : LocalDate.now());
        return quotes.save(q);
    }

    @GetMapping("/products/{productId}/quotes")
    public List<Quote> byProduct(@PathVariable Long productId) {
        return quotes.findByProductIdOrderByQuotedOnAscIdAsc(productId);
    }

    /** Price history grouped by supplier name, used by the dashboard line chart. */
    @GetMapping("/products/{productId}/price-history")
    public Map<String, List<PricePoint>> history(@PathVariable Long productId) {
        Map<String, List<PricePoint>> out = new LinkedHashMap<>();
        for (Quote q : quotes.findByProductIdOrderByQuotedOnAscIdAsc(productId)) {
            out.computeIfAbsent(q.getSupplier().getName(), k -> new ArrayList<>())
               .add(new PricePoint(q.getQuotedOn(), q.getPrice()));
        }
        return out;
    }

    @DeleteMapping("/quotes/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!quotes.existsById(id)) return ResponseEntity.notFound().build();
        quotes.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
