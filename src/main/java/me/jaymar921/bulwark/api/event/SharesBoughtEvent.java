package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player is about to buy shares in an insurance pool, from the fund menu or with
 * {@code /bulwark invest buy}. Every rule has been checked, but nothing is charged yet. Cancel it to
 * stop the purchase; Bulwark then tells the player nothing, so tell them why yourself.
 *
 * <p>If it goes ahead, the shares are credited once the money has moved, at the price then, which
 * may differ a little from {@link #getSharePrice()}. A {@link PoolChangedEvent} with cause
 * {@link PoolChangedEvent.Cause#SHARES_BOUGHT} follows; nothing does when the payment fails.</p>
 *
 * <p>Called on the player's thread: the main thread, or on Folia the player's region.</p>
 */
public final class SharesBoughtEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double amount;
    private final double sharePrice;
    private boolean cancelled;
    private final String companyId;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player     who is buying
     * @param kind       the policy kind of the pool
     * @param currency   the id of the pool's currency
     * @param amount     what they will be charged, rounded the way the currency charges it
     * @param sharePrice what one share is worth now
     */
    public SharesBoughtEvent(UUID player, PolicyKind kind, String currency, double amount, double sharePrice) {
        this(player, kind, currency, amount, sharePrice, null);
    }

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player     who is buying
     * @param kind       the policy kind of the pool
     * @param currency   the id of the pool's currency
     * @param amount     what they will be charged, rounded the way the currency charges it
     * @param sharePrice what one share is worth now
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public SharesBoughtEvent(UUID player, PolicyKind kind, String currency, double amount, double sharePrice, String companyId) {
        this.player = player;
        this.kind = kind;
        this.currency = currency;
        this.amount = amount;
        this.sharePrice = sharePrice;
        this.companyId = companyId;
    }

    /** @return who is buying */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy kind of the pool */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the pool's currency */
    public String getCurrency() {
        return currency;
    }

    /** @return what they will be charged */
    public double getAmount() {
        return amount;
    }

    /** @return what one share is worth now */
    public double getSharePrice() {
        return sharePrice;
    }

    /** @return whether the purchase was stopped */
    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    /** @param cancel true to stop the purchase */
    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    /**
     * @return the id of the player-run company whose pool it is, or null for the house's. See
     * {@link me.jaymar921.bulwark.api.BulwarkAPI#getCompany(String)}
     */
    public String getCompanyId() {
        return companyId;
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
