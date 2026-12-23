package me.jaymar921.bulwark.api;

/** What a member of a player-run company may do. */
public enum CompanyRole {
    /** Owns it: everything, dissolving it included. One per company. */
    OWNER,
    /** Moves the company's money and invites and removes agents. */
    MANAGER,
    /** Reviews the company's claims. */
    AGENT
}
