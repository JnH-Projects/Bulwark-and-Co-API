package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Accounts another plugin owns, such as company treasuries, which can hold policies: their premiums
 * are charged to the account and their claims are paid to it.
 *
 * <p>Register it as a Bukkit service while your plugin enables:</p>
 *
 * <pre>{@code
 * getServer().getServicesManager().register(AccountProvider.class, new TreasuryAccounts(), this, ServicePriority.Normal);
 * }</pre>
 *
 * <p>It is picked up at once, and dropped when your plugin is disabled. Account ids are
 * {@code <id()>:<your own id>}, such as {@code venture:3f2a9c}; Bulwark asks the provider whose
 * {@link #id()} starts the account id.</p>
 *
 * <p><b>Money.</b> Bulwark writes each charge and payment in its ledger as PENDING, calls
 * {@link #charge} or {@link #pay}, and settles the row when the future completes. The key is the
 * same every time Bulwark asks about the same row, also after a restart, so both must happen at
 * most once per key: asked again for a key that already went through, complete with
 * {@link CurrencyResult#success()} and move nothing. Complete with
 * {@link CurrencyResult.Failure#ERROR} only when you cannot tell whether the money moved; Bulwark
 * then leaves the row PENDING and asks again later with the same key. Any other failure means
 * nothing moved.</p>
 *
 * <p><b>Threads.</b> Every method may be called from any thread. Keep the plain methods quick and
 * free of calls that need the main thread. The futures may complete on any thread; Bulwark never
 * waits on them from a server thread.</p>
 *
 * @since API version 2
 */
public interface AccountProvider {

    /**
     * The start of this provider's account ids.
     *
     * @return 1 to 32 lower case letters, digits, {@code -} and {@code _}, such as {@code venture};
     * always the same one. The first provider to register an id keeps it
     */
    String id();

    /**
     * Whether an account exists and belongs to this provider.
     *
     * @param account the account id, {@code <id()>:...}
     * @return true when it exists now
     */
    boolean owns(String account);

    /**
     * The account's name as players read it.
     *
     * @param account the account id
     * @return the name, such as a company's name, or null when there is no such account
     */
    String name(String account);

    /**
     * Whether a player may buy and cancel policies, insure shops and areas, and see claims for an
     * account. Asked each time, so a change applies at once.
     *
     * @param player  the player
     * @param account the account id
     * @return true when they may act for it
     */
    boolean mayAct(UUID player, String account);

    /**
     * The accounts a player may act for, for menus and tab completion.
     *
     * @param player the player
     * @return the account ids, never null
     */
    List<String> accountsOf(UUID player);

    /**
     * Takes money from an account, such as a premium. All of it or nothing.
     *
     * @param account  the account that pays
     * @param currency the id of Bulwark's currency the amount is in, such as {@code vault}; refuse
     *                 with {@link CurrencyResult.Failure#REFUSED} a currency you cannot charge in
     * @param amount   how much, more than zero
     * @param reason   what it is for, in words a player can read
     * @param key      makes it happen once, at most 100 letters, starting {@code bulwark:}
     * @return completes with {@link CurrencyResult#success()} only when the money was taken
     */
    CompletableFuture<CurrencyResult> charge(String account, String currency, double amount, String reason,
                                             String key);

    /**
     * Gives money to an account, such as a claim's payout. All of it or nothing.
     *
     * @param account  the account that is paid
     * @param currency the id of Bulwark's currency the amount is in
     * @param amount   how much, more than zero
     * @param reason   what it is for, in words a player can read
     * @param key      makes it happen once, as for {@link #charge}
     * @return completes with {@link CurrencyResult#success()} only when the money was given
     */
    CompletableFuture<CurrencyResult> pay(String account, String currency, double amount, String reason, String key);

    /**
     * Money taken from an account by something other than this provider since a moment, such as a
     * theft from a treasury. Bulwark files a claim for each on the account's business policy, once
     * per {@link AccountLoss#getId()}. The default reports nothing.
     *
     * @param account the account id
     * @param since   the earliest loss wanted
     * @return the losses, oldest first, never null
     */
    default List<AccountLoss> losses(String account, Instant since) {
        return Collections.emptyList();
    }
}
