package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.time.Instant;
import java.util.UUID;

/**
 * A shareholder was paid a dividend: their part of what a pool made in a period, by shares held.
 * Each holder is paid once per period; one whose currency pays only online players is paid when they
 * join, and this event comes then. Only told; it cannot be stopped.
 *
 * <p>Called on the server thread the payment settled on: the main thread, or on Folia the
 * player's region or the global region.</p>
 */
public final class DividendPaidEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double amount;
    private final double shares;
    private final double profit;
    private final Instant periodStart;
    private final Instant periodEnd;
    private final String paymentId;
    private final String companyId;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player      who was paid
     * @param kind        the policy kind of the pool
     * @param currency    the id of the pool's currency
     * @param amount      what they were paid
     * @param shares      the shares they held when the period ended
     * @param profit      what the whole pool made in the period
     * @param periodStart when the period began
     * @param periodEnd   when it ended
     * @param paymentId   the id of the payment in Bulwark's ledger
     */
    public DividendPaidEvent(UUID player, PolicyKind kind, String currency, double amount, double shares,
                             double profit, Instant periodStart, Instant periodEnd, String paymentId) {
        this(player, kind, currency, amount, shares, profit, periodStart, periodEnd, paymentId, null);
    }

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param player      who was paid
     * @param kind        the policy kind of the pool
     * @param currency    the id of the pool's currency
     * @param amount      what they were paid
     * @param shares      the shares they held when the period ended
     * @param profit      what the whole pool made in the period
     * @param periodStart when the period began
     * @param periodEnd   when it ended
     * @param paymentId   the id of the payment in Bulwark's ledger
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public DividendPaidEvent(UUID player, PolicyKind kind, String currency, double amount, double shares,
                             double profit, Instant periodStart, Instant periodEnd, String paymentId, String companyId) {
        this.player = player;
        this.kind = kind;
        this.currency = currency;
        this.amount = amount;
        this.shares = shares;
        this.profit = profit;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.paymentId = paymentId;
        this.companyId = companyId;
    }

    /** @return who was paid */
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

    /** @return what they were paid */
    public double getAmount() {
        return amount;
    }

    /** @return the shares they held when the period ended */
    public double getShares() {
        return shares;
    }

    /** @return what the whole pool made in the period: premiums less payouts and refunds */
    public double getProfit() {
        return profit;
    }

    /** @return when the period began; more than one {@code invest.period} when the server was off */
    public Instant getPeriodStart() {
        return periodStart;
    }

    /** @return when the period ended */
    public Instant getPeriodEnd() {
        return periodEnd;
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
