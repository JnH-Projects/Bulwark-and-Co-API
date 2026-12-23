package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** A policy a player holds or held. A plain value as it was when it was read: it does not change. */
public final class PolicyInfo {

    private final String id;
    private final UUID player;
    private final String product;
    private final String tier;
    private final PolicyStatus status;
    private final Instant created;
    private final Instant paidUntil;
    private final String currency;
    private final double premium;
    private final String companyId;
    private final double premiumFactor;
    private final double coverFactor;
    private final PolicyHolder holder;

    /**
     * Made by Bulwark; there is no need to make one. A policy of the house.
     *
     * @param id        the policy's id
     * @param player    who holds it
     * @param product   the policy file it was bought from, without {@code .yml}
     * @param tier      the tier in that file
     * @param status    where it is in its life
     * @param created   when it was bought
     * @param paidUntil when the next premium is due, or null before the first is paid
     * @param currency  the currency of the last premium paid, or null
     * @param premium   the last premium paid, or 0
     */
    public PolicyInfo(String id, UUID player, String product, String tier, PolicyStatus status, Instant created,
                      Instant paidUntil, String currency, double premium) {
        this(id, player, product, tier, status, created, paidUntil, currency, premium, null, 1, 1);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id            the policy's id
     * @param player        who holds it
     * @param product       the policy file it was bought from, without {@code .yml}
     * @param tier          the tier in that file
     * @param status        where it is in its life
     * @param created       when it was bought
     * @param paidUntil     when the next premium is due, or null before the first is paid
     * @param currency      the currency of the last premium paid, or null
     * @param premium       the last premium paid, or 0
     * @param companyId     the id of the player-run company that sold it, or null for the house
     * @param premiumFactor what the seller multiplies the server's premium by; 1 for the house
     * @param coverFactor   the share of the server's coverage cap it pays, at most 1; 1 for the house
     */
    public PolicyInfo(String id, UUID player, String product, String tier, PolicyStatus status, Instant created,
                      Instant paidUntil, String currency, double premium, String companyId, double premiumFactor,
                      double coverFactor) {
        this(id, player, product, tier, status, created, paidUntil, currency, premium, companyId, premiumFactor,
                coverFactor, null);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param holder who holds it, or null for the player {@code player}
     * @since API version 2
     */
    public PolicyInfo(String id, UUID player, String product, String tier, PolicyStatus status, Instant created,
                      Instant paidUntil, String currency, double premium, String companyId, double premiumFactor,
                      double coverFactor, PolicyHolder holder) {
        this.holder = holder != null ? holder : PolicyHolder.player(Objects.requireNonNull(player, "player"), null);
        this.companyId = companyId;
        this.premiumFactor = premiumFactor;
        this.coverFactor = coverFactor;
        this.id = Objects.requireNonNull(id, "id");
        this.player = Objects.requireNonNull(player, "player");
        this.product = Objects.requireNonNull(product, "product");
        this.tier = Objects.requireNonNull(tier, "tier");
        this.status = Objects.requireNonNull(status, "status");
        this.created = Objects.requireNonNull(created, "created");
        this.paidUntil = paidUntil;
        this.currency = currency;
        this.premium = premium;
    }

    /** @return the policy's id, as commands and the ledger show it */
    public String getId() {
        return id;
    }

    /**
     * @return who holds it. For a policy an account holds, the id Bulwark files the account under,
     * {@link PolicyHolder#accountId(String)}; see {@link #getHolder()}
     */
    public UUID getPlayer() {
        return player;
    }

    /** @return the policy file it was bought from, without {@code .yml}, such as {@code death} */
    public String getProduct() {
        return product;
    }

    /** @return the tier in that file, such as {@code basic} */
    public String getTier() {
        return tier;
    }

    /** @return where it is in its life */
    public PolicyStatus getStatus() {
        return status;
    }

    /** @return when it was bought */
    public Instant getCreated() {
        return created;
    }

    /** @return when the next premium is due, or null before the first one is paid */
    public Instant getPaidUntil() {
        return paidUntil;
    }

    /** @return the id of the currency the last premium was paid in, or null */
    public String getCurrency() {
        return currency;
    }

    /** @return the last premium paid, or 0 */
    public double getPremium() {
        return premium;
    }

    /**
     * @return the id of the player-run company that sold the policy, or null when the house did. Its
     * premiums go to that company's pools and its claims are paid from them. See
     * {@link BulwarkAPI#getCompany(String)}
     */
    public String getCompanyId() {
        return companyId;
    }

    /**
     * @return what the company multiplies the server's premium for the tier by, as it was when the
     * policy was sold; 1 for the house
     */
    public double getPremiumFactor() {
        return premiumFactor;
    }

    /**
     * @return the share of the tier's coverage cap the policy pays, at most 1: a company may sell
     * less cover than the server's policy file, never more; 1 for the house
     */
    public double getCoverFactor() {
        return coverFactor;
    }

    /**
     * @return who holds it: a player, or an account another plugin owns. Every policy of
     * Bulwark &amp; Co. 1.0 is held by a player
     * @since API version 2
     */
    public PolicyHolder getHolder() {
        return holder;
    }

    @Override
    public String toString() {
        return "PolicyInfo{" + id + ", " + product + "/" + tier + ", " + status + "}";
    }
}
