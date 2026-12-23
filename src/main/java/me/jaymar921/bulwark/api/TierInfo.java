package me.jaymar921.bulwark.api;

import java.time.Duration;
import java.util.Objects;

/** One tier of a policy file, as it was when it was read. A plain value: it does not follow later edits. */
public final class TierInfo {

    private final String id;
    private final String name;
    private final double premium;
    private final double coverageCap;
    private final double payoutPercent;
    private final double deductible;
    private final Duration waitingPeriod;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id            the tier's key in its file
     * @param name          the name shown to players, colour codes translated
     * @param premium       the base premium per billing period, before a player's multipliers
     * @param coverageCap   the most one claim pays
     * @param payoutPercent the percent of a loss that is paid, 0 to 100
     * @param deductible    what is taken off a loss before it is paid
     * @param waitingPeriod how long after buying before claims are covered
     */
    public TierInfo(String id, String name, double premium, double coverageCap, double payoutPercent,
                    double deductible, Duration waitingPeriod) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.premium = premium;
        this.coverageCap = coverageCap;
        this.payoutPercent = payoutPercent;
        this.deductible = deductible;
        this.waitingPeriod = Objects.requireNonNull(waitingPeriod, "waitingPeriod");
    }

    /** @return the tier's key in its file, such as {@code basic} */
    public String getId() {
        return id;
    }

    /** @return the name shown to players, colour codes translated */
    public String getName() {
        return name;
    }

    /**
     * @return the base premium per billing period. A player pays it times their multipliers: see
     * {@link BulwarkAPI#getPremium}
     */
    public double getPremium() {
        return premium;
    }

    /** @return the most one claim pays */
    public double getCoverageCap() {
        return coverageCap;
    }

    /** @return the percent of a loss that is paid, 0 to 100 */
    public double getPayoutPercent() {
        return payoutPercent;
    }

    /** @return what is taken off a loss before it is paid */
    public double getDeductible() {
        return deductible;
    }

    /** @return how long after buying before claims are covered */
    public Duration getWaitingPeriod() {
        return waitingPeriod;
    }

    @Override
    public String toString() {
        return "TierInfo{" + id + ", premium=" + premium + "}";
    }
}
