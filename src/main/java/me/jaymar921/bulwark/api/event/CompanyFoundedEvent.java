package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player is about to found an insurance company with {@code /bulwark company create}. Every rule
 * has been checked (the name, how many companies the player is in, the capital and whether they
 * can pay), but nothing is charged yet. Cancel it to stop the founding; Bulwark then tells the
 * player nothing, so tell them why yourself.
 *
 * <p>If it goes ahead, the founding fee is charged and the company opens once it is paid; then the
 * capital goes into the company's pools, each part a {@link PoolChangedEvent} with cause
 * {@link PoolChangedEvent.Cause#TOP_UP}. Look the company up afterwards with
 * {@link me.jaymar921.bulwark.api.BulwarkAPI#getCompanyOf(UUID)}.</p>
 *
 * <p>Called on the player's thread: the main thread, or on Folia the player's region.</p>
 */
public final class CompanyFoundedEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID owner;
    private final String name;
    private final String currency;
    private final double capital;
    private boolean cancelled;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param owner    who is founding it
     * @param name     its name, as the player typed it, already checked
     * @param currency the id of the currency of its fee, capital and pools
     * @param capital  what the founder puts into its pools, on top of the fee
     */
    public CompanyFoundedEvent(UUID owner, String name, String currency, double capital) {
        this.owner = owner;
        this.name = name;
        this.currency = currency;
        this.capital = capital;
    }

    /** @return who is founding it */
    public UUID getOwner() {
        return owner;
    }

    /** @return its name, as the player typed it */
    public String getName() {
        return name;
    }

    /** @return the id of its currency */
    public String getCurrency() {
        return currency;
    }

    /** @return what the founder puts into its pools, on top of the fee */
    public double getCapital() {
        return capital;
    }

    /** @return whether the founding was stopped */
    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    /** @param cancel true to stop the founding */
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
