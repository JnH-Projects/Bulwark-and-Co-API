package me.jaymar921.bulwark.api;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One bank loan, as it was when it was read. The money comes out of the house pool the bank uses
 * ({@code bank.fund}); simple interest for the whole term is added when it is taken, and it is paid
 * back in equal instalments every {@link #getPeriod()}. A missed instalment adds a late fee. A plain
 * value: it does not follow later changes.
 */
public final class Loan {

    private final String id;
    private final UUID player;
    private final PolicyKind kind;
    private final String currency;
    private final double principal;
    private final double rate;
    private final Duration term;
    private final Duration period;
    private final double total;
    private final double fees;
    private final double paid;
    private final double left;
    private final double due;
    private final double instalment;
    private final int missed;
    private final LoanState state;
    private final Instant created;
    private final Instant nextDue;
    private final Instant defaulted;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id         its id
     * @param player     who borrowed
     * @param kind       the policy kind of the house pool it came from
     * @param currency   the id of that pool's currency
     * @param principal  what the player was lent
     * @param rate       the yearly interest rate in percent
     * @param term       how long it runs
     * @param period     how often an instalment is due
     * @param total      what is to be paid back without late fees
     * @param fees       the late fees added so far
     * @param paid       what was paid back so far, what a default took included
     * @param left       what is still owed
     * @param due        what is behind now: instalments due and fees, less what was paid
     * @param instalment one instalment
     * @param missed     instalments missed in a row
     * @param state      where it is
     * @param created    when the player got the money
     * @param nextDue    when the next instalment is taken
     * @param defaulted  when it defaulted, or null
     */
    public Loan(String id, UUID player, PolicyKind kind, String currency, double principal, double rate, Duration term,
                Duration period, double total, double fees, double paid, double left, double due, double instalment,
                int missed, LoanState state, Instant created, Instant nextDue, Instant defaulted) {
        this.id = Objects.requireNonNull(id, "id");
        this.player = Objects.requireNonNull(player, "player");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.principal = principal;
        this.rate = rate;
        this.term = Objects.requireNonNull(term, "term");
        this.period = Objects.requireNonNull(period, "period");
        this.total = total;
        this.fees = fees;
        this.paid = paid;
        this.left = left;
        this.due = due;
        this.instalment = instalment;
        this.missed = missed;
        this.state = Objects.requireNonNull(state, "state");
        this.created = Objects.requireNonNull(created, "created");
        this.nextDue = nextDue;
        this.defaulted = defaulted;
    }

    /** @return its id, eight letters, as {@code /bulwark bank repay} takes it */
    public String getId() {
        return id;
    }

    /** @return who borrowed */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy kind of the house pool it came from */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the currency it is in, such as {@code vault} */
    public String getCurrency() {
        return currency;
    }

    /** @return what the player was lent */
    public double getPrincipal() {
        return principal;
    }

    /** @return the yearly interest rate in percent, fixed when it was taken */
    public double getRate() {
        return rate;
    }

    /** @return how long it runs from {@link #getCreated()}; the last instalment is due at its end */
    public Duration getTerm() {
        return term;
    }

    /** @return how often an instalment is due */
    public Duration getPeriod() {
        return period;
    }

    /** @return what is to be paid back without late fees: the principal and the interest for the whole term */
    public double getTotal() {
        return total;
    }

    /** @return the late fees added so far */
    public double getFees() {
        return fees;
    }

    /** @return what was paid back so far; for a loan in default, what was taken from deposits and shares included */
    public double getPaid() {
        return paid;
    }

    /** @return what is still owed: the total and fees, less what was paid. For a loan in default, what was written off */
    public double getLeft() {
        return left;
    }

    /** @return what is behind now: instalments due by now and fees, less what was paid; 0 when up to date */
    public double getDue() {
        return due;
    }

    /** @return one instalment; the last one is what is left */
    public double getInstalment() {
        return instalment;
    }

    /** @return instalments missed in a row; at {@code bank.loans.default-after} the loan defaults */
    public int getMissed() {
        return missed;
    }

    /** @return where it is */
    public LoanState getState() {
        return state;
    }

    /** @return when the player got the money and its term started */
    public Instant getCreated() {
        return created;
    }

    /** @return when the next instalment is taken, or null when nothing more is billed */
    public Instant getNextDue() {
        return nextDue;
    }

    /** @return when it defaulted, or null */
    public Instant getDefaulted() {
        return defaulted;
    }

    @Override
    public String toString() {
        return "Loan{" + id + " " + player + " " + kind + ":" + currency + " principal=" + principal + " " + state + "}";
    }
}
