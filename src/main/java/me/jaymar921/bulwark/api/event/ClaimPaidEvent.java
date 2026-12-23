package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A claim was settled: its payout went through, or its items were given back. Called once per
 * claim, on a server thread: the main thread, or on Folia the player's region or the global
 * region.
 */
public final class ClaimPaidEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String claimId;
    private final String policyId;
    private final double amount;
    private final String currency;
    private final String payment;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player   who is paid
     * @param claimId  the claim's id
     * @param policyId the policy it is on
     * @param amount   what was paid, 0 when the items were given back
     * @param currency the currency it was paid in, or null when the items were given back
     * @param payment  the ledger entry of the payout, or null when the items were given back
     */
    public ClaimPaidEvent(UUID player, String claimId, String policyId, double amount, String currency,
                          String payment) {
        this.player = player;
        this.claimId = claimId;
        this.policyId = policyId;
        this.amount = amount;
        this.currency = currency;
        this.payment = payment;
    }

    /** @return who is paid */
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

    /** @return whether the items were given back rather than paid for */
    public boolean isRestore() {
        return payment == null;
    }

    /** @return what was paid, 0 when the items were given back */
    public double getAmount() {
        return amount;
    }

    /** @return the id of the currency it was paid in, or null when the items were given back */
    public String getCurrency() {
        return currency;
    }

    /** @return the ledger entry of the payout, as {@code /bulwark ledger} shows it, or null */
    public String getPayment() {
        return payment;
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
