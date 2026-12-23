package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player is about to borrow from the bank, from the bank menu or with
 * {@code /bulwark bank borrow}. Every rule has been checked (limit, ban, what the fund can spare,
 * its reserve ratio), but nothing is paid out yet. Cancel it to stop the loan; Bulwark then tells
 * the player nothing, so tell them why yourself.
 *
 * <p>If it goes ahead, the money is paid out of the fund and a {@link PoolChangedEvent} with cause
 * {@link PoolChangedEvent.Cause#LOAN} follows; nothing does when the payment fails.</p>
 *
 * <p>Called on the player's thread: the main thread, or on Folia the player's region.</p>
 */
public final class LoanTakenEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double amount;
    private final double total;
    private boolean cancelled;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player   who is borrowing
     * @param kind     the policy kind of the house pool the money comes from
     * @param currency the id of that pool's currency
     * @param amount   what they will be paid, rounded the way the currency pays it
     * @param total    what they will owe: the amount and the interest for the whole term
     */
    public LoanTakenEvent(UUID player, PolicyKind kind, String currency, double amount, double total) {
        this.player = player;
        this.kind = kind;
        this.currency = currency;
        this.amount = amount;
        this.total = total;
    }

    /** @return who is borrowing */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy kind of the house pool the money comes from */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of that pool's currency */
    public String getCurrency() {
        return currency;
    }

    /** @return what they will be paid */
    public double getAmount() {
        return amount;
    }

    /** @return what they will owe without late fees: the amount and the interest for the whole term */
    public double getTotal() {
        return total;
    }

    /** @return whether the loan was stopped */
    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    /** @param cancel true to stop the loan */
    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
