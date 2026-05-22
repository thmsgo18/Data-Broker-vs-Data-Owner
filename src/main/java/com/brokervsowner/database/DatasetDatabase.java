package com.brokervsowner.database;

import com.brokervsowner.model.DataOffer;
import com.brokervsowner.model.Dataset;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Catalogue des offres de datasets.
 * Couvre 4 comportements : acceptation directe, accord en 3 rounds,
 * accord en 4 rounds, et échec de négociation (prix plancher trop élevé).
 * Les prix sont calibrés pour que les réductions de 10% mènent au bon scénario.
 */
public class DatasetDatabase {

    private static final List<DataOffer> offers = new ArrayList<>();
    private static final Random random = new Random();

    static {

        // [0] Acceptation directe — prix déjà dans les clous du broker
        offers.add(new DataOffer(
                new Dataset("Web Analytics Aggregated", 10, "aggregated", 150_000, "segment"),
                1200, 6
        ));

        // [1][2][3] Accord en 3 rounds

        // [1] Customer Behavior 2025 — qualité haute
        offers.add(new DataOffer(
                new Dataset("Customer Behavior 2025", 2, "primary", 500_000, "individual"),
                2300, 9
        ));

        // [2] Financial Analytics Premium — qualité maximale
        offers.add(new DataOffer(
                new Dataset("Financial Analytics Premium", 1, "primary", 2_000_000, "individual"),
                2400, 6
        ));

        // [3] Market Research Q3 2025 — qualité moyenne
        offers.add(new DataOffer(
                new Dataset("Market Research Q3 2025", 8, "aggregated", 80_000, "segment"),
                2500, 6
        ));

        // [4][5][6] Accord en 4 rounds

        // [4] Healthcare Synthetic Records — qualité haute
        offers.add(new DataOffer(
                new Dataset("Healthcare Synthetic Records", 4, "primary", 300_000, "individual"),
                2600, 9
        ));

        // [5] Social Media Intelligence — qualité haute
        offers.add(new DataOffer(
                new Dataset("Social Media Intelligence", 1, "aggregated", 3_000_000, "segment"),
                2700, 12
        ));

        // [6] E-commerce Product Catalog — qualité moyenne
        offers.add(new DataOffer(
                new Dataset("E-commerce Product Catalog", 15, "primary", 50_000, "individual"),
                2800, 6
        ));

        // [7] Pas d'accord — prix plancher trop élevé pour le broker
        offers.add(new DataOffer(
                new Dataset("Healthcare Records Premium", 4, "primary", 300_000, "individual"),
                4000, -1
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
