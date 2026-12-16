package se.yrgo.orderservice.domain.purchases;

/**
 * Condition grading for records and sleeves, from best to worst.
 * <p>
 * Based on the Goldmine grading scale used for second-hand records.
 */
public enum Condition {
    /** Brand new, never opened. */
    NEW,
    /** Perfect, as if never played. */
    MINT,
    /** Almost perfect, at most a few tiny marks. */
    NEAR_MINT,
    /** Light signs of use that do not affect playback. */
    VERY_GOOD_PLUS,
    /** Clear signs of use, some noise when played. */
    VERY_GOOD,
    /** Heavy signs of use, but plays through. */
    GOOD_PLUS,
    /** Worn, noticeable noise and wear. */
    GOOD,
    /** Badly worn, may skip. */
    FAIR,
    /** Barely playable, mostly for collectors. */
    POOR
}
