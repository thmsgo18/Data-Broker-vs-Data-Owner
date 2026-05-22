package com.brokervsowner.model;

import com.brokervsowner.config.NegotiationConfig;

/**
 * Represents a dataset sale offer.
 * Price and duration may change during negotiation.
 * durationMonths = -1 means "unlimited" (permanent).
 */
public class DataOffer {

    private final Dataset dataset;
    private double currentPrice;
    private final double initialPrice;
    private int durationMonths; // -1 = unlimited
    private final double qualityScore;

    /**
     * @param dataset        the dataset being offered
     * @param initialPrice   starting price in EUR
     * @param durationMonths access duration in months ({@code -1} for unlimited)
     */
    public DataOffer(Dataset dataset, double initialPrice, int durationMonths) {
        this.dataset        = dataset;
        this.initialPrice   = initialPrice;
        this.currentPrice   = initialPrice;
        this.durationMonths = durationMonths;
        this.qualityScore   = dataset.calculateQualityScore();
    }

    /** Returns the duration as an integer (months) or the string {@code "unlimited"} for the Raison API. */
    public Object getDurationForRaison() {
        return durationMonths == -1 ? "unlimited" : durationMonths;
    }

    /**
     * Lowers the price by one step (% of the initial price, defined in NegotiationConfig).
     */
    public void lowerPrice() {
        double step = initialPrice * NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT;
        currentPrice = currentPrice - step;
    }

    /**
     * Reduces the duration by one tier.
     * Tiers: unlimited → 24 → 12 → 6 → 3 → 1 month
     */
    public void reduceDuration() {
        if (durationMonths == -1) {
            durationMonths = 24;
        } else if (durationMonths > 24) {
            durationMonths = 24;
        } else if (durationMonths > 12) {
            durationMonths = 12;
        } else if (durationMonths > 6) {
            durationMonths = 6;
        } else if (durationMonths > 3) {
            durationMonths = 3;
        } else {
            durationMonths = 1;
        }
    }

    public Dataset getDataset()     { return dataset; }
    public double getCurrentPrice() { return currentPrice; }
    public int getDurationMonths()  { return durationMonths; }
    public double getQualityScore() { return qualityScore; }

    public String getDurationLabel() {
        return durationMonths == -1 ? "unlimited" : durationMonths + " months";
    }

    @Override
    public String toString() {
        return String.format("DataOffer{dataset='%s', price=%.0f EUR, duration=%s, quality=%.1f}",
                dataset.getName(), currentPrice, getDurationLabel(), qualityScore);
    }
}
