package com.brokenvsowner.model;

import com.brokenvsowner.config.NegotiationConfig;

/**
 * Représente une offre de vente d'un dataset.
 * Le prix et la durée peuvent évoluer pendant la négociation.
 * durationMonths = -1 signifie "unlimited" (permanent).
 */
public class DataOffer {

    private final Dataset dataset;
    private double currentPrice;
    private final double initialPrice;
    private int durationMonths;         // -1 = unlimited
    private final int initialDuration;
    private final double floorPrice;    // prix plancher du DataOwner
    private final int minDurationMonths; // durée minimale du DataOwner (-1 = unlimited)
    private final double qualityScore;

    public DataOffer(Dataset dataset, double initialPrice, int durationMonths,
                     double floorPrice, int minDurationMonths) {
        this.dataset          = dataset;
        this.initialPrice     = initialPrice;
        this.currentPrice     = initialPrice;
        this.durationMonths   = durationMonths;
        this.initialDuration  = durationMonths;
        this.floorPrice       = floorPrice;
        this.minDurationMonths = minDurationMonths;
        this.qualityScore     = dataset.calculateQualityScore();
    }

    // -----------------------------------------------------------------------
    // Valeurs pour l'API Raison (int ou "unlimited")
    // -----------------------------------------------------------------------

    public Object getDurationForRaison() {
        return durationMonths == -1 ? "unlimited" : durationMonths;
    }

    public Object getMinDurationForRaison() {
        return minDurationMonths == -1 ? "unlimited" : minDurationMonths;
    }

    // -----------------------------------------------------------------------
    // Actions de négociation
    // -----------------------------------------------------------------------

    /**
     * Réduit le prix d'un palier (% du prix initial, défini dans NegotiationConfig).
     */
    public void lowerPrice() {
        double step = initialPrice * NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT;
        currentPrice = Math.max(currentPrice - step, floorPrice);
    }

    /**
     * Réduit la durée d'un palier vers le tier inférieur.
     * Paliers : unlimited → 24 → 12 → 6 → 3 → 1 mois
     * Ne descend jamais en dessous de minDurationMonths.
     */
    public void reduceDuration() {
        int newDuration;
        if (durationMonths == -1) {
            newDuration = 24;
        } else if (durationMonths > 24) {
            newDuration = 24;
        } else if (durationMonths > 12) {
            newDuration = 12;
        } else if (durationMonths > 6) {
            newDuration = 6;
        } else if (durationMonths > 3) {
            newDuration = 3;
        } else {
            newDuration = 1;
        }

        // Ne pas descendre sous la durée minimale du DataOwner
        if (minDurationMonths != -1) {
            newDuration = Math.max(newDuration, minDurationMonths);
        }
        durationMonths = newDuration;
    }

    // -----------------------------------------------------------------------
    // Getters
    // -----------------------------------------------------------------------

    public Dataset getDataset()          { return dataset; }
    public double getCurrentPrice()      { return currentPrice; }
    public double getInitialPrice()      { return initialPrice; }
    public int getDurationMonths()       { return durationMonths; }
    public double getFloorPrice()        { return floorPrice; }
    public int getMinDurationMonths()    { return minDurationMonths; }
    public double getQualityScore()      { return qualityScore; }

    public String getDurationLabel() {
        return durationMonths == -1 ? "unlimited" : durationMonths + " mois";
    }

    public String getMinDurationLabel() {
        return minDurationMonths == -1 ? "unlimited" : minDurationMonths + " mois";
    }

    @Override
    public String toString() {
        return String.format("DataOffer{dataset='%s', prix=%.0f€ (floor=%.0f€), durée=%s (min=%s), qualité=%.1f}",
                dataset.getName(), currentPrice, floorPrice,
                getDurationLabel(), getMinDurationLabel(), qualityScore);
    }
}
