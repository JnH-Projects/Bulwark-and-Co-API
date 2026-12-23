package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * A player-run insurance company, as it was when it was read. A company has its own insurance pools,
 * one per policy kind in its currency, which follow the same rules as the house's: see
 * {@link InsurancePool#getCompanyId()}. A plain value: it does not follow later changes.
 */
public final class Company {

    private final String id;
    private final String name;
    private final UUID owner;
    private final CompanyState state;
    private final String currency;
    private final boolean takingInvestors;
    private final Map<UUID, CompanyRole> members;
    private final Instant founded;
    private final String ownerAccount;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param id              its id, eight letters
     * @param name            its name, as its owner typed it
     * @param owner           who owns it
     * @param state           where it is in its life
     * @param currency        the id of its currency: its pools are in this currency
     * @param takingInvestors whether its owner opened its pools to investors
     * @param members         everyone in it and their role, the owner included
     * @param founded         when it was founded
     */
    public Company(String id, String name, UUID owner, CompanyState state, String currency, boolean takingInvestors,
                   Map<UUID, CompanyRole> members, Instant founded) {
        this(id, name, owner, state, currency, takingInvestors, members, founded, null);
    }

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param ownerAccount the account of a {@link CompanyOwner} it is linked to, or null
     * @since API version 2
     */
    public Company(String id, String name, UUID owner, CompanyState state, String currency, boolean takingInvestors,
                   Map<UUID, CompanyRole> members, Instant founded, String ownerAccount) {
        this.ownerAccount = ownerAccount;
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.owner = Objects.requireNonNull(owner, "owner");
        this.state = Objects.requireNonNull(state, "state");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.takingInvestors = takingInvestors;
        this.members = Collections.unmodifiableMap(new LinkedHashMap<>(members));
        this.founded = Objects.requireNonNull(founded, "founded");
    }

    /** @return its id, eight letters, which never changes; also the end of its pools' ids */
    public String getId() {
        return id;
    }

    /**
     * @return its name, as its owner typed it. It may change. Bulwark never lets colour codes into a
     * name, but show it as plain text all the same
     */
    public String getName() {
        return name;
    }

    /** @return who owns it */
    public UUID getOwner() {
        return owner;
    }

    /** @return where it is in its life */
    public CompanyState getState() {
        return state;
    }

    /** @return the id of its currency */
    public String getCurrency() {
        return currency;
    }

    /**
     * @return whether its owner opened its pools to investors. Players can buy shares only while
     * this is on and the server allows investing
     */
    public boolean isTakingInvestors() {
        return takingInvestors;
    }

    /** @return everyone in it and their role, the owner included, in the order they joined; cannot be changed */
    public Map<UUID, CompanyRole> getMembers() {
        return members;
    }

    /**
     * @param player a player
     * @return their role in it, or null when they are not in it
     */
    public CompanyRole getRole(UUID player) {
        return members.get(player);
    }

    /** @return when it was founded */
    public Instant getFounded() {
        return founded;
    }

    /**
     * @return the account of another plugin's company it is linked to, such as {@code venture:3f2a9c},
     * or null when it stands alone. A linked company takes no investors in Bulwark: the other plugin
     * runs its shares and dividends. See {@link CompanyOwner}
     * @since API version 2
     */
    public String getOwnerAccount() {
        return ownerAccount;
    }

    @Override
    public String toString() {
        return "Company{" + id + ", " + name + ", " + state + "}";
    }
}
