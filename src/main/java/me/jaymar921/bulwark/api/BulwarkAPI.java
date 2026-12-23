package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;

/**
 * What other plugins can read from Bulwark &amp; Co.: policy files, policies, claims, currencies,
 * insurance pools and their shares.
 *
 * <p>Bulwark registers it as a Bukkit service while it enables. Declare
 * {@code softdepend: [BulwarkAndCo]} in your plugin.yml and fetch it in {@code onEnable}:</p>
 *
 * <pre>{@code
 * RegisteredServiceProvider<BulwarkAPI> found = getServer().getServicesManager().getRegistration(BulwarkAPI.class);
 * BulwarkAPI bulwark = found == null ? null : found.getProvider();   // null: not installed
 * }</pre>
 *
 * <p>To add a currency, register a {@link CurrencyProvider} as a service of its own. To let
 * accounts of your plugin, such as company treasuries, hold policies, register an
 * {@link AccountProvider}; to own Bulwark's companies, a {@link CompanyOwner}. To follow
 * what happens to policies and claims, listen to the events in {@code me.jaymar921.bulwark.api.event}.</p>
 *
 * <p><b>Threads.</b> Every method may be called from any thread, async tasks included, and on
 * Folia from any region. None of them moves money or touches the world.</p>
 *
 * <p><b>Returns.</b> Lists are never null and cannot be changed; they are copies, so they do not
 * follow later changes. A lookup by id returns null when there is nothing by that id. Results are
 * plain values as they were at the call.</p>
 *
 * <p><b>Compatibility.</b> Methods are only ever added. {@link #getApiVersion()} rises when one is,
 * so check it before calling a method newer than the version you compiled against.</p>
 */
public interface BulwarkAPI {

    /**
     * The version of this contract. 1 for Bulwark &amp; Co. 1.0, 2 for 1.1. It rises when methods, events or
     * values are added, and never falls.
     *
     * @return the API version
     */
    int getApiVersion();

    /**
     * The running Bulwark &amp; Co. version, as its plugin.yml gives it.
     *
     * @return the version, such as {@code 1.0.0}
     */
    String getPluginVersion();

    /**
     * Every policy file that loaded, for sale or not.
     *
     * @return the files, by id
     */
    List<ProductInfo> getProducts();

    /**
     * One policy file.
     *
     * @param productId the file name without {@code .yml}, such as {@code death}
     * @return the file, or null when none by that name loaded
     */
    ProductInfo getProduct(String productId);

    /**
     * Every policy a player holds or held, ended ones included.
     *
     * @param player whose policies
     * @return the policies, oldest first
     */
    List<PolicyInfo> getPolicies(UUID player);

    /**
     * One policy.
     *
     * @param policyId the policy's id
     * @return the policy, or null when there is none by that id
     */
    PolicyInfo getPolicy(String policyId);

    /**
     * The policy a player holds from one policy file: being bought, active or in its grace period. A
     * player holds at most one per file.
     *
     * @param player    whose policy
     * @param productId the file name without {@code .yml}
     * @return the policy, or null when they hold none from that file
     */
    PolicyInfo getHeldPolicy(UUID player, String productId);

    /**
     * Whether a player holds a running policy ({@link PolicyStatus#isLive()}) of a kind. It does not
     * say whether a claim now would be paid: waiting periods, excluded causes and limits still apply.
     *
     * @param player who
     * @param kind   what it covers
     * @return true when they hold one
     */
    boolean hasLivePolicy(UUID player, PolicyKind kind);

    /**
     * What a player would pay now for a tier each billing period: its premium times their
     * multipliers (claims history and jobs), rounded the way the currency charges it.
     *
     * @param player    who would pay
     * @param productId the file name without {@code .yml}
     * @param tierId    the tier's key
     * @return the premium, or empty when there is no such file or tier, or its currency is missing
     */
    OptionalDouble getPremium(UUID player, String productId, String tierId);

    /**
     * What a player's premiums are multiplied by now, from their claims history and jobs.
     *
     * @param player who
     * @return the multiplier, 1 when nothing changes their price
     */
    double getPremiumMultiplier(UUID player);

    /**
     * Every claim a player filed.
     *
     * @param player whose claims
     * @return the claims, oldest first
     */
    List<ClaimInfo> getClaims(UUID player);

    /**
     * One claim.
     *
     * @param claimId the claim's id
     * @return the claim, or null when there is none by that id
     */
    ClaimInfo getClaim(String claimId);

    /**
     * The claims that wait for an agent or admin.
     *
     * @return the claims, oldest first
     */
    List<ClaimInfo> getReviewQueue();

    /**
     * The currencies that work now, those of other plugins included.
     *
     * @return their ids, such as {@code xp} and {@code vault}
     */
    List<String> getCurrencies();

