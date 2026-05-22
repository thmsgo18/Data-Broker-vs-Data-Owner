package com.brokervsowner.model;

import com.brokervsowner.config.NegotiationConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DataOffer : réduction de prix, réduction de durée, mappings Raison.
 */
class DataOfferTest {

    private Dataset dataset;

    @BeforeEach
    void setUp() {
        // S'assure que le pas de réduction est bien 10% pour tous les tests
        NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT = 0.10;
        dataset = new Dataset("Test", 1, "primary", 2_000_000, "individual");
    }

    // -------------------------------------------------------------------------
    // Constructeur et état initial
    // -------------------------------------------------------------------------

    @Test
    void constructor_currentPriceEqualsInitialPrice() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        assertEquals(2000.0, offer.getCurrentPrice());
    }

    @Test
    void constructor_qualityScoreComputedFromDataset() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        assertEquals(dataset.calculateQualityScore(), offer.getQualityScore());
    }

    @Test
    void constructor_storesAllFields() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        assertEquals(dataset, offer.getDataset());
        assertEquals(12, offer.getDurationMonths());
    }

    // -------------------------------------------------------------------------
    // lowerPrice()
    // -------------------------------------------------------------------------

    @Test
    void lowerPrice_reducesBy10PercentOfInitialPrice() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        offer.lowerPrice();
        // step = 2000 * 0.10 = 200 → 2000 - 200 = 1800
        assertEquals(1800.0, offer.getCurrentPrice());
    }

    @Test
    void lowerPrice_secondReduction_stillBasedOnInitialPrice() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        offer.lowerPrice(); // 1800
        offer.lowerPrice(); // 1600
        assertEquals(1600.0, offer.getCurrentPrice());
    }

    // -------------------------------------------------------------------------
    // reduceDuration()
    // -------------------------------------------------------------------------

    @Test
    void reduceDuration_fromUnlimited_goesTo24() {
        DataOffer offer = new DataOffer(dataset, 2000, -1);
        offer.reduceDuration();
        assertEquals(24, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from36_goesTo24() {
        DataOffer offer = new DataOffer(dataset, 2000, 36);
        offer.reduceDuration();
        assertEquals(24, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from24_goesTo12() {
        DataOffer offer = new DataOffer(dataset, 2000, 24);
        offer.reduceDuration();
        assertEquals(12, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from13_goesTo12() {
        DataOffer offer = new DataOffer(dataset, 2000, 13);
        offer.reduceDuration();
        assertEquals(12, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from12_goesTo6() {
        DataOffer offer = new DataOffer(dataset, 2000, 12);
        offer.reduceDuration();
        assertEquals(6, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from7_goesTo6() {
        DataOffer offer = new DataOffer(dataset, 2000, 7);
        offer.reduceDuration();
        assertEquals(6, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from6_goesTo3() {
        DataOffer offer = new DataOffer(dataset, 2000, 6);
        offer.reduceDuration();
        assertEquals(3, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from4_goesTo3() {
        DataOffer offer = new DataOffer(dataset, 2000, 4);
        offer.reduceDuration();
        assertEquals(3, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from3_goesTo1() {
        DataOffer offer = new DataOffer(dataset, 2000, 3);
        offer.reduceDuration();
        assertEquals(1, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from1_staysAt1() {
        DataOffer offer = new DataOffer(dataset, 2000, 1);
        offer.reduceDuration();
        assertEquals(1, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_fullTierSequence() {
        // unlimited → 24 → 12 → 6 → 3 → 1 → 1
        DataOffer offer = new DataOffer(dataset, 2000, -1);
        offer.reduceDuration(); assertEquals(24, offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(12, offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(6,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(3,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(1,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(1,  offer.getDurationMonths()); // plancher absolu
    }

    // -------------------------------------------------------------------------
    // getDurationForRaison()
    // -------------------------------------------------------------------------

    @Test
    void getDurationForRaison_unlimited_returnsString() {
        DataOffer offer = new DataOffer(dataset, 2000, -1);
        assertEquals("unlimited", offer.getDurationForRaison());
    }

    @Test
    void getDurationForRaison_numeric_returnsInt() {
        DataOffer offer = new DataOffer(dataset, 2000, 6);
        assertEquals(6, offer.getDurationForRaison());
    }

    // -------------------------------------------------------------------------
    // Libellés (getDurationLabel)
    // -------------------------------------------------------------------------

    @Test
    void getDurationLabel_unlimited() {
        DataOffer offer = new DataOffer(dataset, 2000, -1);
        assertEquals("unlimited", offer.getDurationLabel());
    }

    @Test
    void getDurationLabel_numeric() {
        DataOffer offer = new DataOffer(dataset, 2000, 6);
        assertEquals("6 months", offer.getDurationLabel());
    }
}
