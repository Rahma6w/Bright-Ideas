package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (GiftType) (transactions et catalogue). */
/**
 * The seven gifts, from a free spark to a whole galaxy. Prices are in Sparks.
 * boostPoints is how much the gift counts in the feed ranking (and how much reputation the receiver gets).
 * Rule of thumb: boost = price / 50, and the free gift counts as 1 (the same as one Fire).
 */
public enum GiftType {
    FLICKER("Flicker", 0, 1),
    CAMPFIRE("Campfire", 200, 4),
    SUNRISE("Sunrise", 500, 10),
    AURORA("Aurora", 1_000, 20),
    STAR("Star", 2_500, 50),
    METEOR_SHOWER("Meteor shower", 5_000, 100),
    GALAXY("Galaxy", 10_000, 200);

    private final String label;
    private final int price;
    private final int boostPoints;

    GiftType(String label, int price, int boostPoints) {
        this.label = label; this.price = price; this.boostPoints = boostPoints;
    }

    public String label() { return label; }
    public int price() { return price; }
    public int boostPoints() { return boostPoints; }
    public boolean isFree() { return price == 0; }
}
