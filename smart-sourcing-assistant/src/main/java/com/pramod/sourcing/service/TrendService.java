package com.pramod.sourcing.service;

import com.pramod.sourcing.model.Quote;
import com.pramod.sourcing.repository.QuoteRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/** Moving-average price trend per supplier with a simple buy-now / wait signal. */
@Service
public class TrendService {

    public record TrendInfo(String supplierName, double latestPrice, double movingAverage,
                            double changePercent, String trend, String advice) {}

    private static final int WINDOW = 3;
    private final QuoteRepository quoteRepo;

    public TrendService(QuoteRepository quoteRepo) { this.quoteRepo = quoteRepo; }

    public List<TrendInfo> analyze(Long productId) {
        Map<String, List<Quote>> bySupplier = new LinkedHashMap<>();
        for (Quote q : quoteRepo.findByProductIdOrderByQuotedOnAscIdAsc(productId)) {
            bySupplier.computeIfAbsent(q.getSupplier().getName(), k -> new ArrayList<>()).add(q);
        }
        List<TrendInfo> out = new ArrayList<>();
        for (var e : bySupplier.entrySet()) {
            List<Quote> qs = e.getValue();
            double latest = qs.get(qs.size() - 1).getPrice();
            int from = Math.max(0, qs.size() - WINDOW);
            double ma = qs.subList(from, qs.size()).stream().mapToDouble(Quote::getPrice).average().orElse(latest);
            double change = ma == 0 ? 0 : (latest - ma) / ma * 100;

            String trend, advice;
            if (qs.size() < 2) { trend = "NOT_ENOUGH_DATA"; advice = "Collect more quotes"; }
            else if (change <= -3) { trend = "FALLING"; advice = "WAIT - price is dropping"; }
            else if (change >= 3) { trend = "RISING"; advice = "BUY NOW - price is climbing"; }
            else { trend = "STABLE"; advice = "Buy as needed"; }

            out.add(new TrendInfo(e.getKey(), latest, Math.round(ma * 100.0) / 100.0,
                Math.round(change * 100.0) / 100.0, trend, advice));
        }
        return out;
    }
}
