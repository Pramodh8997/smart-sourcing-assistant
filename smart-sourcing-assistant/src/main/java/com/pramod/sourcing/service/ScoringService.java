package com.pramod.sourcing.service;

import com.pramod.sourcing.model.Delivery;
import com.pramod.sourcing.model.Quote;
import com.pramod.sourcing.repository.DeliveryRepository;
import com.pramod.sourcing.repository.QuoteRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Weighted multi-criteria supplier scoring.
 *   priceScore    = cheapest latest price / this supplier's latest price   (0..1)
 *   deliveryScore = on-time deliveries / completed deliveries              (0..1)
 *   qualityScore  = qualityRating / 5                                      (0..1)
 *   finalScore    = 100 * (wPrice*price + wDelivery*delivery + wQuality*quality)
 * Weights are normalised so they always add up to 1.
 */
@Service
public class ScoringService {

    public record ScoredSupplier(Long supplierId, String supplierName, double latestPrice,
                                 double priceScore, double deliveryScore, double qualityScore,
                                 double finalScore, String explanation) {}

    private final QuoteRepository quoteRepo;
    private final DeliveryRepository deliveryRepo;

    public ScoringService(QuoteRepository quoteRepo, DeliveryRepository deliveryRepo) {
        this.quoteRepo = quoteRepo;
        this.deliveryRepo = deliveryRepo;
    }

    public List<ScoredSupplier> rank(Long productId, double wPrice, double wDelivery, double wQuality, int top) {
        double sum = wPrice + wDelivery + wQuality;
        if (sum <= 0) { wPrice = 0.5; wDelivery = 0.3; wQuality = 0.2; sum = 1; }
        wPrice /= sum; wDelivery /= sum; wQuality /= sum;

        // latest quote per supplier (list is ordered oldest -> newest, so later ones overwrite)
        Map<Long, Quote> latest = new LinkedHashMap<>();
        for (Quote q : quoteRepo.findByProductIdOrderByQuotedOnAscIdAsc(productId)) {
            latest.put(q.getSupplier().getId(), q);
        }
        if (latest.isEmpty()) return List.of();

        double minPrice = latest.values().stream().mapToDouble(Quote::getPrice).min().orElse(1);
        List<ScoredSupplier> result = new ArrayList<>();
        for (Quote q : latest.values()) {
            double priceScore = q.getPrice() <= 0 ? 0 : minPrice / q.getPrice();
            double deliveryScore = onTimeRate(q.getSupplier().getId());
            double qualityScore = q.getSupplier().getQualityRating() / 5.0;
            double finalScore = 100 * (wPrice * priceScore + wDelivery * deliveryScore + wQuality * qualityScore);

            String explanation = String.format(
                "Price %.0f%% of best, on-time delivery %.0f%%, quality %.1f/5 -> score %.1f",
                priceScore * 100, deliveryScore * 100, q.getSupplier().getQualityRating(), finalScore);

            result.add(new ScoredSupplier(q.getSupplier().getId(), q.getSupplier().getName(), q.getPrice(),
                round(priceScore), round(deliveryScore), round(qualityScore), round(finalScore), explanation));
        }
        result.sort(Comparator.comparingDouble(ScoredSupplier::finalScore).reversed());
        return result.size() > top ? result.subList(0, top) : result;
    }

    private double onTimeRate(Long supplierId) {
        List<Delivery> done = deliveryRepo.findBySupplierIdOrderByPromisedDateAsc(supplierId).stream()
            .filter(d -> d.getDeliveredDate() != null).toList();
        if (done.isEmpty()) return 0.5; // neutral when no history
        long onTime = done.stream().filter(d -> !d.isLate()).count();
        return (double) onTime / done.size();
    }

    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
