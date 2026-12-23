package me.jaymar921.bulwark.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * A player-run company is being wound up: it went bankrupt, or an admin closed it. It sells nothing
 * from now on and its state is {@link me.jaymar921.bulwark.api.CompanyState#WINDING_UP}.
 *
 * <p>What follows, pool by pool and each step a ledger entry: claims that wait for its money are
 * paid in proportion to what is left ({@link ClaimPaidEvent} is not called for them), its running
 * policies end with a refund in proportion, or move to the house when {@link #isHouseTakesOver()},
 * then its shareholders share what remains by shares held, the company's own stake going to its
 * owner. Then it is {@link me.jaymar921.bulwark.api.CompanyState#CLOSED}. Claims still waiting for a
 * person are decided by admins first, and the wind-up waits for them.</p>
 *
 * <p>Not cancellable: by now the company cannot pay. Called on the global thread: the main thread,
 * or on Folia the global region.</p>
 */
public final class CompanyBankruptEvent extends Event {

    /** Why the company is wound up. */
    public enum Cause {
        /** A claim waited for the company's money longer than {@code companies.bankrupt-grace}. */
        UNPAID_CLAIM,
        /** A pool's reserve ratio stayed below {@code companies.bankrupt-ratio} that long. */
        LOW_RATIO,
        /** An admin closed it. */
        ADMIN,
        /**
         * The plugin that owns it ({@link me.jaymar921.bulwark.api.CompanyOwner}) reports the company it
         * is linked to is gone.
         *
         * @since API version 2
         */
        OWNER_GONE
    }

    private static final HandlerList HANDLERS = new HandlerList();

    private final String companyId;
    private final String name;
    private final UUID owner;
    private final Cause cause;
    private final boolean houseTakesOver;
    private final int claims;
    private final int policies;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param companyId      the company's id
     * @param name           its name
     * @param owner          its owner
     * @param cause          why it is wound up
     * @param houseTakesOver whether the house takes over its policies instead of ending them
     * @param claims         how many of its claims were not settled yet
     * @param policies       how many of its policies were running
     */
    public CompanyBankruptEvent(String companyId, String name, UUID owner, Cause cause, boolean houseTakesOver,
                                int claims, int policies) {
        this.companyId = companyId;
        this.name = name;
        this.owner = owner;
        this.cause = cause;
        this.houseTakesOver = houseTakesOver;
        this.claims = claims;
        this.policies = policies;
    }

    /** @return the company's id, as {@link me.jaymar921.bulwark.api.BulwarkAPI#getCompany(String)} takes it */
    public String getCompanyId() {
        return companyId;
    }

    /** @return its name */
    public String getName() {
        return name;
    }

    /** @return its owner */
    public UUID getOwner() {
        return owner;
    }

    /** @return why it is wound up */
    public Cause getCause() {
        return cause;
    }

    /** @return whether the house takes over its running policies on the same terms, instead of ending them */
    public boolean isHouseTakesOver() {
        return houseTakesOver;
    }

    /** @return how many of its claims were not settled when it started: waiting for money or for a person */
    public int getClaims() {
        return claims;
    }

    /** @return how many of its policies were running when it started */
    public int getPolicies() {
        return policies;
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
