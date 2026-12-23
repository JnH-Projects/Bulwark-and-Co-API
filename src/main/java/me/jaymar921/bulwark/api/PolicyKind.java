package me.jaymar921.bulwark.api;

/**
 * What a policy covers, as its policy file sets it. More may be added in later versions, so do not
 * assume this list is complete: treat a kind you do not know as one you do not handle.
 */
public enum PolicyKind {
    /** The player's death and what they drop. */
    DEATH,
    /** Areas the player insured, against explosions and fire. */
    PROPERTY,
    /** Tamed animals the player owns, mounts included, when they die. */
    PET,
    /** Containers the player insured as their shop, against theft and grief. */
    BUSINESS,
    /** What the player harvests in a season, against a bad season. */
    CROP,
    /** What the player catches in a season, against a bad season. */
    FISHING
}
