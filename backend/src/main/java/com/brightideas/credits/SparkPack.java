package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (SparkPack) (transactions et catalogue). */
import java.util.List;
import java.util.Optional;

/**
 * A pack of Sparks that can be (pretend) bought. 1 Spark is about 1 millime, so 5,000 Sparks cost 4.990 DT.
 * priceMillimes is an int to avoid decimals: 4990 means 4.990 DT.
 */
public record SparkPack(String id, int sparks, int priceMillimes, String tagline) {
    public static final List<SparkPack> ALL = List.of(
        new SparkPack("small", 5_000, 4_990, "A small spark"),
        new SparkPack("medium", 10_000, 9_990, "Keep it glowing"),
        new SparkPack("large", 20_000, 19_990, "Spread the warmth"),
        new SparkPack("huge", 50_000, 49_990, "Light up the sky"));

    /** Méthode find : exécute cette opération métier. */
    public static Optional<SparkPack> find(String id) {
        return ALL.stream().filter(pack -> pack.id().equals(id)).findFirst();
    }
}
