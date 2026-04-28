package com.brokenvsowner.config;

public class NegotiationConfig {

    /** Maximum number of negotiation rounds before giving up */
    public static int MAX_ROUNDS = 5;

    /** Price reduction percentage per round (0.10 = 10% of the initial price) */
    public static double PRICE_REDUCTION_STEP_PERCENT = 0.10;

/** Delay before negotiation starts in milliseconds (to allow activating the Sniffer) */
    public static long STARTUP_DELAY_MS = 10_000; // 10 seconds by default
}