    /**
     * The currency policy files use when they do not name one.
     *
     * @return its id, as {@code currency.default} in config.yml sets it
     */
    String getDefaultCurrency();

    /**
     * An amount as players read it in a currency.
     *
     * @param currencyId the currency's id
     * @param amount     how much
     * @return the text, such as {@code 250 XP}, or null when there is no currency by that id
     */
    String formatAmount(String currencyId, double amount);

    /**
     * One insurance pool: the money for one policy kind in one currency. It reads the same whether
     * {@code pool.enabled} is on or not; that setting only decides whether payouts wait for it.
     *
     * @param kind       the policy kind
     * @param currencyId the currency's id
     * @return the house's pool, or null when there is no currency by that id. A pool nothing went
     * into yet reads as its starting balance with no exposure. For a company's pools, see {@link #getPools()}
     */
    InsurancePool getPool(PolicyKind kind, String currencyId);

    /**
     * Every pool that has anything: money in the ledger, a running policy, a policy file of its kind
     * and currency, or a claim waiting for it. The pools of player-run companies are listed too,
     * after the house's: each has a {@link InsurancePool#getCompanyId()}.
     *
     * @return the pools: the house's, then each company's, by kind, then currency
     */
    List<InsurancePool> getPools();

    /**
     * Every pool a player has or had shares in, with what they hold now and what they made.
     *
     * @param player whose shares
     * @return their holdings, by kind, then currency; a pool they sold out of is still listed, with 0 shares
     */
    List<Holding> getHoldings(UUID player);

    /**
     * What one share of a pool is worth now: the pool's money, less payouts on their way out and
     * dividends owed, over the shares out. While none are out, {@code invest.first-share-price}.
     *
     * @param kind       the policy kind
     * @param currencyId the currency's id
     * @return the price, never below 0, or empty when there is no currency by that id
     */
    OptionalDouble getSharePrice(PolicyKind kind, String currencyId);

    /**
     * A pool's share price over time, for charts. Points are taken every
     * {@code invest.history.interval} while the pool has shares out, and kept for
     * {@code invest.history.keep}.
     *
     * @param kind       the policy kind
     * @param currencyId the currency's id
     * @param since      the earliest point wanted
     * @return the points from then on, oldest first; empty when there is no currency by that id
     */
    List<SharePrice> getPriceHistory(PolicyKind kind, String currencyId, Instant since);

    /**
     * One player-run insurance company, open or closed.
     *
     * @param companyId its id, eight letters, as {@link Company#getId()} and
     *                  {@link InsurancePool#getCompanyId()} give it
     * @return the company, or null when there is none by that id
     */
    Company getCompany(String companyId);

    /**
     * Every player-run company that is open, or founding or closing; not those closed for good.
     *
     * @return the companies, oldest first
     */
    List<Company> getCompanies();

    /**
     * The company a player acts for: the one they last picked with {@code /bulwark company use},
     * else the oldest they own, else the oldest they are in.
     *
     * @param player a player
     * @return the company, or null when they are in none
     */
    Company getCompanyOf(UUID player);

    /**
     * A player's fixed-term bank deposits, paid back ones included.
     *
     * @param player whose deposits
     * @return their deposits, oldest first
     */
    List<Deposit> getDeposits(UUID player);

    /**
     * A player's bank loans, repaid and defaulted ones included.
     *
     * @param player who borrowed
     * @return their loans, oldest first
     */
    List<Loan> getLoans(UUID player);

    /**
     * The server events that run now, such as a plague or a boom, with when they end and what they
     * do to the numbers. Empty while {@code events.enabled} is off, as they have no effect then.
     *
     * @return the runs going on, oldest first
     */
    List<MarketEvent> getActiveEvents();

    /**
     * Every policy an account holds or held, ended ones included. The same as
     * {@code getPolicies(PolicyHolder.accountId(account))}.
     *
     * @param account the account id, such as {@code venture:3f2a9c}
     * @return the policies, oldest first
     * @since API version 2
     */
    List<PolicyInfo> getAccountPolicies(String account);

    /**
     * Every claim on the policies an account holds. The same as
     * {@code getClaims(PolicyHolder.accountId(account))}.
     *
     * @param account the account id
     * @return the claims, oldest first
     * @since API version 2
     */
    List<ClaimInfo> getAccountClaims(String account);

    /**
     * Which account a player acts for now, as they picked it with {@code /bulwark account use}, or
     * null when they act for themselves.
     *
     * @param player a player
     * @return the account id, or null
     * @since API version 2
     */
    String getActingAccount(UUID player);

    /**
     * The player-run company linked to an account of a {@link CompanyOwner}.
     *
     * @param account the account id
     * @return the company, open or closed, or null when none is linked to it
     * @since API version 2
     */
    Company getCompanyByAccount(String account);
}
