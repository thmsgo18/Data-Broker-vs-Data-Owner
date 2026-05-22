package com.brokervsowner.model;

/**
 * Represents a dataset with its quality characteristics.
 * Quality score formula:
 *   score = (freshness × 0.40) + (origin × 0.25) + (volume × 0.20) + (granularity × 0.15)
 */
public class Dataset {

    private final String name;
    private final int freshnessMonths;   // dataset age in months
    private final String origin;         // "primary", "aggregated", "derived"
    private final int volume;            // number of records
    private final String granularity;    // "individual", "segment", "aggregate"

    /**
     * @param name            dataset name
     * @param freshnessMonths age of the dataset in months
     * @param origin          data origin: {@code "primary"}, {@code "aggregated"}, or {@code "derived"}
     * @param volume          number of records
     * @param granularity     data granularity: {@code "individual"}, {@code "segment"}, or {@code "aggregate"}
     */
    public Dataset(String name, int freshnessMonths, String origin, int volume, String granularity) {
        this.name = name;
        this.freshnessMonths = freshnessMonths;
        this.origin = origin;
        this.volume = volume;
        this.granularity = granularity;
    }

    /**
     * Computes the weighted quality score on a 0–10 scale.
     *
     * @return rounded quality score
     */
    public double calculateQualityScore() {
        double score = (freshnessScore() * 0.40)
                     + (originScore()    * 0.25)
                     + (volumeScore()    * 0.20)
                     + (granularityScore() * 0.15);
        return Math.round(score * 10.0) / 10.0;
    }

    private double freshnessScore() {
        if (freshnessMonths < 3)  return 10;
        if (freshnessMonths <= 6)  return 8;
        if (freshnessMonths <= 12) return 6;
        if (freshnessMonths <= 24) return 4;
        return 2;
    }

    private double originScore() {
        switch (origin) {
            case "primary":    return 10;
            case "aggregated": return 6;
            default:           return 3; // derived
        }
    }

    private double volumeScore() {
        if (volume > 1_000_000)  return 10;
        if (volume >= 100_000)   return 8;
        if (volume >= 10_000)    return 6;
        if (volume >= 1_000)     return 4;
        return 2;
    }

    private double granularityScore() {
        switch (granularity) {
            case "individual": return 10;
            case "segment":    return 6;
            default:           return 3; // aggregate
        }
    }

    public String getName()            { return name; }
    public int getFreshnessMonths()    { return freshnessMonths; }
    public String getOrigin()          { return origin; }
    public int getVolume()             { return volume; }
    public String getGranularity()     { return granularity; }

    @Override
    public String toString() {
        return String.format("Dataset{name='%s', freshness=%dmonths, origin=%s, volume=%d, granularity=%s, quality=%.1f}",
                name, freshnessMonths, origin, volume, granularity, calculateQualityScore());
    }
}
