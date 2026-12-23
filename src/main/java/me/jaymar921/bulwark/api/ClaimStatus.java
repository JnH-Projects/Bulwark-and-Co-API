package me.jaymar921.bulwark.api;

/** Where a claim is. */
public enum ClaimStatus {
    /** Filed and not decided yet: it waits for an agent or admin. */
    FILED,
    /** Accepted, and waiting for its payout, or for the player to get the items back. */
    APPROVED,
    /** Refused, by the rules or by a reviewer. Final. */
    DENIED,
    /** Paid, or the items were given back. Final. */
    PAID
}
