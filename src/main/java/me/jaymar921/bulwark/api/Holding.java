package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * What one player has in one insurance pool's shares, as it was when it was read. Players buy shares
 * with their own money, which goes into the pool; a share is worth the pool's money over the shares
 * out, so premiums lift it and payouts lower it. A plain value: it does not follow later changes.
 */
public final class Holding {

    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double shares;
    private final double sharePrice;
    private final double paid;
    private final double sold;
    private final double dividends;
    private final double owedDividends;
    private final Instant lastPurchase;
    private final String companyId;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param player        whose shares
     * @param kind          the policy kind of the pool
     * @param currency      the id of the pool's currency
     * @param shares        how many shares they hold now
     * @param sharePrice    what one share is worth now
     * @param paid          what they paid for shares, all purchases added up
     * @param sold          what they got for shares they sold, after the exit fee
     * @param dividends     the dividends they were paid from this pool
     * @param owedDividends dividends they are owed and not paid yet, such as while they are offline
     * @param lastPurchase  when they last bought, or null
     */
    public Holding(UUID player, PolicyKind kind, String currency, double shares, double sharePrice, double paid,
                   double sold, double dividends, double owedDividends, Instant lastPurchase) {
        this(player, kind, currency, shares, sharePrice, paid, sold, dividends, owedDividends, lastPurchase, null);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param player        whose shares
     * @param kind          the policy kind of the pool
     * @param currency      the id of the pool's currency
     * @param shares        how many shares they hold now
     * @param sharePrice    what one share is worth now
     * @param paid          what they paid for shares, all purchases added up
     * @param sold          what they got for shares they sold, after the exit fee
     * @param dividends     the dividends they were paid from this pool
     * @param owedDividends dividends they are owed and not paid yet, such as while they are offline
     * @param lastPurchase  when they last bought, or null
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public Holding(UUID player, PolicyKind kind, String currency, double shares, double sharePrice, double paid,
                   double sold, double dividends, double owedDividends, Instant lastPurchase, String companyId) {
        this.player = Objects.requireNonNull(player, "player");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.shares = shares;
        this.sharePrice = sharePrice;
        this.paid = paid;
        this.sold = sold;
        this.dividends = dividends;
        this.owedDividends = owedDividends;
        this.lastPurchase = lastPurchase;
        this.companyId = companyId;
    }

    /** @return whose shares */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy kind of the pool */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the pool's currency, such as {@code vault} */
    public String getCurrency() {
        return currency;
    }

    /** @return how many shares they hold now; 0 when they sold them all */
    public double getShares() {
        return shares;
    }

    /** @return what one share of the pool is worth now */
    public double getSharePrice() {
        return sharePrice;
    }

    /** @return what the shares are worth now, before the exit fee a sale would take */
    public double getValue() {
        return shares * sharePrice;
    }

    /** @return what they paid for shares, all purchases added up */
    public double getPaid() {
        return paid;
    }

    /** @return what they got for shares they sold, after the exit fee */
    public double getSold() {
        return sold;
    }

    /** @return the dividends they were paid from this pool, those being paid now included */
    public double getDividends() {
        return dividends;
    }

    /** @return dividends they are owed and not paid yet, such as while they are offline */
    public double getOwedDividends() {
        return owedDividends;
    }

    /** @return when they last bought; shares are locked for {@code invest.lock-up} after it. Null when never */
    public Instant getLastPurchase() {
        return lastPurchase;
    }

    /**
     * @return what they are up, or down when below 0: the value now, plus what sales and dividends
     * brought, less what they paid
     */
    public double getProfit() {
        return getValue() + sold + dividends + owedDividends - paid;
    }

    /**
     * @return the id of the player-run company whose pool it is, or null for the house's. See
     * {@link me.jaymar921.bulwark.api.BulwarkAPI#getCompany(String)}
     */
    public String getCompanyId() {
        return companyId;
    }

    @Override
    public String toString() {
        return "Holding{" + player + " " + kind + ":" + currency + " shares=" + shares + " price=" + sharePrice + "}";
    }
}
