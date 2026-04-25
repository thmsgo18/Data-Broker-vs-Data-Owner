package com.brokenvsowner.config;

public class NegotiationConfig {

    /** Nombre maximum de rounds de négociation avant abandon */
    public static int MAX_ROUNDS = 5;

    /** Pourcentage de réduction du prix par round (0.10 = 10% du prix initial) */
    public static double PRICE_REDUCTION_STEP_PERCENT = 0.10;

    /** Prix maximum de négociation par défaut du DataBroker */
    public static double DEFAULT_MAX_NEGOTIATION_PRICE = 1500.0;

    /** Délai avant le début de la négociation en millisecondes (pour avoir le temps d'activer le Sniffer) */
    public static long STARTUP_DELAY_MS = 10_000; // 10 secondes par défaut
}
