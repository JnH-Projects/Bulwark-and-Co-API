package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * One run of a server event from the plugin's {@code events/} folder, such as a plague or a boom,
 * as it was when it was read: when it started and ends, and what it does to the numbers while it
 * runs. A plain value: it does not follow later changes, also not edits to the event's file.
 *
 * <p>While events run, a policy's premium is multiplied by {@link #getPremiumFactor} of every
 * event that runs, and so is the payout of a claim decided then (the tier's coverage cap still
 * holds); the shifts of all running events add up. Premiums already billed, claims already
 * decided, deposits already opened and loans already taken keep the numbers they had.</p>
 */
public final class MarketEvent {

    private final String id;
    private final String displayName;
    private final Instant started;
    private final Instant ends;
    private final Instant ended;
    private final String startedBy;
    private final String stoppedBy;
    private final Map<PolicyKind, Double> premiums;
    private final Map<PolicyKind, Double> payouts;
    private final double dividendShift;
    private final double depositRateShift;
    private final double loanRateShift;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id               the event's file name without {@code .yml}, as
     *                         {@code /bulwark event start} takes it
     * @param displayName      the name players see, with {@code &} colour codes
     * @param started          when this run started
     * @param ends             when its time is up
     * @param ended            when it ended, or null while it runs
     * @param startedBy        a player's name, {@code console}, {@code chance}, or the name another
     *                         plugin gave
     * @param stoppedBy        who stopped it early, or null
     * @param premiums         the premium multiplier per policy kind; a missing kind is 1
     * @param payouts          the payout multiplier per policy kind; a missing kind is 1
     * @param dividendShift    percent points added to the dividend percent
     * @param depositRateShift percent points added to deposit rates
     * @param loanRateShift    percent points added to the loan rate
     */
    public MarketEvent(String id, String displayName, Instant started, Instant ends, Instant ended, String startedBy,
                       String stoppedBy, Map<PolicyKind, Double> premiums, Map<PolicyKind, Double> payouts,
                       double dividendShift, double depositRateShift, double loanRateShift) {
        this.id = Objects.requireNonNull(id, "id");
        this.displayName = displayName == null ? id : displayName;
        this.started = Objects.requireNonNull(started, "started");
        this.ends = Objects.requireNonNull(ends, "ends");
        this.ended = ended;
        this.startedBy = startedBy;
        this.stoppedBy = stoppedBy;
        this.premiums = copy(premiums);
        this.payouts = copy(payouts);
        this.dividendShift = dividendShift;
        this.depositRateShift = depositRateShift;
        this.loanRateShift = loanRateShift;
    }

    private static Map<PolicyKind, Double> copy(Map<PolicyKind, Double> factors) {
        Map<PolicyKind, Double> copy = new EnumMap<>(PolicyKind.class);
        if (factors != null) copy.putAll(factors);
        return Collections.unmodifiableMap(copy);
    }

    /** @return the event's file name without {@code .yml}, such as {@code plague} */
    public String getId() {
        return id;
    }

    /** @return the name players see, with {@code &} colour codes */
    public String getDisplayName() {
        return displayName;
    }

    /** @return when this run started */
    public Instant getStarted() {
        return started;
    }

    /** @return when its time is up. Real time: it counts also while the server is off */
    public Instant getEnds() {
        return ends;
    }

    /** @return when it ended, or null while it runs */
    public Instant getEnded() {
        return ended;
    }

    /** @return whether it runs */
    public boolean isRunning() {
        return ended == null;
    }

    /** @return a player's name, {@code console}, {@code chance}, or the name another plugin gave */
    public String getStartedBy() {
        return startedBy;
    }

    /**
     * @return who stopped it before its time: a player's name, {@code console}, {@code file} when
     * its file was turned off or taken away, or the name another plugin gave; null when its time
     * ran out or it runs
     */
    public String getStoppedBy() {
        return stoppedBy;
    }

    /**
     * @param kind a policy kind
     * @return what premiums of that kind are multiplied by while it runs; 1 for no change
     */
    public double getPremiumFactor(PolicyKind kind) {
        Double factor = premiums.get(kind);
        return factor == null ? 1 : factor;
    }

    /**
     * @param kind a policy kind
     * @return what payouts of that kind are multiplied by for claims decided while it runs; 1 for
     * no change
     */
    public double getPayoutFactor(PolicyKind kind) {
        Double factor = payouts.get(kind);
        return factor == null ? 1 : factor;
    }

    /** @return percent points added to {@code invest.dividend-percent} while it runs */
    public double getDividendShift() {
        return dividendShift;
    }

    /** @return percent points added to the yearly rate of deposits opened while it runs */
    public double getDepositRateShift() {
        return depositRateShift;
    }

    /** @return percent points added to the yearly rate of loans taken while it runs */
    public double getLoanRateShift() {
        return loanRateShift;
    }

    @Override
    public String toString() {
        return "MarketEvent{" + id + " " + started + " to " + (ended == null ? ends : ended)
                + (ended == null ? " running" : " ended") + "}";
    }
}
