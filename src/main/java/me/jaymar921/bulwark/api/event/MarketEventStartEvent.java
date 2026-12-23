package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.MarketEvent;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A server event is about to start, by chance or by {@code /bulwark event start}. Nothing has
 * changed yet: no announcement, no news, no effect on the numbers. Cancel it to stop it from
 * starting; Bulwark then says nothing to players (an admin who ran the command is told another
 * plugin stopped it). A chance start that is cancelled is not tried again until the next roll.
 *
 * <p>Called on the main thread, or on Folia the global region thread.</p>
 */
public final class MarketEventStartEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final MarketEvent event;
    private boolean cancelled;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param event the run about to start, with its end time and effects
     */
    public MarketEventStartEvent(MarketEvent event) {
        this.event = event;
    }

    /** @return the run about to start, with its end time and effects */
    public MarketEvent getEvent() {
        return event;
    }

    /** @return whether it was stopped */
    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    /** @param cancel true to stop it from starting */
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
