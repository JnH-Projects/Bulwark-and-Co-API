package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyHolder;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Objects;

/**
 * A premium was charged and went through: the first one of a policy just bought, or a renewal.
 * Called once per payment, on a server thread: the main thread, or on Folia the player's region or
 * the global region.
 *
 * @since API version 2
 */
public final class PremiumChargedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String policyId;
    private final PolicyHolder holder;
    private final double amount;
    private final String currency;
    private final String payment;
    private final boolean first;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param policyId the policy's id
     * @param holder   who holds it and paid
     * @param amount   what was charged
     * @param currency the currency's id
     * @param payment  the ledger entry of the charge
     * @param first    whether it was the first premium of a policy just bought
     */
    public PremiumChargedEvent(String policyId, PolicyHolder holder, double amount, String currency, String payment,
                               boolean first) {
        this.policyId = Objects.requireNonNull(policyId, "policyId");
        this.holder = Objects.requireNonNull(holder, "holder");
        this.amount = amount;
        this.currency = currency;
        this.payment = payment;
        this.first = first;
    }

    /** @return the policy's id, as commands show it */
    public String getPolicyId() {
        return policyId;
    }

    /** @return who holds the policy and paid: a player or an account */
    public PolicyHolder getHolder() {
        return holder;
    }

    /** @return what was charged */
    public double getAmount() {
        return amount;
    }

    /** @return the id of the currency it was charged in */
    public String getCurrency() {
        return currency;
    }

    /** @return the ledger entry of the charge, as {@code /bulwark ledger} shows it */
    public String getPayment() {
        return payment;
    }

    /** @return whether it was the first premium of a policy just bought, rather than a renewal */
    public boolean isFirst() {
        return first;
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
