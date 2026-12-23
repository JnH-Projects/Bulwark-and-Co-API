package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player is about to buy a policy, from the shop menu or with {@code /bulwark buy}. Nothing is
 * charged yet. Cancel it to stop the purchase; Bulwark then tells the player nothing, so tell them
 * why yourself. If it goes ahead, {@link PolicyPurchasedEvent} follows once the first premium is
 * paid, or nothing does when the payment fails.
 *
 * <p>Called on the player's thread: the main thread, or on Folia the player's region.</p>
 */
public final class PolicyPurchaseEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String product;
    private final String tier;
    private final double premium;
    private final String currency;
    private final String companyId;
    private boolean cancelled;

    /**
     * Called by Bulwark; there is no need to make one. A purchase from the house.
     *
     * @param player   who is buying
     * @param product  the policy file, without .yml
     * @param tier     the tier in that file
     * @param premium  the first premium they will be charged, after their multipliers and rounding
     * @param currency the id of the currency it is charged in
     */
    public PolicyPurchaseEvent(UUID player, String product, String tier, double premium, String currency) {
        this(player, product, tier, premium, currency, null);
    }

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player    who is buying
     * @param product   the policy file, without .yml
     * @param tier      the tier in that file
     * @param premium   the first premium they will be charged, after their multipliers, the
     *                  company's price and rounding
     * @param currency  the id of the currency it is charged in
     * @param companyId the id of the player-run company selling it, or null for the house
     */
    public PolicyPurchaseEvent(UUID player, String product, String tier, double premium, String currency,
                               String companyId) {
        this.player = player;
        this.product = product;
        this.tier = tier;
        this.premium = premium;
        this.currency = currency;
        this.companyId = companyId;
    }

    /**
     * @return the id of the player-run company selling the policy, or null when the house sells
     * it. See {@link me.jaymar921.bulwark.api.BulwarkAPI#getCompany(String)}
     */
    public String getCompanyId() {
        return companyId;
    }

    /** @return who is buying */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy file, without .yml, such as {@code death} */
    public String getProduct() {
        return product;
    }

    /** @return the tier in that file, such as {@code basic} */
    public String getTier() {
        return tier;
    }

    /** @return the first premium they will be charged, 0 when the tier is free */
    public double getPremium() {
        return premium;
    }

    /** @return the id of the currency it is charged in */
    public String getCurrency() {
        return currency;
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

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /** @return the handlers of this event, as Bukkit requires */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
