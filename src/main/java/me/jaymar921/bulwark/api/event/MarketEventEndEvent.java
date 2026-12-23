package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.MarketEvent;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A server event ended: its time ran out, an admin stopped it with {@code /bulwark event stop},
 * or its file was turned off or taken away. Its effects are gone already. Not cancellable.
 *
 * <p>An event whose time ran out while the server was off ends at its end time, soon after the
 * server starts. Called on the main thread, or on Folia the global region thread.</p>
 */
public final class MarketEventEndEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final MarketEvent event;
    private final boolean early;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param event the run that ended, with when and who stopped it
     * @param early whether it ended before its time
     */
    public MarketEventEndEvent(MarketEvent event, boolean early) {
        this.event = event;
        this.early = early;
    }

    /** @return the run that ended; {@link MarketEvent#getStoppedBy()} says who stopped it early */
    public MarketEvent getEvent() {
        return event;
    }

    /** @return whether it ended before its time: stopped by command, or its file turned off or gone */
    public boolean isEarly() {
        return early;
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
