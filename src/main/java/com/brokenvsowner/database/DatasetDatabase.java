package com.brokenvsowner.database;

import com.brokenvsowner.model.DataOffer;
import com.brokenvsowner.model.Dataset;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dataset offer catalog.
 *
 * The DataBroker's Raison project negotiates price only when Price > 2000 EUR (high price).
 * At Price &lt;= 2000 EUR (medium price), it accepts for medium/high quality with short duration.
 *
 * With a 10% price reduction step per round:
 *   - 3-round deal : P x 0.80 &lt;= 2000, so P between 2223 and 2500 EUR
 *   - 4-round deal : P x 0.70 &lt;= 2000, so P between 2501 and 2857 EUR
 *
 * [0]         Direct accept  (12%): price already &lt;= 2000 EUR
 * [1][2][3]   3-round deal   (38%): price 2300-2500 EUR, drops to &lt;= 2000 in 2 reductions
 * [4][5][6]   4-round deal   (38%): price 2600-2800 EUR, drops to &lt;= 2000 in 3 reductions
 * [7]         No deal        (12%): floor > 2000, Owner hits floor before Broker accepts
 */
public class DatasetDatabase {

    private static final List<DataOffer> offers = new ArrayList<>();
    private static final Random random = new Random();

    static {

        // [0] Direct accept
        // Medium quality, price 1200 EUR (medium price, &lt;= 2000) -> broker accepts round 1
        // quality = 6*0.40 + 6*0.25 + 8*0.20 + 6*0.15 = 6.4
        offers.add(new DataOffer(
                new Dataset("Web Analytics Aggregated", 10, "aggregated", 150_000, "segment"),
                1200, 6, 500, 3
        ));

        // [1][2][3] 3-round deals
        // Price drops to &lt;= 2000 after exactly 2 reductions (deal at round 3)

        // [1] High quality (9.6) - step=230: 2300 -> 2070 -> 1840 (accept)
        offers.add(new DataOffer(
                new Dataset("Customer Behavior 2025", 2, "primary", 500_000, "individual"),
                2300, 9, 1100, 6
        ));

        // [2] High quality (10.0) - step=240: 2400 -> 2160 -> 1920 (accept)
        offers.add(new DataOffer(
                new Dataset("Financial Analytics Premium", 1, "primary", 2_000_000, "individual"),
                2400, 6, 1200, 3
        ));

        // [3] Medium quality (6.0) - step=250: 2500 -> 2250 -> 2000 (accept)
        offers.add(new DataOffer(
                new Dataset("Market Research Q3 2025", 8, "aggregated", 80_000, "segment"),
                2500, 6, 1000, 3
        ));

        // [4][5][6] 4-round deals
        // Price drops to &lt;= 2000 after exactly 3 reductions (deal at round 4)

        // [4] High quality (8.8) - step=260: 2600 -> 2340 -> 2080 -> 1820 (accept)
        offers.add(new DataOffer(
                new Dataset("Healthcare Synthetic Records", 4, "primary", 300_000, "individual"),
                2600, 9, 1300, 6
        ));

        // [5] High quality (8.4) - step=270: 2700 -> 2430 -> 2160 -> 1890 (accept)
        offers.add(new DataOffer(
                new Dataset("Social Media Intelligence", 1, "aggregated", 3_000_000, "segment"),
                2700, 12, 1400, 6
        ));

        // [6] Medium quality (6.8) - step=280: 2800 -> 2520 -> 2240 -> 1960 (accept)
        offers.add(new DataOffer(
                new Dataset("E-commerce Product Catalog", 15, "primary", 50_000, "individual"),
                2800, 6, 1200, 3
        ));

        // [7] No deal
        // Floor (3000) > 2000 (acceptance threshold) -> Owner hits floor, rejects negotiation
        // step=400: 4000 -> 3600 -> 3200 -> 3000 (floor) -> DataOwner rejects
        offers.add(new DataOffer(
                new Dataset("Healthcare Records Premium", 4, "primary", 300_000, "individual"),
                4000, -1, 3000, -1
        ));
    }

    /** Returns a randomly selected offer from the catalog. */
    public static DataOffer getRandomOffer() {
        return offers.get(random.nextInt(offers.size()));
    }

    /**
     * Returns the offer at the given index.
     *
     * @param index position in the catalog (0-based)
     * @return the corresponding {@link DataOffer}
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public static DataOffer getOffer(int index) {
        if (index < 0 || index >= offers.size()) {
            throw new IndexOutOfBoundsException("Invalid index: " + index + " (max=" + (offers.size() - 1) + ")");
        }
        return offers.get(index);
    }

    /** Prints the full catalog to stdout. */
    public static void printAll() {
        System.out.println("=== Dataset offer database ===");
        for (int i = 0; i < offers.size(); i++) {
            System.out.printf("[%d] %s%n", i, offers.get(i));
        }
    }
}
