package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.PolicyKind;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * Money went into or out of an insurance pool: the payment that moved it is settled. Called once
 * per payment, on a server thread: the main thread, or on Folia the player's region or the global
 * region. A payment an admin settles by hand with {@code /bulwark ledger resolve} counts too.
 */
public final class PoolChangedEvent extends Event {

    /** What moved the money. */
    public enum Cause {
        /** A player's premium came in. */
        PREMIUM,
        /** A premium went back to the player, after a cancel. */
        REFUND,
        /** A claim, or one part of it, was paid. */
        PAYOUT,
        /** An admin put money in. */
        TOP_UP,
        /** An admin took money out. */
        WITHDRAWAL,
        /** A player bought shares in the pool. */
        SHARES_BOUGHT,
        /** A player sold shares back to the pool. */
        SHARES_SOLD,
        /** A dividend was paid to a shareholder. */
        DIVIDEND,
        /** A player opened a bank deposit with money from the pool's currency. */
        DEPOSIT,
        /** A bank deposit was paid back to its player, with its interest. */
        DEPOSIT_RETURNED,
        /** The bank lent a player money out of the pool. */
        LOAN,
        /** A loan instalment or repayment came in, or what was taken for a loan in default. */
        LOAN_REPAYMENT
    }

    private static final HandlerList HANDLERS = new HandlerList();

    private final PolicyKind kind;
    private final String currency;
    private final Cause cause;
    private final double change;
    private final double balance;
    private final UUID player;
    private final String payment;
    private final String companyId;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param kind     the pool's policy kind
     * @param currency the id of the pool's currency
     * @param cause    what moved the money
     * @param change   how much came in, below zero for money that went out
     * @param balance  the pool's balance afterwards
     * @param player   whose money it was, or who got it
     * @param payment  the ledger entry of the payment
     */
    public PoolChangedEvent(PolicyKind kind, String currency, Cause cause, double change, double balance,
                            UUID player, String payment) {
        this(kind, currency, cause, change, balance, player, payment, null);
    }

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param kind     the pool's policy kind
     * @param currency the id of the pool's currency
     * @param cause    what moved the money
     * @param change   how much came in, below zero for money that went out
     * @param balance  the pool's balance afterwards
     * @param player   whose money it was, or who got it
     * @param payment  the ledger entry of the payment
     * @param companyId the id of the player-run company whose pool it is, or null for the house's
     */
    public PoolChangedEvent(PolicyKind kind, String currency, Cause cause, double change, double balance,
                            UUID player, String payment, String companyId) {
        this.kind = kind;
        this.currency = currency;
        this.cause = cause;
        this.change = change;
        this.balance = balance;
        this.player = player;
        this.payment = payment;
        this.companyId = companyId;
    }

    /** @return the pool's policy kind */
    public PolicyKind getKind() {
        return kind;
    }

    /** @return the id of the pool's currency */
    public String getCurrency() {
        return currency;
    }

    /** @return what moved the money */
    public Cause getCause() {
        return cause;
    }

    /** @return how much came in, below zero for money that went out */
    public double getChange() {
        return change;
    }

    /** @return the pool's balance afterwards */
    public double getBalance() {
        return balance;
    }

    /** @return whose money it was, or who got it: the player, or the admin for a top-up or withdrawal */
    public UUID getPlayer() {
        return player;
    }

    /** @return the ledger entry of the payment, as {@code /bulwark ledger} shows it */
    public String getPayment() {
        return payment;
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
