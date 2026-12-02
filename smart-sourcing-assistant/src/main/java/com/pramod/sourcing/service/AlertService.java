package com.pramod.sourcing.service;

import com.pramod.sourcing.model.*;
import com.pramod.sourcing.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

/** Daily scheduled job that raises price-drop and late-delivery alerts. */
@Service
public class AlertService {

    private static final double DROP_THRESHOLD = 10.0; // percent
    private final QuoteRepository quoteRepo;
    private final DeliveryRepository deliveryRepo;
    private final ProductRepository productRepo;
    private final SupplierRepository supplierRepo;
    private final AlertRepository alertRepo;

    public AlertService(QuoteRepository quoteRepo, DeliveryRepository deliveryRepo,
                        ProductRepository productRepo, SupplierRepository supplierRepo,
                        AlertRepository alertRepo) {
        this.quoteRepo = quoteRepo;
        this.deliveryRepo = deliveryRepo;
        this.productRepo = productRepo;
        this.supplierRepo = supplierRepo;
        this.alertRepo = alertRepo;
    }

    @Scheduled(cron = "0 0 8 * * *") // every day at 08:00
    public int runChecks() {
        int created = 0;
        created += checkPriceDrops();
        created += checkLateDeliveries();
        return created;
    }

    private int checkPriceDrops() {
        int created = 0;
        for (Product p : productRepo.findAll()) {
            Map<Long, List<Quote>> bySupplier = new LinkedHashMap<>();
            for (Quote q : quoteRepo.findByProductIdOrderByQuotedOnAscIdAsc(p.getId())) {
                bySupplier.computeIfAbsent(q.getSupplier().getId(), k -> new ArrayList<>()).add(q);
            }
            for (List<Quote> qs : bySupplier.values()) {
                if (qs.size() < 2) continue;
                Quote last = qs.get(qs.size() - 1), prev = qs.get(qs.size() - 2);
                if (prev.getPrice() <= 0) continue;
                double change = (last.getPrice() - prev.getPrice()) / prev.getPrice() * 100;
                if (change <= -DROP_THRESHOLD) {
                    String msg = String.format("%s dropped %s price by %.1f%% (quote of %s)",
                        last.getSupplier().getName(), p.getName(), Math.abs(change), last.getQuotedOn());
                    created += save("PRICE_DROP", msg);
                }
            }
        }
        return created;
    }

    private int checkLateDeliveries() {
        int created = 0;
        for (Supplier s : supplierRepo.findAll()) {
            List<Delivery> done = deliveryRepo.findBySupplierIdOrderByPromisedDateAsc(s.getId()).stream()
                .filter(d -> d.getDeliveredDate() != null).toList();
            if (done.size() < 3) continue;
            List<Delivery> lastThree = done.subList(done.size() - 3, done.size());
            if (lastThree.stream().allMatch(Delivery::isLate)) {
                String msg = String.format("%s delivered late 3 times in a row (latest promised %s)",
                    s.getName(), lastThree.get(2).getPromisedDate());
                created += save("LATE_DELIVERY", msg);
            }
        }
        return created;
    }

    private int save(String type, String message) {
        if (alertRepo.existsByMessage(message)) return 0; // avoid duplicates
        alertRepo.save(new Alert(type, message));
        return 1;
    }
}
