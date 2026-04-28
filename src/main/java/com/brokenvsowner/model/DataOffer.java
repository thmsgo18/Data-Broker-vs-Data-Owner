package com.brokenvsowner.model;

import com.brokenvsowner.config.NegotiationConfig;

/**
 * Represents a dataset sale offer.
 * Price and duration may change during negotiation.
 * durationMonths = -1 means "unlimited" (permanent).
 */
public class DataOffer {

    private final Dataset dataset;
    private double currentPrice;
    private final double initialPrice;
    private int durationMonths;         // -1 = unlimited
    private final double floorPrice;    // DataOwner's floor price
    private final int minDurationMonths; // DataOwner's minimum duration (-1 = unlimited)
    private final double qualityScore;

    /**
     * @param dataset           the dataset being offered
     * @param initialPrice      starting price in EUR
     * @param durationMonths    access duration in months ({@code -1} for unlimited)
     * @param floorPrice        minimum price the owner will accept
     * @param minDurationMonths minimum duration the owner will accept ({@code -1} for unlimited)
     */
    public DataOffer(Dataset dataset, double initialPrice, int durationMonths,
                     double floorPrice, int minDurationMonths) {
        this.dataset          = dataset;
        this.initialPrice     = initialPrice;
        this.currentPrice     = initialPrice;
        this.durationMonths   = durationMonths;
        this.floorPrice       = floorPrice;
        this.minDurationMonths = minDurationMonths;
        this.qualityScore     = dataset.calculateQualityScore();
    }


    /** Returns the duration as an integer (months) or the string {@code "unlimited"} for the Raison API. */
    public Object getDurationForRaison() {
        return durationMonths == -1 ? "unlimited" : durationMonths;
    }

    /** Returns the minimum duration as an integer (months) or the string {@code "unlimited"} for the Raison API. */
    public Object getMinDurationForRaison() {
        return minDurationMonths == -1 ? "unlimited" : minDurationMonths;
    }


    /**
     * Lowers the price by one step (% of the initial price, defined in NegotiationConfig).
     */
    public void lowerPrice() {
        double step = initialPrice * NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT;
        currentPrice = Math.max(currentPrice - step, floorPrice);
    }

    /**
     * Reduces the duration by one tier.
     * Tiers: unlimited → 24 → 12 → 6 → 3 → 1 month
     * Never goes below minDurationMonths.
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

        // Do not go below the DataOwner's minimum duration
        if (minDurationMonths != -1) {
            newDuration = Math.max(newDuration, minDurationMonths);
        }
        durationMonths = newDuration;
    }


    public Dataset getDataset()          { return dataset; }
    public double getCurrentPrice()      { return currentPrice; }
    public int getDurationMonths()       { return durationMonths; }
    public double getFloorPrice()        { return floorPrice; }
    public int getMinDurationMonths()    { return minDurationMonths; }
    public double getQualityScore()      { return qualityScore; }

    public String getDurationLabel() {
        return durationMonths == -1 ? "unlimited" : durationMonths + " months";
    }

    public String getMinDurationLabel() {
        return minDurationMonths == -1 ? "unlimited" : minDurationMonths + " months";
    }

    @Override
    public String toString() {
        return String.format("DataOffer{dataset='%s', price=%.0f EUR (floor=%.0f EUR), duration=%s (min=%s), quality=%.1f}",
                dataset.getName(), currentPrice, floorPrice,
                getDurationLabel(), getMinDurationLabel(), qualityScore);
    }
}
