package com.brokervsowner.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Dataset.calculateQualityScore().
 * Formula: (freshness×0.40) + (origin×0.25) + (volume×0.20) + (granularity×0.15)
 */
class DatasetTest {

    // -------------------------------------------------------------------------
    // Score global (datasets du catalogue)
    // -------------------------------------------------------------------------

    @Test
    void perfectScore_allMaxValues() {
        // freshness<3→10, primary→10, >1M→10, individual→10
        Dataset d = new Dataset("Perfect", 1, "primary", 2_000_000, "individual");
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void minimumScore_allMinValues() {
        // freshness>24→2, derived→3, <1K→2, aggregate→3
        // (2×0.40)+(3×0.25)+(2×0.20)+(3×0.15) = 0.8+0.75+0.4+0.45 = 2.4
        Dataset d = new Dataset("Minimal", 36, "derived", 500, "aggregate");
        assertEquals(2.4, d.calculateQualityScore());
    }

    @Test
    void webAnalyticsAggregated_score6point4() {
        // Dataset[0] du catalogue : freshness=10→6, aggregated→6, 150K→8, segment→6
        // (6×0.40)+(6×0.25)+(8×0.20)+(6×0.15) = 2.4+1.5+1.6+0.9 = 6.4
        Dataset d = new Dataset("Web Analytics", 10, "aggregated", 150_000, "segment");
        assertEquals(6.4, d.calculateQualityScore());
    }

    @Test
    void customerBehavior_score9point6() {
        // Dataset[1] : freshness=2→10, primary→10, 500K→8, individual→10
        // (10×0.40)+(10×0.25)+(8×0.20)+(10×0.15) = 4.0+2.5+1.6+1.5 = 9.6
        Dataset d = new Dataset("Customer Behavior", 2, "primary", 500_000, "individual");
        assertEquals(9.6, d.calculateQualityScore());
    }

    @Test
    void financialPremium_score10point0() {
        // Dataset[2] : freshness=1→10, primary→10, 2M→10, individual→10
        Dataset d = new Dataset("Financial Premium", 1, "primary", 2_000_000, "individual");
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void marketResearch_score6point0() {
        // Dataset[3] : freshness=8→6, aggregated→6, 80K→6, segment→6
        // (6×0.40)+(6×0.25)+(6×0.20)+(6×0.15) = 2.4+1.5+1.2+0.9 = 6.0
        Dataset d = new Dataset("Market Research", 8, "aggregated", 80_000, "segment");
        assertEquals(6.0, d.calculateQualityScore());
    }

    @Test
    void healthcareSynthetic_score8point8() {
        // Dataset[4] : freshness=4→8, primary→10, 300K→8, individual→10
        // (8×0.40)+(10×0.25)+(8×0.20)+(10×0.15) = 3.2+2.5+1.6+1.5 = 8.8
        Dataset d = new Dataset("Healthcare Synthetic", 4, "primary", 300_000, "individual");
        assertEquals(8.8, d.calculateQualityScore());
    }

    @Test
    void socialMedia_score8point4() {
        // Dataset[5] : freshness=1→10, aggregated→6, 3M→10, segment→6
        // (10×0.40)+(6×0.25)+(10×0.20)+(6×0.15) = 4.0+1.5+2.0+0.9 = 8.4
        Dataset d = new Dataset("Social Media", 1, "aggregated", 3_000_000, "segment");
        assertEquals(8.4, d.calculateQualityScore());
    }

    @Test
    void ecommerce_score6point8() {
        // Dataset[6] : freshness=15→4, primary→10, 50K→6, individual→10
        // (4×0.40)+(10×0.25)+(6×0.20)+(10×0.15) = 1.6+2.5+1.2+1.5 = 6.8
        Dataset d = new Dataset("E-commerce", 15, "primary", 50_000, "individual");
        assertEquals(6.8, d.calculateQualityScore());
    }

    // -------------------------------------------------------------------------
    // Fraicheur — valeurs limites
    // -------------------------------------------------------------------------

    @Test
    void freshness_lessThan3months_returns10() {
        Dataset d = new Dataset("X", 2, "primary", 2_000_000, "individual");
        // (10×0.40)+(10×0.25)+(10×0.20)+(10×0.15) = 10.0
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void freshness_exactly3months_returns8() {
        // 3 n'est pas < 3, mais <= 6 → score fraicheur = 8
        Dataset d = new Dataset("X", 3, "primary", 2_000_000, "individual");
        // (8×0.40)+(10×0.25)+(10×0.20)+(10×0.15) = 3.2+2.5+2.0+1.5 = 9.2
        assertEquals(9.2, d.calculateQualityScore());
    }

    @Test
    void freshness_exactly6months_returns8() {
        Dataset d = new Dataset("X", 6, "primary", 2_000_000, "individual");
        assertEquals(9.2, d.calculateQualityScore());
    }

    @Test
    void freshness_7months_returns6() {
        // 7 > 6, <= 12 → fraicheur = 6
        Dataset d = new Dataset("X", 7, "primary", 2_000_000, "individual");
        // (6×0.40)+(10×0.25)+(10×0.20)+(10×0.15) = 2.4+2.5+2.0+1.5 = 8.4
        assertEquals(8.4, d.calculateQualityScore());
    }

    @Test
    void freshness_exactly12months_returns6() {
        Dataset d = new Dataset("X", 12, "primary", 2_000_000, "individual");
        assertEquals(8.4, d.calculateQualityScore());
    }

    @Test
    void freshness_13months_returns4() {
        // 13 > 12, <= 24 → fraicheur = 4
        Dataset d = new Dataset("X", 13, "primary", 2_000_000, "individual");
        // (4×0.40)+(10×0.25)+(10×0.20)+(10×0.15) = 1.6+2.5+2.0+1.5 = 7.6
        assertEquals(7.6, d.calculateQualityScore());
    }

    @Test
    void freshness_exactly24months_returns4() {
        Dataset d = new Dataset("X", 24, "primary", 2_000_000, "individual");
        assertEquals(7.6, d.calculateQualityScore());
    }

    @Test
    void freshness_25months_returns2() {
        // 25 > 24 → fraicheur = 2
        Dataset d = new Dataset("X", 25, "primary", 2_000_000, "individual");
        // (2×0.40)+(10×0.25)+(10×0.20)+(10×0.15) = 0.8+2.5+2.0+1.5 = 6.8
        assertEquals(6.8, d.calculateQualityScore());
    }

    // -------------------------------------------------------------------------
    // Origine
    // -------------------------------------------------------------------------

    @Test
    void origin_primary_returns10() {
        Dataset d = new Dataset("X", 1, "primary", 2_000_000, "individual");
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void origin_aggregated_returns6() {
        // (10×0.40)+(6×0.25)+(10×0.20)+(10×0.15) = 4.0+1.5+2.0+1.5 = 9.0
        Dataset d = new Dataset("X", 1, "aggregated", 2_000_000, "individual");
        assertEquals(9.0, d.calculateQualityScore());
    }

    @Test
    void origin_derived_returns3() {
        // (10×0.40)+(3×0.25)+(10×0.20)+(10×0.15) = 4.0+0.75+2.0+1.5 = 8.25 → 8.3
        Dataset d = new Dataset("X", 1, "derived", 2_000_000, "individual");
        assertEquals(8.3, d.calculateQualityScore());
    }

    @Test
    void origin_unknown_fallsBackToDerived() {
        Dataset d1 = new Dataset("X", 1, "derived", 2_000_000, "individual");
        Dataset d2 = new Dataset("X", 1, "unknown", 2_000_000, "individual");
        assertEquals(d1.calculateQualityScore(), d2.calculateQualityScore());
    }

    // -------------------------------------------------------------------------
    // Volume — valeurs limites
    // -------------------------------------------------------------------------

    @Test
    void volume_moreThan1M_returns10() {
        Dataset d = new Dataset("X", 1, "primary", 1_000_001, "individual");
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void volume_exactly1M_returns8() {
        // 1_000_000 n'est pas > 1_000_000, mais >= 100_000 → 8
        // (10×0.40)+(10×0.25)+(8×0.20)+(10×0.15) = 4.0+2.5+1.6+1.5 = 9.6
        Dataset d = new Dataset("X", 1, "primary", 1_000_000, "individual");
        assertEquals(9.6, d.calculateQualityScore());
    }

    @Test
    void volume_exactly100K_returns8() {
        Dataset d = new Dataset("X", 1, "primary", 100_000, "individual");
        assertEquals(9.6, d.calculateQualityScore());
    }

    @Test
    void volume_99999_returns6() {
        // (10×0.40)+(10×0.25)+(6×0.20)+(10×0.15) = 4.0+2.5+1.2+1.5 = 9.2
        Dataset d = new Dataset("X", 1, "primary", 99_999, "individual");
        assertEquals(9.2, d.calculateQualityScore());
    }

    @Test
    void volume_exactly10K_returns6() {
        Dataset d = new Dataset("X", 1, "primary", 10_000, "individual");
        assertEquals(9.2, d.calculateQualityScore());
    }

    @Test
    void volume_9999_returns4() {
        // (10×0.40)+(10×0.25)+(4×0.20)+(10×0.15) = 4.0+2.5+0.8+1.5 = 8.8
        Dataset d = new Dataset("X", 1, "primary", 9_999, "individual");
        assertEquals(8.8, d.calculateQualityScore());
    }

    @Test
    void volume_exactly1K_returns4() {
        Dataset d = new Dataset("X", 1, "primary", 1_000, "individual");
        assertEquals(8.8, d.calculateQualityScore());
    }

    @Test
    void volume_999_returns2() {
        // (10×0.40)+(10×0.25)+(2×0.20)+(10×0.15) = 4.0+2.5+0.4+1.5 = 8.4
        Dataset d = new Dataset("X", 1, "primary", 999, "individual");
        assertEquals(8.4, d.calculateQualityScore());
    }

    // -------------------------------------------------------------------------
    // Granularité
    // -------------------------------------------------------------------------

    @Test
    void granularity_individual_returns10() {
        Dataset d = new Dataset("X", 1, "primary", 2_000_000, "individual");
        assertEquals(10.0, d.calculateQualityScore());
    }

    @Test
    void granularity_segment_returns6() {
        // (10×0.40)+(10×0.25)+(10×0.20)+(6×0.15) = 4.0+2.5+2.0+0.9 = 9.4
        Dataset d = new Dataset("X", 1, "primary", 2_000_000, "segment");
        assertEquals(9.4, d.calculateQualityScore());
    }

    @Test
    void granularity_aggregate_returns3() {
        // (10×0.40)+(10×0.25)+(10×0.20)+(3×0.15) = 4.0+2.5+2.0+0.45 = 8.95 → 9.0 (arrondi)
        Dataset d = new Dataset("X", 1, "primary", 2_000_000, "aggregate");
        assertEquals(9.0, d.calculateQualityScore());
    }

    @Test
    void granularity_unknown_fallsBackToAggregate() {
        Dataset d1 = new Dataset("X", 1, "primary", 2_000_000, "aggregate");
        Dataset d2 = new Dataset("X", 1, "primary", 2_000_000, "unknown");
        assertEquals(d1.calculateQualityScore(), d2.calculateQualityScore());
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    @Test
    void getters_returnConstructorValues() {
        Dataset d = new Dataset("Test Dataset", 5, "primary", 200_000, "segment");
        assertEquals("Test Dataset", d.getName());
        assertEquals(5, d.getFreshnessMonths());
        assertEquals("primary", d.getOrigin());
        assertEquals(200_000, d.getVolume());
        assertEquals("segment", d.getGranularity());
    }
}
