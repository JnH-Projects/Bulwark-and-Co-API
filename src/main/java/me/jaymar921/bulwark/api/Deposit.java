package me.jaymar921.bulwark.api;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One fixed-term bank deposit, as it was when it was read. The player's money goes into the house
 * pool the bank uses ({@code bank.fund}) and comes back with simple interest at maturity, in one
 * payment; taken out early it loses {@code bank.deposits.early-penalty} percent of the interest so
 * far. A plain value: it does not follow later changes.
 */
public final class Deposit {

    private final String id;
    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double amount;
    private final double rate;
    private final Duration term;
    private final DepositState state;
    private final Instant created;
    private final double worth;
    private final boolean early;
    private final double seized;
    private final String seizedBy;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id       its id
     * @param player   whose deposit it is
     * @param kind     the policy kind of the house pool it is in
     * @param currency the id of that pool's currency
     * @param amount   what the player put in
     * @param rate     the yearly interest rate in percent, fixed when it was opened
     * @param term     how long it runs
     * @param state    where it is
     * @param created  when it was opened and its term started
     * @param worth    what it pays back: fixed once closing, otherwise what it would pay if taken out now
     * @param early    whether it was taken out before maturity
     * @param seized   what a loan in default took from it, or 0
     * @param seizedBy the id of that loan, or null
     */
    public Deposit(String id, UUID player, PolicyKind kind, String currency, double amount, double rate, Duration term,
                   DepositState state, Instant created, double worth, boolean early, double seized, String seizedBy) {
        this.id = Objects.requireNonNull(id, "id");
        this.player = Objects.requireNonNull(player, "player");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.amount = amount;
        this.rate = rate;
        this.term = Objects.requireNonNull(term, "term");
        this.state = Objects.requireNonNull(state, "state");
        this.created = Objects.requireNonNull(created, "created");
        this.worth = worth;
        this.early = early;
        this.seized = seized;
        this.seizedBy = seizedBy;
    }

    /** @return its id, eight letters, as {@code /bulwark bank withdraw} takes it */
    public String getId() {
        return id;
    }

    /** @return whose deposit it is */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy kind of the house pool it is in */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the currency it is in, such as {@code vault} */
    public String getCurrency() {
        return currency;
    }

    /** @return what the player put in */
    public double getAmount() {
        return amount;
    }

    /** @return the yearly interest rate in percent, fixed when it was opened */
    public double getRate() {
        return rate;
    }

    /** @return how long it runs from {@link #getCreated()} */
    public Duration getTerm() {
        return term;
    }

    /** @return where it is */
    public DepositState getState() {
        return state;
    }

    /** @return when it was opened and its term started */
    public Instant getCreated() {
        return created;
    }

    /** @return when its term ends and it pays back with all its interest */
    public Instant getMaturity() {
        return created.plus(term);
    }

    /**
     * @return what it pays back: once {@link DepositState#CLOSING} or {@link DepositState#CLOSED}
     * the fixed payout, before that what it would pay if taken out now. A loan in default may have
     * taken part of it; the player gets what is left
     */
    public double getWorth() {
        return worth;
    }

    /** @return whether it was taken out before maturity */
    public boolean isEarly() {
        return early;
    }

    /** @return what a loan in default took from it, or 0 */
    public double getSeized() {
        return seized;
    }

    /** @return the id of the loan in default that took from it, or null */
    public String getSeizedBy() {
        return seizedBy;
    }

    @Override
    public String toString() {
        return "Deposit{" + id + " " + player + " " + kind + ":" + currency + " amount=" + amount + " " + state + "}";
    }
}
