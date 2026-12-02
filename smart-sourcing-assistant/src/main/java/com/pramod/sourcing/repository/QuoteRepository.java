package com.pramod.sourcing.repository;

import com.pramod.sourcing.model.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
    List<Quote> findByProductIdOrderByQuotedOnAscIdAsc(Long productId);
}
