package me.jaymar921.bulwark.api;

/** Where a fixed-term bank deposit is. */
public enum DepositState {
    /** The player's money is on its way into the bank fund. It goes away if that fails. */
    OPENING,
    /** The money is in the fund and earns interest until maturity. */
    ACTIVE,
    /** Matured or taken out early: what it pays back is fixed and on its way to the player. */
    CLOSING,
    /** Paid back. */
    CLOSED
}
