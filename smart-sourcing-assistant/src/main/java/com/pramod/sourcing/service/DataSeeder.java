package com.pramod.sourcing.service;

import com.pramod.sourcing.model.*;
import com.pramod.sourcing.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Loads sample data on first start so the dashboard has something to show. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SupplierRepository suppliers;
    private final ProductRepository products;
    private final QuoteRepository quotes;
    private final DeliveryRepository deliveries;
    private final AlertService alertService;

    public DataSeeder(SupplierRepository suppliers, ProductRepository products, QuoteRepository quotes,
                      DeliveryRepository deliveries, AlertService alertService) {
        this.suppliers = suppliers;
        this.products = products;
        this.quotes = quotes;
        this.deliveries = deliveries;
        this.alertService = alertService;
    }

    @Override
    public void run(String... args) {
        if (suppliers.count() > 0) return;

        Supplier a = supplier("Apex Steels", "Chennai", 4.5);
        Supplier b = supplier("Bharat Metals", "Hyderabad", 3.8);
        Supplier c = supplier("Coastal Traders", "Visakhapatnam", 4.1);
        Product steel = product("TMT Steel Bars (per tonne)", "Steel");
        Product cement = product("Cement (per bag)", "Cement");

        // price history: days ago, price (oldest first)
        history(a, steel, new int[]{40, 30, 20, 10, 2}, new double[]{58000, 58500, 59000, 59200, 59500});
        history(b, steel, new int[]{40, 30, 20, 10, 2}, new double[]{57000, 57500, 57200, 56800, 49800}); // big drop
        history(c, steel, new int[]{40, 30, 20, 10, 2}, new double[]{58500, 58000, 58200, 58100, 58000});
        history(a, cement, new int[]{30, 20, 10, 2}, new double[]{390, 395, 400, 410});
        history(b, cement, new int[]{30, 20, 10, 2}, new double[]{385, 385, 390, 388});
        history(c, cement, new int[]{30, 20, 10, 2}, new double[]{400, 398, 395, 392});

        // deliveries: promised N days ago, delivered after a delay in days
        delivery(a, steel, 60, 0); delivery(a, steel, 45, 0); delivery(a, steel, 30, 1); delivery(a, steel, 15, 0);
        delivery(b, steel, 60, 3); delivery(b, steel, 45, 2); delivery(b, steel, 30, 4); delivery(b, steel, 15, 5); // always late
        delivery(c, steel, 60, 0); delivery(c, steel, 45, 1); delivery(c, steel, 30, 0); delivery(c, steel, 15, 2);

        alertService.runChecks();
    }

    private Supplier supplier(String name, String location, double rating) {
        Supplier s = new Supplier();
        s.setName(name); s.setLocation(location); s.setQualityRating(rating);
        return suppliers.save(s);
    }

    private Product product(String name, String category) {
        Product p = new Product();
        p.setName(name); p.setCategory(category);
        return products.save(p);
    }

    private void history(Supplier s, Product p, int[] daysAgo, double[] prices) {
        for (int i = 0; i < daysAgo.length; i++) {
            Quote q = new Quote();
            q.setSupplier(s); q.setProduct(p); q.setPrice(prices[i]);
            q.setQuotedOn(LocalDate.now().minusDays(daysAgo[i]));
            quotes.save(q);
        }
    }

    private void delivery(Supplier s, Product p, int promisedDaysAgo, int delayDays) {
        Delivery d = new Delivery();
        d.setSupplier(s); d.setProduct(p);
        d.setPromisedDate(LocalDate.now().minusDays(promisedDaysAgo));
        d.setDeliveredDate(LocalDate.now().minusDays(promisedDaysAgo).plusDays(delayDays));
        deliveries.save(d);
    }
}
