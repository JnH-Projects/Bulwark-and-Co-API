package me.jaymar921.bulwark.api;

/** Where a player-run company is in its life. */
public enum CompanyState {
    /** Its founding fee is being paid. It goes away if that fails. */
    FOUNDING,
    /** Open for business. */
    ACTIVE,
    /** Its owner dissolved it and what is left in its pools is being paid out. */
    DISSOLVING,
    /**
     * Bankrupt, or closed by an admin: its claims are paid what its pools can, its policies end or
     * move to the house, and its shareholders share what is left. See
     * {@link me.jaymar921.bulwark.api.event.CompanyBankruptEvent}.
     */
    WINDING_UP,
    /** Closed for good. */
    CLOSED
}
