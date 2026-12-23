package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Objects;

/**
 * Money taken from an account by something other than its provider, as
 * {@link AccountProvider#losses} reports it.
 *
 * @since API version 2
 */
public final class AccountLoss {

    private final String id;
    private final String cause;
    private final double value;
    private final Instant at;

    /**
     * @param id    the loss's own id, which never changes: Bulwark files one claim per id. 1 to 64 letters
     * @param cause what happened, a short lower case word such as {@code theft}
     * @param value how much was taken, in the currency of the account's business policy
     * @param at    when it happened
     */
    public AccountLoss(String id, String cause, double value, Instant at) {
        this.id = Objects.requireNonNull(id, "id");
        this.cause = Objects.requireNonNull(cause, "cause");
        this.value = value;
        this.at = Objects.requireNonNull(at, "at");
    }

    /** @return the loss's own id */
    public String getId() {
        return id;
    }

    /** @return what happened, such as {@code theft} */
    public String getCause() {
        return cause;
    }

    /** @return how much was taken */
    public double getValue() {
        return value;
    }

    /** @return when it happened */
    public Instant getAt() {
        return at;
    }

    @Override
    public String toString() {
        return "AccountLoss{" + id + ", " + cause + ", " + value + "}";
    }
}
