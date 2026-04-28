package com.brokenvsowner.database;

import com.brokenvsowner.model.DataOffer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DatasetDatabase : accès au catalogue et gestion des index invalides.
 */
class DatasetDatabaseTest {

    private static final int CATALOG_SIZE = 8;

    // -------------------------------------------------------------------------
    // getOffer(index)
    // -------------------------------------------------------------------------

    @Test
    void getOffer_allValidIndices_returnNonNull() {
        for (int i = 0; i < CATALOG_SIZE; i++) {
            assertNotNull(DatasetDatabase.getOffer(i), "Index " + i + " should not be null");
        }
    }

    @Test
    void getOffer_negativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> DatasetDatabase.getOffer(-1));
    }

    @Test
    void getOffer_indexEqualSize_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> DatasetDatabase.getOffer(CATALOG_SIZE));
    }

    @Test
    void getOffer_largeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> DatasetDatabase.getOffer(100));
    }

    // -------------------------------------------------------------------------
    // Vérification des datasets connus du catalogue
    // -------------------------------------------------------------------------

    @Test
    void getOffer_index0_isDirectAccept() {
        DataOffer offer = DatasetDatabase.getOffer(0);
        assertEquals("Web Analytics Aggregated", offer.getDataset().getName());
        assertEquals(1200.0, offer.getCurrentPrice());
        assertEquals(500.0, offer.getFloorPrice());
    }

    @Test
    void getOffer_index7_isNoDeal() {
        // Prix plancher 3000 > seuil d'acceptation 2000 → pas d'accord possible
        DataOffer offer = DatasetDatabase.getOffer(7);
        assertEquals("Healthcare Records Premium", offer.getDataset().getName());
        assertEquals(4000.0, offer.getCurrentPrice());
        assertEquals(3000.0, offer.getFloorPrice());
    }

    @Test
    void getOffer_qualityScoresMatchExpected() {
        // Vérifie les scores de qualité documentés dans le catalogue
        assertEquals(6.4, DatasetDatabase.getOffer(0).getQualityScore());  // Web Analytics
        assertEquals(9.6, DatasetDatabase.getOffer(1).getQualityScore());  // Customer Behavior
        assertEquals(10.0, DatasetDatabase.getOffer(2).getQualityScore()); // Financial Premium
        assertEquals(6.0, DatasetDatabase.getOffer(3).getQualityScore());  // Market Research
        assertEquals(8.8, DatasetDatabase.getOffer(4).getQualityScore());  // Healthcare Synthetic
        assertEquals(8.4, DatasetDatabase.getOffer(5).getQualityScore());  // Social Media
        assertEquals(6.8, DatasetDatabase.getOffer(6).getQualityScore());  // E-commerce
    }

    @Test
    void getOffer_index7_hasUnlimitedDuration() {
        DataOffer offer = DatasetDatabase.getOffer(7);
        assertEquals("unlimited", offer.getDurationForRaison());
        assertEquals("unlimited", offer.getMinDurationForRaison());
    }

    // -------------------------------------------------------------------------
    // getRandomOffer()
    // -------------------------------------------------------------------------

    @Test
    void getRandomOffer_returnsNonNull() {
        assertNotNull(DatasetDatabase.getRandomOffer());
    }

    @Test
    void getRandomOffer_returnsValidOffer() {
        DataOffer offer = DatasetDatabase.getRandomOffer();
        assertNotNull(offer.getDataset());
        assertTrue(offer.getCurrentPrice() > 0);
        assertTrue(offer.getFloorPrice() > 0);
        assertTrue(offer.getQualityScore() >= 0 && offer.getQualityScore() <= 10);
    }
}
