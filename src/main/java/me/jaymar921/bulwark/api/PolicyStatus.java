package me.jaymar921.bulwark.api;

/** Where a policy is in its life. */
public enum PolicyStatus {
    /** Bought, while the first premium is being paid. It is removed if that payment fails. */
    PENDING,
    /** Paid for, and covering. */
    ACTIVE,
    /** A premium is late. The policy still runs; whether it covers depends on the server's settings. */
    GRACE,
    /** Ended because a premium was not paid in time. */
    LAPSED,
    /** Ended by the player or an admin. */
    CANCELLED;

    /**
     * Whether the policy still runs and is billed.
     *
     * @return true for {@link #ACTIVE} and {@link #GRACE}
     */
    public boolean isLive() {
        return this == ACTIVE || this == GRACE;
    }
}
