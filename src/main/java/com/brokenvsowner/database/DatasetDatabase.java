package com.brokenvsowner.database;

import com.brokenvsowner.model.DataOffer;
import com.brokenvsowner.model.Dataset;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Database of available dataset offers for the DataOwner.
 * Designed to produce varied negotiation scenarios with the default MaxNeg of 1500 EUR
 * and a price reduction step of 10% per round over 5 rounds max.
 *
 * Scenario breakdown (with default MaxNeg=1500 EUR):
 * [0] Customer Behavior 2025   : HIGH quality, price negotiation -> deal reached at round 3-4
 * [1] Financial Analytics      : HIGH quality, price negotiation -> quick deal at round 2
 * [2] Healthcare Records       : HIGH quality, floor too high    -> no deal possible
 * [3] Social Media Intelligence: HIGH quality, price + duration  -> deal after 1-2 rounds
 * [4] Market Research Q3       : MEDIUM quality, price negot.   -> deal at round 3
 * [5] E-commerce Catalog       : MEDIUM quality, duration negot. -> depends on broker
 * [6] Web Analytics Aggregated : MEDIUM-LOW, low price          -> fast accept
 * [7] Historical Census Data   : LOW quality, very cheap        -> fast accept or reject
 */
public class DatasetDatabase {

    private static final List<DataOffer> offers = new ArrayList<>();
    private static final Random random = new Random();

    static {
        // --- High quality (score >= 7) ---

        // [0] High quality, price starts above MaxNeg but floor below -> deal reachable
        // Price: 2000 -> 1800 -> 1600 -> 1400 (accepted, below 1500) ~ round 3-4
        offers.add(new DataOffer(
                new Dataset("Customer Behavior 2025", 2, "primary", 500_000, "individual"),
                2000, -1, 1100, 12
                // quality=9.6, price=2000, floor=1100, duration=unlimited, minDur=12
        ));

        // [1] High quality, price just above MaxNeg -> deal in 2 rounds
        // Price: 1700 -> 1530 -> 1360 (accepted) ~ round 2-3
        offers.add(new DataOffer(
                new Dataset("Financial Analytics Premium", 1, "primary", 2_000_000, "individual"),
                1700, 24, 800, 12
                // quality=10.0, price=1700, floor=800, duration=24, minDur=12
        ));

        // [2] High quality but floor too high -> negotiation always fails (realistic no-deal)
        // Price: 3500, floor=2500 > MaxNeg=1500 -> never reaches a deal
        offers.add(new DataOffer(
                new Dataset("Healthcare Records Premium", 4, "primary", 300_000, "individual"),
                3500, -1, 2500, -1
                // quality=8.8, price=3500, floor=2500, duration=unlimited, minDur=unlimited
        ));

        // [3] High quality, price slightly above MaxNeg, unlimited duration -> mixed negotiation
        // Price: 1600 -> 1440 (accepted) + potential duration negotiation
        offers.add(new DataOffer(
                new Dataset("Social Media Intelligence", 1, "aggregated", 3_000_000, "segment"),
                1600, -1, 700, 6
                // quality=8.4, price=1600, floor=700, duration=unlimited, minDur=6
        ));

        // --- Medium quality (4 <= score < 7) ---

        // [4] Medium quality, price above MaxNeg, floor reachable -> deal after 3 rounds
        // Price: 1700 -> 1530 -> 1360 (accepted) ~ round 3
        offers.add(new DataOffer(
                new Dataset("Market Research Q3 2025", 8, "aggregated", 80_000, "segment"),
                1700, 12, 700, 6
                // quality=6.0, price=1700, floor=700, duration=12, minDur=6
        ));

        // [5] Medium quality, medium price, long duration -> duration negotiation expected
        // Price 900 (below MaxNeg) but unlimited duration -> broker negotiates duration
        offers.add(new DataOffer(
                new Dataset("E-commerce Product Catalog", 15, "primary", 50_000, "individual"),
                900, -1, 400, 6
                // quality=6.8, price=900, floor=400, duration=unlimited, minDur=6
        ));

        // [6] Medium-low quality, low price -> likely accepted quickly
        offers.add(new DataOffer(
                new Dataset("Aggregated Web Analytics", 20, "aggregated", 30_000, "aggregate"),
                450, 6, 200, 3
                // quality=4.75, price=450, floor=200, duration=6, minDur=3
        ));

        // --- Low quality (score < 4) ---

        // [7] Low quality, very low price -> accept or reject depending on duration/context
        offers.add(new DataOffer(
                new Dataset("Historical Census Archive", 36, "derived", 5_000, "aggregate"),
                350, 3, 150, 1
                // quality=2.8, price=350, floor=150, duration=3, minDur=1
        ));
    }

    public static List<DataOffer> getAllOffers() { return offers; }

    public static DataOffer getRandomOffer() {
        return offers.get(random.nextInt(offers.size()));
    }

    public static DataOffer getOffer(int index) {
        if (index < 0 || index >= offers.size()) {
            throw new IndexOutOfBoundsException("Invalid index: " + index + " (max=" + (offers.size() - 1) + ")");
        }
        return offers.get(index);
    }

    public static void printAll() {
        System.out.println("=== Dataset offer database ===");
        for (int i = 0; i < offers.size(); i++) {
            System.out.printf("[%d] %s%n", i, offers.get(i));
        }
    }
}
