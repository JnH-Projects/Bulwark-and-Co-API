package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** A claim on a policy. A plain value as it was when it was read: it does not change. */
public final class ClaimInfo {

    private final String id;
    private final UUID player;
    private final String policyId;
    private final String cause;
    private final double loss;
    private final ClaimStatus status;
    private final String denial;
    private final boolean restore;
    private final double amount;
    private final String currency;
    private final boolean pending;
    private final String reviewer;
    private final String note;
    private final Instant created;
    private final Instant updated;
    private final PolicyHolder holder;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id       the claim's id
     * @param player   who filed it
     * @param policyId the policy it is on
     * @param cause    what happened, such as {@code lava}
     * @param loss     what was lost, valued from the value table
     * @param status   where it is
     * @param denial   why it was denied, or null
     * @param restore  whether the lost items are given back rather than paid for
     * @param amount   what it pays, or would pay once approved
     * @param currency the currency it pays in, or null
     * @param pending  whether it waits for an agent or admin
     * @param reviewer the name of who decided it, or null
     * @param note     what the reviewer wrote, or null
     * @param created  when it was filed
     * @param updated  when its status last changed
     */
    public ClaimInfo(String id, UUID player, String policyId, String cause, double loss, ClaimStatus status,
                     String denial, boolean restore, double amount, String currency, boolean pending,
                     String reviewer, String note, Instant created, Instant updated) {
        this(id, player, policyId, cause, loss, status, denial, restore, amount, currency, pending, reviewer, note,
                created, updated, null);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param holder who holds the policy and is paid, or null for the player {@code player}
     * @since API version 2
     */
    public ClaimInfo(String id, UUID player, String policyId, String cause, double loss, ClaimStatus status,
                     String denial, boolean restore, double amount, String currency, boolean pending,
                     String reviewer, String note, Instant created, Instant updated, PolicyHolder holder) {
        this.holder = holder != null ? holder : PolicyHolder.player(Objects.requireNonNull(player, "player"), null);
        this.id = Objects.requireNonNull(id, "id");
        this.player = Objects.requireNonNull(player, "player");
        this.policyId = Objects.requireNonNull(policyId, "policyId");
        this.cause = Objects.requireNonNull(cause, "cause");
        this.loss = loss;
        this.status = Objects.requireNonNull(status, "status");
        this.denial = denial;
        this.restore = restore;
        this.amount = amount;
        this.currency = currency;
        this.pending = pending;
        this.reviewer = reviewer;
        this.note = note;
        this.created = Objects.requireNonNull(created, "created");
        this.updated = Objects.requireNonNull(updated, "updated");
    }

    /** @return the claim's id, as commands show it */
    public String getId() {
        return id;
    }

    /**
     * @return whose claim it is: the player, or for an account's claim the id Bulwark files the
     * account under; see {@link #getHolder()}
     */
    public UUID getPlayer() {
        return player;
    }

    /** @return the id of the policy it is on */
    public String getPolicyId() {
        return policyId;
    }

    /** @return what happened, such as {@code lava}, {@code entity-attack}, {@code block-explosion} or {@code bad-season} */
    public String getCause() {
        return cause;
    }

    /** @return what was lost, valued from the value table */
    public double getLoss() {
        return loss;
    }

    /** @return where it is */
    public ClaimStatus getStatus() {
        return status;
    }

    /**
     * @return why it was denied, or null: {@code NOT_ACTIVE}, {@code WAITING_PERIOD},
     * {@code COOLDOWN}, {@code EXCLUDED_CAUSE}, {@code NOTHING_TO_PAY}, {@code NO_TERMS},
     * {@code CLAIM_LIMIT} or {@code REVIEWER}. More may be added
     */
    public String getDenial() {
        return denial;
    }

    /** @return whether the lost items are given back rather than paid for */
    public boolean isRestore() {
        return restore;
    }

    /** @return what it pays, or would pay once approved; 0 when it was denied or the items are given back */
    public double getAmount() {
        return amount;
    }

    /** @return the id of the currency it pays in, or null */
    public String getCurrency() {
        return currency;
    }

    /** @return whether it waits for an agent or admin to decide it */
    public boolean isPending() {
        return pending;
    }

    /** @return the name of who decided it, such as a player's name or {@code CONSOLE}, or null when the rules did */
    public String getReviewer() {
        return reviewer;
    }

    /** @return what the reviewer wrote, or null */
    public String getNote() {
        return note;
    }

    /** @return when it was filed */
    public Instant getCreated() {
        return created;
    }

    /** @return when its status last changed */
    public Instant getUpdated() {
        return updated;
    }

    /**
     * @return who holds the policy and is paid: a player, or an account another plugin owns
     * @since API version 2
     */
    public PolicyHolder getHolder() {
        return holder;
    }

    @Override
    public String toString() {
        return "ClaimInfo{" + id + ", " + status + ", " + cause + "}";
    }
}
