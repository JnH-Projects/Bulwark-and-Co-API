package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * An agent or admin decided a claim that waited for review. An approved claim is then paid, which
 * {@link ClaimPaidEvent} tells. Called on a server thread: the main thread, or on Folia the
 * reviewer's region or the global region.
 */
public final class ClaimDecidedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String claimId;
    private final String policyId;
    private final String reviewer;
    private final boolean approved;
    private final String reason;
    private final double amount;
    private final String currency;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player   who filed it
     * @param claimId  the claim's id
     * @param policyId the policy it is on
     * @param reviewer the name of who decided it, such as a player's name or {@code CONSOLE}
     * @param approved whether it was approved
     * @param reason   what the reviewer wrote: always there for a denial, or null
     * @param amount   what it pays, 0 when it was denied
     * @param currency the currency it pays in, or null when it was denied
     */
    public ClaimDecidedEvent(UUID player, String claimId, String policyId, String reviewer, boolean approved,
                              String reason, double amount, String currency) {
        this.player = player;
        this.claimId = claimId;
        this.policyId = policyId;
        this.reviewer = reviewer;
        this.approved = approved;
        this.reason = reason;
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

    /** @return the name of who decided it */
    public String getReviewer() {
        return reviewer;
    }

    /** @return whether it was approved */
    public boolean isApproved() {
        return approved;
    }

    /** @return what the reviewer wrote: always there for a denial, or null */
    public String getReason() {
        return reason;
    }

    /** @return what it pays, 0 when it was denied */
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
