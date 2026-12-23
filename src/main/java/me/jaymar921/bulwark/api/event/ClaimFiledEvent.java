package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A claim was filed, and decided or put in the review queue ({@link #isPending}). A queued claim
 * is decided later, which {@link ClaimDecidedEvent} tells. Called on a server thread: the main thread, or on Folia the
 * player's region or the global region.
 */
public final class ClaimFiledEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String claimId;
    private final String policyId;
    private final String product;
    private final String cause;
    private final double loss;
    private final String denial;
    private final boolean restore;
    private final double amount;
    private final String currency;
    private final boolean pending;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player   who filed it
     * @param claimId  the claim's id
     * @param policyId the policy it is on
     * @param product  the policy file that policy comes from, without .yml
     * @param cause    what happened, such as {@code lava}
     * @param loss     what was lost, valued from the value table
     * @param denial   why it was denied, or null when it was approved or waits for review
     * @param restore  whether the items are given back rather than paid for
     * @param amount   what it pays, or would pay once approved; 0 when it was denied or the items are
     *                 given back
     * @param currency the currency it pays in, or null
     * @param pending  whether it waits for an agent or admin to decide it
     */
    public ClaimFiledEvent(UUID player, String claimId, String policyId, String product, String cause, double loss,
                           String denial, boolean restore, double amount, String currency, boolean pending) {
        this.pending = pending;
        this.player = player;
        this.claimId = claimId;
        this.policyId = policyId;
        this.product = product;
        this.cause = cause;
        this.loss = loss;
        this.denial = denial;
        this.restore = restore;
        this.amount = amount;
        this.currency = currency;
    }

    /** @return who filed it */
    public UUID getPlayer() {
        return player;
    }

    /** @return the claim's id, as commands show it */
    public String getClaimId() {
        return claimId;
    }

    /** @return the policy it is on */
    public String getPolicyId() {
        return policyId;
    }

    /** @return the policy file that policy comes from, without .yml, such as {@code death} */
    public String getProduct() {
        return product;
    }

    /** @return what happened, such as {@code lava} or {@code entity-attack} */
    public String getCause() {
        return cause;
    }

    /** @return what was lost, valued from the value table */
    public double getLoss() {
        return loss;
    }

    /** @return whether it was approved; false while it waits for review */
    public boolean isApproved() {
        return denial == null && !pending;
    }

    /** @return whether it waits for an agent or admin to decide it */
    public boolean isPending() {
        return pending;
    }

    /**
     * @return why it was denied, or null when it was approved: {@code NOT_ACTIVE},
     * {@code WAITING_PERIOD}, {@code COOLDOWN}, {@code EXCLUDED_CAUSE}, {@code NOTHING_TO_PAY},
     * {@code NO_TERMS} or {@code CLAIM_LIMIT}
     */
    public String getDenial() {
        return denial;
    }

    /** @return whether the lost items are given back rather than paid for */
    public boolean isRestore() {
        return restore;
    }

    /** @return what it pays, or would pay once approved; 0 when it was denied or the items are given back */
    public double getAmount() {
        return amount;
    }

    /** @return the id of the currency it pays in, or null */
    public String getCurrency() {
        return currency;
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
