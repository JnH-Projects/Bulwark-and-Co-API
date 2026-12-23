package me.jaymar921.bulwark.api;

/** Where a bank loan is. */
public enum LoanState {
    /** The money is on its way to the player. It goes away if that fails. */
    OPENING,
    /** The player has the money and pays it back in instalments. */
    ACTIVE,
    /** Paid back in full. */
    REPAID,
    /**
     * Too many instalments were missed: what was owed was taken from the player's deposits, then
     * their shares, and the rest written off against the fund. See
     * {@link me.jaymar921.bulwark.api.event.LoanDefaultedEvent}.
     */
    DEFAULTED
}
