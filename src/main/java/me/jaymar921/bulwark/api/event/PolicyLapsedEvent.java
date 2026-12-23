package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A policy ended because a premium was not paid within the grace period. Called on a server thread: the main thread, or on Folia the player's region or the
 * global region.
 */
public final class PolicyLapsedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final String policyId;
    private final String product;
    private final String tier;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player   who holds the policy
     * @param policyId the policy's id
     * @param product  the policy file it comes from, without .yml
     * @param tier     the tier in that file
     */
    public PolicyLapsedEvent(UUID player, String policyId, String product, String tier) {
        this.player = player;
        this.policyId = policyId;
        this.product = product;
        this.tier = tier;
    }

    /** @return who holds the policy */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy's id, as commands show it */
    public String getPolicyId() {
        return policyId;
    }

    /** @return the policy file it comes from, without .yml, such as {@code death} */
    public String getProduct() {
        return product;
    }

    /** @return the tier in that file, such as {@code basic} */
    public String getTier() {
        return tier;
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
