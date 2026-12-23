package me.jaymar921.bulwark.api;

import java.util.Objects;

/**
 * One insurance pool's figures, as they were when it was read. There is one pool per policy kind
 * and currency: premiums and admin top-ups fill it, claim payouts, refunds and admin withdrawals
 * empty it. A pool is a figure Bulwark keeps from its ledger, not an economy account. A plain
 * value: it does not follow later changes.
 */
public final class InsurancePool {

    private final PolicyKind kind;
    private final String currency;
    private final double balance;
    private final double exposure;
    private final double outgoing;
    private final int waitingPayouts;
    private final double waitingOwed;
    private final String companyId;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param kind           the policy kind whose premiums and claims it holds
     * @param currency       the id of its currency
     * @param balance        what it holds; below zero when the house covered payouts it could not
     * @param exposure       the coverage caps of its active and grace policies, added up
     * @param outgoing       payouts started whose outcome is not known yet
     * @param waitingPayouts how many approved claims wait for it to have the money
     * @param waitingOwed    what those claims are still owed together
     */
    public InsurancePool(PolicyKind kind, String currency, double balance, double exposure, double outgoing,
                         int waitingPayouts, double waitingOwed) {
        this(kind, currency, balance, exposure, outgoing, waitingPayouts, waitingOwed, null);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param kind           the policy kind whose premiums and claims it holds
     * @param currency       the id of its currency
     * @param balance        what it holds; below zero when the house covered payouts it could not
     * @param exposure       the coverage caps of its active and grace policies, added up
     * @param outgoing       payouts started whose outcome is not known yet
     * @param waitingPayouts how many approved claims wait for it to have the money
     * @param waitingOwed    what those claims are still owed together
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public InsurancePool(PolicyKind kind, String currency, double balance, double exposure, double outgoing,
                         int waitingPayouts, double waitingOwed, String companyId) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.balance = balance;
        this.exposure = exposure;
        this.outgoing = outgoing;
        this.waitingPayouts = waitingPayouts;
        this.waitingOwed = waitingOwed;
        this.companyId = companyId;
    }

    /** @return the policy kind whose premiums and claims it holds */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of its currency, such as {@code vault} */
    public String getCurrency() {
        return currency;
    }

    /**
     * @return what it holds: its starting balance from config.yml plus every premium and top-up,
     * less every payout, refund and withdrawal. Below zero when the house covered payouts it could not
     */
    public double getBalance() {
        return balance;
    }

    /** @return the coverage caps of its active and grace policies, added up: what it could be asked for at once */
    public double getExposure() {
        return exposure;
    }

    /**
     * @return balance divided by exposure, or {@link Double#POSITIVE_INFINITY} when nothing is
     * exposed. Admins set a target ({@code pool.reserve-ratio}) and a warning line ({@code pool.warn-ratio})
     */
    public double getReserveRatio() {
        return exposure <= 0 ? Double.POSITIVE_INFINITY : balance / exposure;
    }

    /** @return payouts that were started and whose outcome is not known yet */
    public double getOutgoing() {
        return outgoing;
    }

    /** @return how many approved claims wait for this pool to have the money */
    public int getWaitingPayouts() {
        return waitingPayouts;
    }

    /** @return what the waiting claims are still owed together */
    public double getWaitingOwed() {
        return waitingOwed;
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
        return "InsurancePool{" + kind + ":" + currency + ", balance=" + balance + ", exposure=" + exposure + "}";
    }
}
