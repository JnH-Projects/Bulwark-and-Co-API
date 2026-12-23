package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player sold shares in an insurance pool and was paid. The exit fee ({@code invest.exit-fee})
 * stayed in the pool. Only told; it cannot be stopped.
 *
 * <p>Called on the server thread the payment settled on: the main thread, or on Folia the
 * player's region or the global region.</p>
 */
public final class SharesSoldEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double shares;
    private final double value;
    private final double paid;
    private final String paymentId;
    private final String companyId;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player    who sold
     * @param kind      the policy kind of the pool
     * @param currency  the id of the pool's currency
     * @param shares    how many shares they sold
     * @param value     what those shares were worth, before the exit fee
     * @param paid      what they were paid, after the exit fee and rounding
     * @param paymentId the id of the payment in Bulwark's ledger
     */
    public SharesSoldEvent(UUID player, PolicyKind kind, String currency, double shares, double value, double paid,
                           String paymentId) {
        this(player, kind, currency, shares, value, paid, paymentId, null);
    }

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player    who sold
     * @param kind      the policy kind of the pool
     * @param currency  the id of the pool's currency
     * @param shares    how many shares they sold
     * @param value     what those shares were worth, before the exit fee
     * @param paid      what they were paid, after the exit fee and rounding
     * @param paymentId the id of the payment in Bulwark's ledger
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public SharesSoldEvent(UUID player, PolicyKind kind, String currency, double shares, double value, double paid,
                           String paymentId, String companyId) {
        this.player = player;
        this.kind = kind;
        this.currency = currency;
        this.shares = shares;
        this.value = value;
        this.paid = paid;
        this.paymentId = paymentId;
        this.companyId = companyId;
    }

    /** @return who sold */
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

    /** @return how many shares they sold */
    public double getShares() {
        return shares;
    }

    /** @return what those shares were worth, before the exit fee */
    public double getValue() {
        return value;
    }

    /** @return what they were paid, after the exit fee and rounding */
    public double getPaid() {
        return paid;
    }

    /** @return the id of the payment in Bulwark's ledger, as {@code /bulwark ledger} shows it */
    public String getPaymentId() {
        return paymentId;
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
