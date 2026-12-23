package me.jaymar921.bulwark.api;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A policy file under {@code plugins/BulwarkAndCo/policies/}: one kind of policy players can buy,
 * with its tiers. A plain value as it was when it was read: it does not follow later edits.
 */
public final class ProductInfo {

    private final String id;
    private final String displayName;
    private final PolicyKind kind;
    private final String currency;
    private final boolean forSale;
    private final Duration billingPeriod;
    private final Duration gracePeriod;
    private final List<TierInfo> tiers;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id            the file name without {@code .yml}
     * @param displayName   the name shown to players, colour codes translated
     * @param kind          what it covers
     * @param currency      the id of the currency it is priced in, or null when that currency is unknown
     * @param forSale       whether players can buy it now
     * @param billingPeriod how often a premium is due
     * @param gracePeriod   how long a late premium may stay unpaid before the policy lapses
     * @param tiers         its tiers, in the file's order
     */
    public ProductInfo(String id, String displayName, PolicyKind kind, String currency, boolean forSale,
                       Duration billingPeriod, Duration gracePeriod, List<TierInfo> tiers) {
        this.id = Objects.requireNonNull(id, "id");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.currency = currency;
        this.forSale = forSale;
        this.billingPeriod = Objects.requireNonNull(billingPeriod, "billingPeriod");
        this.gracePeriod = Objects.requireNonNull(gracePeriod, "gracePeriod");
        this.tiers = Collections.unmodifiableList(new ArrayList<>(tiers));
    }

    /** @return the file name without {@code .yml}, such as {@code death}. Policies and events name it as their product */
    public String getId() {
        return id;
    }

    /** @return the name shown to players, colour codes translated */
    public String getDisplayName() {
        return displayName;
    }

    /** @return what it covers */
    public PolicyKind getKind() {
        return kind;
    }

    /**
     * @return the id of the currency it is priced in, the server's default resolved, or null when
     * the file names a currency that is not registered
     */
    public String getCurrency() {
        return currency;
    }

    /** @return whether players can buy it now: enabled, with at least one tier */
    public boolean isForSale() {
        return forSale;
    }

    /** @return how often a premium is due */
    public Duration getBillingPeriod() {
        return billingPeriod;
    }

    /** @return how long a late premium may stay unpaid before the policy lapses */
    public Duration getGracePeriod() {
        return gracePeriod;
    }

    /** @return its tiers in the file's order; unmodifiable, never null */
    public List<TierInfo> getTiers() {
        return tiers;
    }

    /**
     * One of its tiers.
     *
     * @param tierId the tier's key
     * @return the tier, or null when there is none by that key
     */
    public TierInfo getTier(String tierId) {
        for (TierInfo tier : tiers) {
            if (tier.getId().equals(tierId)) return tier;
        }
        return null;
    }

    @Override
    public String toString() {
        return "ProductInfo{" + id + ", " + kind + "}";
    }
}
