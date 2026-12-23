package me.jaymar921.bulwark.api;

import java.util.OptionalDouble;
import java.util.UUID;

/**
 * A currency policies can be priced in.
 *
 * <p>To add one, register it as a Bukkit service while your plugin enables:</p>
 *
 * <pre>{@code
 * getServer().getServicesManager().register(CurrencyProvider.class, new GemCurrency(), this, ServicePriority.Normal);
 * }</pre>
 *
 * <p>It is picked up at once, and dropped when your plugin is disabled.</p>
 *
 * <p><b>Threads.</b> {@link #id}, {@link #displayName}, {@link #format}, {@link #isAvailable} and
 * {@link #supportsOffline} may be called from any thread, as {@link BulwarkAPI} answers from any
 * thread: keep them quick and free of Bukkit calls that need the main thread. The methods that read
 * or move money are called, on Spigot and Paper, on the main thread. On Folia they are called on
 * the thread that owns the player when they are online, and the global region thread when they are
 * not, so calls for two players can come at the same time.</p>
 *
 * <p><b>Failures.</b> What can be expected to go wrong is reported, not thrown: see
 * {@link CurrencyResult}. If a method does throw, Bulwark logs it and reports
 * {@link CurrencyResult.Failure#ERROR}.</p>
 */
public interface CurrencyProvider {

    /**
     * The name used in settings and policy files.
     *
     * @return 1 to 64 lower case letters, digits, {@code -} and {@code _}. Always the same one, and
     * not one another currency has: the first keeps it, and the built-in ones come first.
     */
    String id();

    /**
     * The name shown to players.
     *
     * @return the name, such as {@code Gems}
     */
    String displayName();

    /**
     * An amount as players read it.
     *
     * @param amount how much
     * @return the text, such as {@code 250 gems}
     */
    String format(double amount);

    /**
     * Whether the currency works now. False when the plugin behind it is missing or not ready.
     *
     * @return whether the other methods can be used
     */
    boolean isAvailable();

    /**
     * Whether players who are not online can be charged and paid.
     *
     * @return false when only online players can
     */
    boolean supportsOffline();

    /**
     * What a player has.
     *
     * @param player whose balance
     * @return the balance, or empty when the player has no account or cannot be looked up now
     */
    OptionalDouble balance(UUID player);

    /**
     * Whether a player can pay an amount.
     *
     * @param player who would pay
     * @param amount how much, more than zero
     * @return whether {@link #withdraw} would find enough
     */
    boolean has(UUID player, double amount);

    /**
     * Takes money. All of it or nothing.
     *
     * @param player who pays
     * @param amount how much, more than zero
     * @param reason what it is for, in words a player can read
     * @return {@link CurrencyResult#success()} only when the money was taken
     */
    CurrencyResult withdraw(UUID player, double amount, String reason);

    /**
     * Gives money. All of it or nothing.
     *
     * @param player who is paid
     * @param amount how much, more than zero
     * @param reason what it is for, in words a player can read
     * @return {@link CurrencyResult#success()} only when the money was given
     */
    CurrencyResult deposit(UUID player, double amount, String reason);
}
