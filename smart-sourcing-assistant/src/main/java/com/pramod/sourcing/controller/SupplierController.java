package com.pramod.sourcing.controller;

import com.pramod.sourcing.model.Supplier;
import com.pramod.sourcing.repository.SupplierRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
    private final SupplierRepository repo;
    public SupplierController(SupplierRepository repo) { this.repo = repo; }

    @GetMapping public List<Supplier> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Supplier> one(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping public Supplier create(@Valid @RequestBody Supplier s) { s.setId(null); return repo.save(s); }

    @PutMapping("/{id}")
    public ResponseEntity<Supplier> update(@PathVariable Long id, @Valid @RequestBody Supplier s) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        s.setId(id);
        return ResponseEntity.ok(repo.save(s));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
