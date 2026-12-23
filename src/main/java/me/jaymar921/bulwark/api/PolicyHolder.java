package me.jaymar921.bulwark.api;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

/**
 * Who holds a policy: a player, or an account another plugin owns, such as a company's treasury.
 * A plain value as it was when it was read.
 *
 * <p>Bulwark files an account's policies, claims, insured shops and areas under a
 * {@link #getUniqueId() unique id} made from the account id, the same on every server and after
 * every restart. So the methods of {@link BulwarkAPI} that take a player's {@link UUID} also answer
 * for an account: pass {@link #accountId(String)}.</p>
 *
 * @since API version 2
 */
public final class PolicyHolder {

    /** What kind of holder it is. */
    public enum Type {
        /** A player, as in Bulwark &amp; Co. 1.0. */
        PLAYER,
        /** An account an {@link AccountProvider} owns. */
        ACCOUNT
    }

    private static final String PREFIX = "BulwarkAccount:";

    private final Type type;
    private final UUID uniqueId;
    private final String account;
    private final String name;

    private PolicyHolder(Type type, UUID uniqueId, String account, String name) {
        this.type = type;
        this.uniqueId = uniqueId;
        this.account = account;
        this.name = name;
    }

    /**
     * A player.
     *
     * @param player the player's id
     * @param name   their name, or null when it is not known
     * @return the holder
     */
    public static PolicyHolder player(UUID player, String name) {
        return new PolicyHolder(Type.PLAYER, Objects.requireNonNull(player, "player"), null, name);
    }

    /**
     * An account.
     *
     * @param account the account id, such as {@code venture:3f2a9c}
     * @param name    its name as players read it, or null when it is not known
     * @return the holder
     */
    public static PolicyHolder account(String account, String name) {
        return new PolicyHolder(Type.ACCOUNT, accountId(account), account, name);
    }

    /**
     * The unique id Bulwark files an account under. It is a name-based id made from the account id,
     * so it never meets a player's.
     *
     * @param account the account id
     * @return its unique id
     */
    public static UUID accountId(String account) {
        Objects.requireNonNull(account, "account");
        return UUID.nameUUIDFromBytes((PREFIX + account).getBytes(StandardCharsets.UTF_8));
    }

    /** @return whether it is a player or an account */
    public Type getType() {
        return type;
    }

    /** @return whether it is an account */
    public boolean isAccount() {
        return type == Type.ACCOUNT;
    }

    /**
     * @return the player's id, or for an account the id Bulwark files it under, as
     * {@link #accountId(String)} makes it
     */
    public UUID getUniqueId() {
        return uniqueId;
    }

    /** @return the account id, such as {@code venture:3f2a9c}, or null for a player */
    public String getAccount() {
        return account;
    }

    /** @return the name as players read it, or null when it was not known */
    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PolicyHolder && ((PolicyHolder) other).uniqueId.equals(uniqueId);
    }

    @Override
    public int hashCode() {
        return uniqueId.hashCode();
    }

    @Override
    public String toString() {
        return "PolicyHolder{" + (account != null ? account : uniqueId.toString()) + "}";
    }
}
