package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * An insurance pool did not have the money for a claim's payout. What happened then depends on
 * {@code pool.when-short} in config.yml, given by {@link #getMode()}. Called on a server thread
 * (the main thread, or on Folia the global region), after the decision is made: it cannot be
 * changed from here. Under {@link Mode#PARTIAL} and {@link Mode#QUEUE} it is called once per
 * claim, when the claim starts to wait; under {@link Mode#PAY_ANYWAY} once per payout.
 */
public final class PoolShortEvent extends Event {

    /** What Bulwark does with a payout bigger than its pool's balance. */
    public enum Mode {
        /** The house covers it: paid in full, the pool's balance goes below zero. */
        PAY_ANYWAY,
        /** What the pool has is paid now, and the rest waits for money to come in. */
        PARTIAL,
        /** The whole payout waits for money to come in. */
        QUEUE
    }

    private static final HandlerList HANDLERS = new HandlerList();

    private final PolicyKind kind;
    private final String currency;
    private final Mode mode;
    private final UUID player;
    private final String claimId;
    private final double owed;
    private final double paying;
    private final double available;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param kind      the pool's policy kind
     * @param currency  the id of the pool's currency
     * @param mode      what is done about it
     * @param player    who filed the claim
     * @param claimId   the claim's id
     * @param owed      what the claim is owed
     * @param paying    what is paid now: all of it under pay-anyway, maybe nothing otherwise
     * @param available what the pool could pay when it was asked: its balance less payouts on their way out
     */
    public PoolShortEvent(PolicyKind kind, String currency, Mode mode, UUID player, String claimId, double owed,
                          double paying, double available) {
        this.kind = kind;
        this.currency = currency;
        this.mode = mode;
        this.player = player;
        this.claimId = claimId;
        this.owed = owed;
        this.paying = paying;
        this.available = available;
    }

    /** @return the pool's policy kind */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the pool's currency */
    public String getCurrency() {
        return currency;
    }

    /** @return what is done about it, as {@code pool.when-short} says */
    public Mode getMode() {
        return mode;
    }

    /** @return who filed the claim */
    public UUID getPlayer() {
        return player;
    }

    /** @return the claim's id, as commands show it */
    public String getClaimId() {
        return claimId;
    }

    /** @return what the claim is owed, of what it was approved for */
    public double getOwed() {
        return owed;
    }

    /** @return what is paid now: all of it under pay-anyway, maybe nothing otherwise */
    public double getPaying() {
        return paying;
    }

    /** @return what the pool could pay when it was asked: its balance less payouts on their way out */
    public double getAvailable() {
        return available;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /** @return the handlers of this event, as Bukkit requires */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
