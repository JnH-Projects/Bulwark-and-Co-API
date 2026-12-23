package me.jaymar921.bulwark.api;

import java.util.Objects;

/** How a withdrawal or deposit went. */
public final class CurrencyResult {

    /** Why money did not move. More may be added, so treat one you do not know as {@link #REFUSED}. */
    public enum Failure {
        /** The player does not have enough. */
        INSUFFICIENT_FUNDS,
        /** The currency only works for online players, and this one is not. */
        PLAYER_OFFLINE,
        /** The player has no account in this currency. */
        NO_ACCOUNT,
        /** Not an amount this currency can move: zero, negative, not a number, or a fraction of something whole. */
        INVALID_AMOUNT,
        /** The currency is not working now. */
        UNAVAILABLE,
        /** The currency said no for another reason. */
        REFUSED,
        /** The currency broke part way. The money may or may not have moved. */
        ERROR
    }

    private static final CurrencyResult SUCCESS = new CurrencyResult(null, "");

    private final Failure failure;
    private final String detail;

    private CurrencyResult(Failure failure, String detail) {
        this.failure = failure;
        this.detail = detail;
    }

    /**
     * The money moved.
     *
     * @return a successful result
     */
    public static CurrencyResult success() {
        return SUCCESS;
    }

    /**
     * The money did not move.
     *
     * @param failure why
     * @return a failed result
     */
    public static CurrencyResult failed(Failure failure) {
        return failed(failure, null);
    }

    /**
     * The money did not move, with details for the server log.
     *
     * @param failure why
     * @param detail  more about it, or null
     * @return a failed result
     */
    public static CurrencyResult failed(Failure failure, String detail) {
        return new CurrencyResult(Objects.requireNonNull(failure, "failure"), detail == null ? "" : detail);
    }

    /**
     * Whether the money moved.
     *
     * @return true when all of it did
     */
    public boolean isSuccess() {
        return failure == null;
    }

    /**
     * Why the money did not move.
     *
     * @return the reason, or null after a success
     */
    public Failure failure() {
        return failure;
    }

    /**
     * More about a failure, for the server log.
     *
     * @return the details, empty when there are none
     */
    public String detail() {
        return detail;
    }

    @Override
    public String toString() {
        if (failure == null) return "SUCCESS";
        return detail.isEmpty() ? failure.name() : failure + ": " + detail;
    }
}
