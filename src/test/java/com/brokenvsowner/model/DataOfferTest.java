package com.brokenvsowner.model;

import com.brokenvsowner.config.NegotiationConfig;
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
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, 6);
        assertEquals(2000.0, offer.getCurrentPrice());
    }

    @Test
    void constructor_qualityScoreComputedFromDataset() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, 6);
        assertEquals(dataset.calculateQualityScore(), offer.getQualityScore());
    }

    @Test
    void constructor_storesAllFields() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, 6);
        assertEquals(dataset, offer.getDataset());
        assertEquals(12, offer.getDurationMonths());
        assertEquals(1000.0, offer.getFloorPrice());
        assertEquals(6, offer.getMinDurationMonths());
    }

    // -------------------------------------------------------------------------
    // lowerPrice()
    // -------------------------------------------------------------------------

    @Test
    void lowerPrice_reducesBy10PercentOfInitialPrice() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 500, 3);
        offer.lowerPrice();
        // step = 2000 * 0.10 = 200 → 2000 - 200 = 1800
        assertEquals(1800.0, offer.getCurrentPrice());
    }

    @Test
    void lowerPrice_secondReduction_stillBasedOnInitialPrice() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 500, 3);
        offer.lowerPrice(); // 1800
        offer.lowerPrice(); // 1600
        assertEquals(1600.0, offer.getCurrentPrice());
    }

    @Test
    void lowerPrice_clampsAtFloorPrice() {
        // initialPrice=1000, floor=900, step=100 → après 1 lowering = 900
        DataOffer offer = new DataOffer(dataset, 1000, 12, 900, 3);
        offer.lowerPrice();
        assertEquals(900.0, offer.getCurrentPrice());
    }

    @Test
    void lowerPrice_neverGoesBelowFloor() {
        DataOffer offer = new DataOffer(dataset, 2300, 9, 1100, 6);
        // step=230 : 2300→2070→1840→1610→1380→1150→1100 (plancher)
        for (int i = 0; i < 10; i++) offer.lowerPrice();
        assertEquals(1100.0, offer.getCurrentPrice());
    }

    @Test
    void lowerPrice_alreadyAtFloor_staysAtFloor() {
        DataOffer offer = new DataOffer(dataset, 1000, 12, 1000, 3);
        offer.lowerPrice();
        assertEquals(1000.0, offer.getCurrentPrice());
    }

    // -------------------------------------------------------------------------
    // reduceDuration()
    // -------------------------------------------------------------------------

    @Test
    void reduceDuration_fromUnlimited_goesTo24() {
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        offer.reduceDuration();
        assertEquals(24, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from36_goesTo24() {
        DataOffer offer = new DataOffer(dataset, 2000, 36, 1000, -1);
        offer.reduceDuration();
        assertEquals(24, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from24_goesTo12() {
        DataOffer offer = new DataOffer(dataset, 2000, 24, 1000, -1);
        offer.reduceDuration();
        assertEquals(12, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from13_goesTo12() {
        DataOffer offer = new DataOffer(dataset, 2000, 13, 1000, -1);
        offer.reduceDuration();
        assertEquals(12, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from12_goesTo6() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, -1);
        offer.reduceDuration();
        assertEquals(6, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from7_goesTo6() {
        DataOffer offer = new DataOffer(dataset, 2000, 7, 1000, -1);
        offer.reduceDuration();
        assertEquals(6, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from6_goesTo3() {
        DataOffer offer = new DataOffer(dataset, 2000, 6, 1000, -1);
        offer.reduceDuration();
        assertEquals(3, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from4_goesTo3() {
        DataOffer offer = new DataOffer(dataset, 2000, 4, 1000, -1);
        offer.reduceDuration();
        assertEquals(3, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from3_goesTo1() {
        DataOffer offer = new DataOffer(dataset, 2000, 3, 1000, -1);
        offer.reduceDuration();
        assertEquals(1, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_from1_staysAt1() {
        DataOffer offer = new DataOffer(dataset, 2000, 1, 1000, -1);
        offer.reduceDuration();
        assertEquals(1, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_clampedByMinDuration() {
        // minDuration=6 : réduire depuis 6 voudrait aller à 3, mais 3 < 6 → reste à 6
        DataOffer offer = new DataOffer(dataset, 2000, 6, 1000, 6);
        offer.reduceDuration();
        assertEquals(6, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_minDurationUnlimitedNeverClamps() {
        // minDurationMonths=-1 → pas de clamping
        DataOffer offer = new DataOffer(dataset, 2000, 3, 1000, -1);
        offer.reduceDuration();
        assertEquals(1, offer.getDurationMonths());
    }

    @Test
    void reduceDuration_fullTierSequence_withoutConstraint() {
        // unlimited → 24 → 12 → 6 → 3 → 1 → 1
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        offer.reduceDuration(); assertEquals(24, offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(12, offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(6,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(3,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(1,  offer.getDurationMonths());
        offer.reduceDuration(); assertEquals(1,  offer.getDurationMonths()); // plancher absolu
    }

    // -------------------------------------------------------------------------
    // getDurationForRaison() / getMinDurationForRaison()
    // -------------------------------------------------------------------------

    @Test
    void getDurationForRaison_unlimited_returnsString() {
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        assertEquals("unlimited", offer.getDurationForRaison());
    }

    @Test
    void getDurationForRaison_numeric_returnsInt() {
        DataOffer offer = new DataOffer(dataset, 2000, 6, 1000, 3);
        assertEquals(6, offer.getDurationForRaison());
    }

    @Test
    void getMinDurationForRaison_unlimited_returnsString() {
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        assertEquals("unlimited", offer.getMinDurationForRaison());
    }

    @Test
    void getMinDurationForRaison_numeric_returnsInt() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, 3);
        assertEquals(3, offer.getMinDurationForRaison());
    }

    // -------------------------------------------------------------------------
    // Libellés (getDurationLabel / getMinDurationLabel)
    // -------------------------------------------------------------------------

    @Test
    void getDurationLabel_unlimited() {
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        assertEquals("unlimited", offer.getDurationLabel());
    }

    @Test
    void getDurationLabel_numeric() {
        DataOffer offer = new DataOffer(dataset, 2000, 6, 1000, 3);
        assertEquals("6 months", offer.getDurationLabel());
    }

    @Test
    void getMinDurationLabel_unlimited() {
        DataOffer offer = new DataOffer(dataset, 2000, -1, 1000, -1);
        assertEquals("unlimited", offer.getMinDurationLabel());
    }

    @Test
    void getMinDurationLabel_numeric() {
        DataOffer offer = new DataOffer(dataset, 2000, 12, 1000, 3);
        assertEquals("3 months", offer.getMinDurationLabel());
    }
}
