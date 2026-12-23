# Bulwark & Co.: Developer API Guide

For plugin developers who want to read a player's insurance from their own code, react to what
happens to policies, claims, the insurance pools and their shares, add a currency that policies can be priced in,
let your plugin's accounts (such as company treasuries) hold policies, or own Bulwark's companies.

Applies to **Bulwark & Co. 1.0** and newer, API version **1**; what API version **2** (Bulwark & Co. 1.1) added is
marked *(API 2)*.

---

## Contents

- [What you can do](#what-you-can-do)
- [Getting the API](#getting-the-api)
- [Method reference](#method-reference)
  - [Version](#version)
  - [Policy files](#policy-files)
  - [Policies](#policies)
  - [Claims](#claims)
  - [Prices](#prices)
  - [Currencies](#currencies)
  - [Insurance pools](#insurance-pools)
  - [Shares](#shares)
  - [Companies](#companies)
  - [Accounts (API 2)](#accounts-api-2)
  - [Bank](#bank)
  - [Server events](#server-events)
- [The data classes](#the-data-classes)
- [Events](#events)
- [Adding a currency](#adding-a-currency)
- [Accounts that hold policies (API 2)](#accounts-that-hold-policies-api-2)
- [Owning Bulwark's companies (API 2)](#owning-bulwarks-companies-api-2)
- [Return-value conventions](#return-value-conventions)
- [Threads and Folia](#threads-and-folia)
- [Versions and compatibility](#versions-and-compatibility)
- [Worked examples](#worked-examples)
- [Troubleshooting](#troubleshooting)

---

## What you can do

| You want to | Use |
|---|---|
| Know whether a player is insured, and by what | `BulwarkAPI` |
| Read a player's claims, or the review queue | `BulwarkAPI` |
| Show what a policy would cost a player | `BulwarkAPI.getPremium` |
| Stop a purchase (a region, a rank, a cooldown of your own) | cancel `PolicyPurchaseEvent` |
| Do something when a claim is filed, decided or paid | `ClaimFiledEvent`, `ClaimDecidedEvent`, `ClaimPaidEvent` |
| Do something when a policy is bought or lapses | `PolicyPurchasedEvent`, `PolicyLapsedEvent` |
| Let policies be priced in your plugin's currency | register a `CurrencyProvider` |
| Read how much money the insurance pools hold, and how healthy they are | `BulwarkAPI.getPool`, `getPools` |
| Follow money into and out of the pools, or warn staff when one is short | `PoolChangedEvent`, `PoolShortEvent` |
| Read a player's shares, a pool's share price and its history | `BulwarkAPI.getHoldings`, `getSharePrice`, `getPriceHistory` |
| Stop a share purchase, or follow sales and dividends | cancel `SharesBoughtEvent`; `SharesSoldEvent`, `DividendPaidEvent` |
| Read player-run companies, their members and their pools | `BulwarkAPI.getCompany`, `getCompanies`, `getCompanyOf`; `InsurancePool.getCompanyId()` |
| Know which company insures a player, and on what terms | `PolicyInfo.getCompanyId()`, `getPremiumFactor()`, `getCoverFactor()` |
| Stop a company being founded (a name rule, a rank, a cost of your own) | cancel `CompanyFoundedEvent` |
| Know when a company goes bankrupt or is closed by an admin | `CompanyBankruptEvent`; `CompanyState.WINDING_UP`, then `CLOSED` |
| Read a player's bank deposits and loans | `BulwarkAPI.getDeposits`, `getLoans` |
| Stop a loan (a rank, a region, a credit check of your own), or follow defaults and maturities | cancel `LoanTakenEvent`; `LoanDefaultedEvent`, `DepositMaturedEvent` |
| Read the server events that run now, such as a plague, and what they do to prices | `BulwarkAPI.getActiveEvents` |
| Stop a server event from starting, or react when one starts or ends | cancel `MarketEventStartEvent`; `MarketEventEndEvent` |
| Let your plugin's accounts, such as company treasuries, hold policies *(API 2)* | register an `AccountProvider` |
| Book each premium and payout of an account as an expense or income *(API 2)* | `PremiumChargedEvent`, `ClaimPaidEvent.getHolder()` |
| Own Bulwark's insurance companies from your own plugin *(API 2)* | register a `CompanyOwner` |

The API reads; it does not act. There is no call to buy a policy, file a claim or move money for a
player: those go through Bulwark's own menus, commands and listeners, which keep the ledger
consistent. Everything a player does there is visible to you through the events.

---

## Getting the API

### 1. Declare the soft dependency

In your own `plugin.yml`:

```yaml
softdepend: [BulwarkAndCo]
```

`softdepend`, not `depend`, so your plugin still loads on a server without Bulwark. The soft
dependency makes Bulwark enable before you, so the service is there by the time your `onEnable`
runs.

### 2. Compile against it

The API is a small jar of its own, `bulwark-api`, from the `Bulwark-and-Co-API` repository. Build
it there with `mvn install`, then depend on it with `provided` scope:

```xml
<dependency>
    <groupId>me.jaymar921</groupId>
    <artifactId>bulwark-api</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

Gradle:

```groovy
compileOnly 'me.jaymar921:bulwark-api:1.0.0'
```

**Never shade it into your jar.** Bulwark's own jar carries these classes, and the server must
load exactly one copy of them. A shaded copy makes `getRegistration(BulwarkAPI.class)` return
null and your event handlers never fire, because your classes and Bulwark's are then different
classes that share a name.

The API needs Java 8 and spigot-api 1.16.5 or newer, and nothing else.

### 3. Fetch the service

```java
import me.jaymar921.bulwark.api.BulwarkAPI;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class YourPlugin extends JavaPlugin {

    private BulwarkAPI bulwark;   // null: Bulwark is not installed

    @Override
    public void onEnable() {
        if (getServer().getPluginManager().getPlugin("BulwarkAndCo") == null) {
            getLogger().info("Bulwark & Co. is not installed; insurance features are off.");
            return;
        }
        RegisteredServiceProvider<BulwarkAPI> found =
                getServer().getServicesManager().getRegistration(BulwarkAPI.class);
        bulwark = found == null ? null : found.getProvider();
    }
}
```

Check for the plugin before you touch any `me.jaymar921.bulwark.api` class. When Bulwark is
missing those classes do not exist, so the first line that names one throws
`NoClassDefFoundError`. The same holds for listeners: keep your Bulwark event handlers in a class
of their own, and register it only after the check.

```java
if (bulwark != null) {
    getServer().getPluginManager().registerEvents(new InsuranceListener(), this);
}
```

Fetch the service again rather than keeping it across a reload of Bulwark: after
`/reload` or a plugin manager reload the old object belongs to a disabled plugin. Bulwark takes
the service away when it disables.

---

## Method reference

All methods are on `me.jaymar921.bulwark.api.BulwarkAPI`. Every one of them is safe from any
thread.

### Version

| Method | Returns | Notes |
|---|---|---|
| `getApiVersion()` | `int` | `1`. Rises when the API grows; see [Versions](#versions-and-compatibility). |
| `getPluginVersion()` | `String` | The running Bulwark version, such as `1.0.0`. |

### Policy files

A *policy file* (a *product*) is one file under `plugins/BulwarkAndCo/policies/`, such as
`death.yml`: one kind of policy players can buy, with its tiers. Policies and events name it by
its file name without `.yml`.

| Method | Returns | Notes |
|---|---|---|
| `getProducts()` | `List<ProductInfo>` | Every file that loaded, for sale or not. |
| `getProduct(String productId)` | `ProductInfo` | One file, or `null`. |

### Policies

| Method | Returns | Notes |
|---|---|---|
| `getPolicies(UUID player)` | `List<PolicyInfo>` | Every policy the player holds or held, ended ones included, oldest first. |
| `getPolicy(String policyId)` | `PolicyInfo` | One policy, or `null`. |
| `getHeldPolicy(UUID player, String productId)` | `PolicyInfo` | The one from that file that is being bought, active or in grace, or `null`. A player holds at most one per file. |
| `hasLivePolicy(UUID player, PolicyKind kind)` | `boolean` | Whether they hold an `ACTIVE` or `GRACE` policy of that kind. |

`hasLivePolicy` answers "is this player insured against this", not "would a claim now be paid":
waiting periods, excluded causes, cooldowns and claim limits still apply when a claim is filed.

### Claims

| Method | Returns | Notes |
|---|---|---|
| `getClaims(UUID player)` | `List<ClaimInfo>` | Every claim the player filed, oldest first. |
| `getClaim(String claimId)` | `ClaimInfo` | One claim, or `null`. |
| `getReviewQueue()` | `List<ClaimInfo>` | Claims waiting for an agent or admin, oldest first. |

### Prices

| Method | Returns | Notes |
|---|---|---|
| `getPremium(UUID player, String productId, String tierId)` | `OptionalDouble` | What the player would pay per billing period now, rounded as the currency charges. Empty when the file or tier does not exist, or its currency is missing. |
| `getPremiumMultiplier(UUID player)` | `double` | What their premiums are multiplied by, from their claims history and jobs. `1` when nothing changes their price. |

### Currencies

| Method | Returns | Notes |
|---|---|---|
| `getCurrencies()` | `List<String>` | Ids of the currencies that work now, such as `xp`, `vault`, `kumandra`, and those of other plugins. |
| `getDefaultCurrency()` | `String` | The currency files use when they do not name one (`currency.default` in `config.yml`). |
| `formatAmount(String currencyId, double amount)` | `String` | An amount as players read it, such as `250 XP`, or `null` for an unknown currency. |

Use `formatAmount` rather than formatting money yourself. Server owners set the formats, and an
amount shown as `250.0` next to Bulwark's own `250 XP` looks like a bug in your plugin.

### Insurance pools

| Method | Returns | Notes |
|---|---|---|
| `getPool(PolicyKind kind, String currencyId)` | `InsurancePool` | The pool for one kind in one currency, or `null` for an unknown currency. A pool nothing went into yet reads as its starting balance with no exposure. |
| `getPools()` | `List<InsurancePool>` | Every pool that has anything: money in the ledger, a running policy, a policy file of its kind and currency, or a claim waiting for it. The house's first, then each company's; by kind, then currency. |

There is one pool per policy kind and currency: premiums and admin top-ups fill it, claim payouts,
refunds and admin withdrawals empty it. A pool is a figure Bulwark keeps from its ledger, not an
economy account, so you cannot pay into it; admins use `/bulwark pool topup`. The figures are the
same whether `pool.enabled` is on or off; that setting only decides whether payouts wait for them.

Player-run companies have pools of their own, one per kind in the company's currency.
`getPool` returns the house's; a company's are in `getPools()`, with
`InsurancePool.getCompanyId()` set. Their ledger id is the house's with `@` and the company id
after it, such as `death:vault@bcdfghjk`.

### Shares

| Method | Returns | Notes |
|---|---|---|
| `getHoldings(UUID player)` | `List<Holding>` | Every pool the player has or had shares in, by kind, then currency. A pool they sold out of is still listed, with 0 shares, so their profit stays visible. |
| `getSharePrice(PolicyKind kind, String currencyId)` | `OptionalDouble` | What one share is worth now; empty for an unknown currency. |
| `getPriceHistory(PolicyKind kind, String currencyId, Instant since)` | `List<SharePrice>` | The pool's price points from `since` on, oldest first. One per `invest.history.interval` while the pool has shares out, kept for `invest.history.keep`. Empty for an unknown currency. |

A share is worth the pool's money, less payouts under way and dividends not paid yet, divided by
the shares out; `invest.first-share-price` while none are out. Premiums lift it, payouts and
refunds lower it. Buying, selling and admin top-ups and withdrawals do not move it: the house
holds shares too, for what the pool held before the first investor and for what admins put in.
The prices read the same whether `invest.enabled` is on or off.

`getSharePrice` and `getPriceHistory` read the house's pools. A holding in a company's pool has
`Holding.getCompanyId()` set, and its price is in `Holding.getSharePrice()`.

### Companies

| Method | Returns | Notes |
|---|---|---|
| `getCompany(String companyId)` | `Company` | One company, open or closed, or `null` for an unknown id. |
| `getCompanies()` | `List<Company>` | Every company that is founding, open or closing; not those closed for good. Oldest first. |
| `getCompanyOf(UUID player)` | `Company` | The company a player acts for: the one they last picked with `/bulwark company use`, else the oldest they own, else the oldest they are in. `null` when they are in none. |

A company's id is eight letters and never changes; its name can. Bulwark never lets colour codes
into a name, but show it as plain text all the same. A company's money is in its pools, not in the
`Company` value: read them with `getPools()`.

Companies sell policies built from the server's policy files. Such a policy is in `getPolicies` and
`getHeldPolicy` like any other, with `PolicyInfo.getCompanyId()` set; its premiums go to the
company's pool and its claims are paid from it. A player holds one policy per file, whoever sold it.

### Accounts *(API 2)*

| Method | Returns | Notes |
|---|---|---|
| `getAccountPolicies(String account)` | `List<PolicyInfo>` | Every policy an account holds or held. The same as `getPolicies(PolicyHolder.accountId(account))`. |
| `getAccountClaims(String account)` | `List<ClaimInfo>` | Every claim on an account's policies. |
| `getActingAccount(UUID player)` | `String` | The account a player acts for now, picked with `/bulwark account use`, or `null`. |
| `getCompanyByAccount(String account)` | `Company` | The company linked to an account of a `CompanyOwner`, open or closed, or `null`. |

An account is filed under a name-based `UUID`, `PolicyHolder.accountId(account)`, so every method
that takes a player's `UUID` (`getPolicies`, `getHeldPolicy`, `hasLivePolicy`, `getClaims`,
`getPremium`) also answers for an account. `PolicyInfo.getHolder()` and `ClaimInfo.getHolder()` say
whether it is a player or an account.

### Bank

| Method | Returns | Notes |
|---|---|---|
| `getDeposits(UUID player)` | `List<Deposit>` | Every fixed-term deposit of the player, paid back ones included. Oldest first. |
| `getLoans(UUID player)` | `List<Loan>` | Every loan of the player, repaid and defaulted ones included. Oldest first. |

The bank is the house's: deposits go into, and loans come out of, the house pool of `bank.fund` in
`bank.currency`. Money owed to depositors is not the pool's own: it does not count in the share
price or in what an admin may withdraw. Money lent out counts nowhere until it is paid back. A
`PoolChangedEvent` follows each step, with the causes `DEPOSIT`, `DEPOSIT_RETURNED`, `LOAN` and
`LOAN_REPAYMENT` (what a default takes from deposits and shares included).

### Server events

| Method | Returns | Notes |
|---|---|---|
| `getActiveEvents()` | `List<MarketEvent>` | The server events that run now, oldest first, with when they end and what they do to the numbers. Empty while `events.enabled` is off, as they have no effect then. |

Server events come from the plugin's `events/` folder (a plague, a raid season, a storm, a boom, or
an admin's own). While they run, premiums and payouts are multiplied by every running event's
factor for that kind, and their dividend, deposit and loan rate shifts add up. The prices the API
gives, such as `getPremium`, already include them. Premiums already billed, claims already decided,
deposits already opened and loans already taken keep their numbers. The API cannot start or stop an
event; admins do that with `/bulwark event`, or chance does.

---

## The data classes

The methods return plain values: final classes with getters, copied when you call. They do not
change afterwards, and holding one does not keep anything alive. Call again for a fresh view.

**`ProductInfo`** — a policy file: `getId()`, `getDisplayName()` (colours already translated),
`getKind()`, `getCurrency()` (the default resolved; `null` when the file names a currency that is
not registered), `isForSale()`, `getBillingPeriod()`, `getGracePeriod()`, `getTiers()`,
`getTier(String)`.

**`TierInfo`** — `getId()`, `getName()`, `getPremium()` (the base, before a player's
multiplier), `getCoverageCap()`, `getPayoutPercent()` (0 to 100), `getDeductible()`,
`getWaitingPeriod()`.

**`PolicyInfo`** — `getId()`, `getPlayer()`, `getProduct()`, `getTier()`, `getStatus()`,
`getCreated()`, `getPaidUntil()` (when the next premium is due; `null` before the first),
`getCurrency()` and `getPremium()` (of the last premium paid), `getCompanyId()` (the player-run
company that sold it, `null` for the house), `getPremiumFactor()` (what that company multiplies
the server's premium by, 1 for the house) and `getCoverFactor()` (the share of the tier's coverage
cap it pays, at most 1). A company's terms are fixed when the policy is sold. `getHolder()`
*(API 2)* is who holds it: a player, or an account; for an account, `getPlayer()` is the id the
account is filed under.

**`PolicyHolder`** *(API 2)* — who holds a policy: `getType()` (`PLAYER` or `ACCOUNT`),
`isAccount()`, `getUniqueId()` (the player's id, or the account's name-based id),
`getAccount()` (`null` for a player) and `getName()` (may be `null`). `PolicyHolder.accountId(String)`
gives the id an account is filed under.

**`ClaimInfo`** — `getId()`, `getPlayer()`, `getPolicyId()`, `getCause()`, `getLoss()`,
`getStatus()`, `getDenial()`, `isRestore()`, `getAmount()`, `getCurrency()`, `isPending()`,
`getReviewer()`, `getNote()`, `getCreated()`, `getUpdated()`.

**`InsurancePool`** — `getKind()`, `getCurrency()`, `getBalance()` (below zero when the house
covered payouts the pool could not), `getExposure()` (the coverage caps of its active and grace
policies), `getReserveRatio()` (balance over exposure, `Double.POSITIVE_INFINITY` with no exposure),
`getOutgoing()` (payouts started, outcome not known yet), `getWaitingPayouts()` and
`getWaitingOwed()` (approved claims waiting for the pool, and what they are owed).

**`Holding`** — `getPlayer()`, `getKind()`, `getCurrency()`, `getShares()`, `getSharePrice()`,
`getValue()` (shares times price, before the exit fee), `getPaid()` (all purchases),
`getSold()` (what sales paid, after the exit fee), `getDividends()` (paid), `getOwedDividends()`
(not paid yet, such as while the player is offline in XP), `getLastPurchase()` (the lock-up runs
from it; `null` when never) and `getProfit()` (value, sales and dividends, less what was paid).

**`SharePrice`** — `getTime()`, `getPrice()`, `getSharesOut()` (the house's shares included).

**`Deposit`** — `getId()`, `getPlayer()`, `getKind()` and `getCurrency()` (the house pool it is in,
`bank.fund` in `bank.currency`), `getAmount()`, `getRate()` (yearly, percent, fixed at opening),
`getTerm()`, `getState()`, `getCreated()`, `getMaturity()`, `getWorth()` (the fixed payout once
closing, otherwise what it would pay if taken out now, early penalty included), `isEarly()`,
`getSeized()` and `getSeizedBy()` (what a loan in default took from it, and that loan's id).

**`Loan`** — `getId()`, `getPlayer()`, `getKind()`, `getCurrency()`, `getPrincipal()`, `getRate()`,
`getTerm()`, `getPeriod()` (how often an instalment is due), `getTotal()` (principal and the
interest for the whole term, added when it is taken), `getFees()` (late fees so far), `getPaid()`
(what a default took included), `getLeft()` (for a loan in default: what was written off),
`getDue()` (behind now, 0 when up to date), `getInstalment()`, `getMissed()` (in a row),
`getState()`, `getCreated()`, `getNextDue()` (`null` once it no longer runs) and `getDefaulted()`.

**`MarketEvent`** — one run of a server event, as it was when read: `getId()` (the file name
without `.yml`), `getDisplayName()` (with `&` colour codes), `getStarted()`, `getEnds()` (real time,
counting also while the server is off), `getEnded()` (`null` while it runs), `isRunning()`,
`getStartedBy()` (a player's name, `console` or `chance`), `getStoppedBy()` (a player's name,
`console`, or `file` when its file was turned off or deleted; `null` when its time ran out or it
runs), `getPremiumFactor(PolicyKind)` and `getPayoutFactor(PolicyKind)` (1 for no change),
`getDividendShift()`, `getDepositRateShift()` and `getLoanRateShift()` (percent points).

**`Company`** — `getId()`, `getName()`, `getOwner()`, `getState()`, `getCurrency()` (its pools'
currency), `isTakingInvestors()`, `getMembers()` (every member and their role, the owner
included), `getRole(UUID)` (`null` for a non-member) and `getFounded()`.

`InsurancePool`, `Holding`, `PoolChangedEvent`, `SharesBoughtEvent`, `SharesSoldEvent` and
`DividendPaidEvent` have `getCompanyId()`: the company whose pool it is, or `null` for the house's.

The enums:

| Enum | Values |
|---|---|
| `PolicyKind` | `DEATH`, `PROPERTY`, `PET`, `BUSINESS`, `CROP`, `FISHING` |
| `PolicyStatus` | `PENDING` (first premium being paid), `ACTIVE`, `GRACE` (a premium is late), `LAPSED`, `CANCELLED`; `isLive()` is true for `ACTIVE` and `GRACE` |
| `ClaimStatus` | `FILED` (waits for review), `APPROVED` (payout under way, or waiting for its insurance pool to have the money), `DENIED`, `PAID` |
| `CompanyState` | `FOUNDING` (its fee is being paid), `ACTIVE`, `DISSOLVING` (its owner closed it and what is left is being paid out), `WINDING_UP` (bankrupt or closed by an admin, see `CompanyBankruptEvent`), `CLOSED` |
| `CompanyRole` | `OWNER`, `MANAGER`, `AGENT` |
| `DepositState` | `OPENING` (the player's money is on its way in), `ACTIVE` (earning interest), `CLOSING` (matured or taken out, payout fixed and on its way), `CLOSED` |
| `LoanState` | `OPENING` (the money is on its way to the player), `ACTIVE`, `REPAID`, `DEFAULTED` |

Later versions may add values to `PolicyKind`, and new denial reasons. Write a `default` branch
for them in every `switch`.

Claim denials are strings, so new ones do not break you: `NOT_ACTIVE`, `WAITING_PERIOD`,
`COOLDOWN`, `EXCLUDED_CAUSE`, `NOTHING_TO_PAY`, `NO_TERMS`, `CLAIM_LIMIT`, and `REVIEWER` when a
person denied it (`getNote()` then says why). Causes are strings too: Bukkit's damage causes in
lower case with dashes (`lava`, `entity-attack`, `fall`) for deaths and pets; for property and
shops what exploded (`tnt`, `creeper`, `end-crystal`, `block-explosion` for a bed or anchor) or
`fire`; `theft` and `grief` for shops; and `bad-season` for crops and fishing.

---

## Events

All are ordinary Bukkit events in `me.jaymar921.bulwark.api.event`. Only `PolicyPurchaseEvent`, `SharesBoughtEvent`,
`CompanyFoundedEvent`, `LoanTakenEvent` and `MarketEventStartEvent` can be cancelled; the others report what already happened.

| Event | When | Thread |
|---|---|---|
| `PolicyPurchaseEvent` | A player is about to buy, from the shop menu or `/bulwark buy`. Nothing charged yet. Cancellable. `getCompanyId()` is the company selling it, `null` for the house. | the player's |
| `PolicyPurchasedEvent` | The first premium was paid and the policy runs. | the player's, or global |
| `PolicyLapsedEvent` | A premium stayed unpaid past the grace period and the policy ended. | global |
| `PremiumChargedEvent` *(API 2)* | A premium went through: the first of a policy just bought (`isFirst()`), or a renewal. `getHolder()` (a player or an account), `getAmount()`, `getCurrency()`, `getPayment()`. Once per payment. | the player's, or global |
| `ClaimFiledEvent` | A claim was filed: approved, denied, or queued for review (`isPending()`). | the player's, or global |
| `ClaimDecidedEvent` | An agent or admin decided a queued claim. | the reviewer's, or global |
| `ClaimPaidEvent` | A claim was settled: paid, or its items given back. Once per claim. `getHolder()` *(API 2)* says who was paid: a player or an account. | the player's, or global |
| `PoolChangedEvent` | A payment that moved a pool was settled: a premium, refund, payout (or one part of it), top-up or withdrawal. `getCause()`, `getChange()`, `getBalance()`. | the player's, or global |
| `PoolShortEvent` | A payout was bigger than its pool. `getMode()` says what was done: paid anyway, paid in part, or queued. | global |
| `SharesBoughtEvent` | A player is about to buy shares, from the fund menu or `/bulwark invest buy`. Every rule checked, nothing charged yet. Cancellable. | the player's |
| `SharesSoldEvent` | A player's sale was paid. `getShares()`, `getValue()` (before the exit fee), `getPaid()`. | the player's, or global |
| `DividendPaidEvent` | A holder was paid their dividend for a period. Once per holder and period; for a holder offline in a currency that needs them online, when they join. | the player's, or global |
| `CompanyFoundedEvent` | A player is about to found a company with `/bulwark company create`. Name, count, capital and funds checked, nothing charged yet. Cancellable. `getOwner()`, `getName()`, `getCurrency()`, `getCapital()`. | the player's |
| `CompanyBankruptEvent` | A company is being wound up: it went bankrupt, or an admin closed it with `/bulwark company forceclose`. Not cancellable. `getCompanyId()`, `getName()`, `getOwner()`, `getCause()` (`UNPAID_CLAIM`, `LOW_RATIO`, `ADMIN`, and *(API 2)* `OWNER_GONE` when the `CompanyOwner` reports its linked account gone), `isHouseTakesOver()`, `getClaims()` and `getPolicies()` (how many were open). Its claims are then paid in proportion (no `ClaimPaidEvent` for them), its policies end or move to the house, its shareholders share the rest; each payment that moves a pool is a `PoolChangedEvent`. Then its state is `CLOSED`. | global |
| `LoanTakenEvent` | A player is about to borrow, from the bank menu or `/bulwark bank borrow`. Limit, ban, what the fund can spare and its reserve ratio checked, nothing paid yet. Cancellable; Bulwark then tells the player nothing. `getPlayer()`, `getKind()`, `getCurrency()`, `getAmount()`, `getTotal()` (what they will owe). | the player's |
| `LoanDefaultedEvent` | A loan defaulted after `bank.loans.default-after` missed instalments in a row, and has been collected: `getOwed()` = `getFromDeposits()` + `getFromShares()` + `getWrittenOff()`. `getLoan()` as it is now. Not cancellable. | the player's, or global |
| `DepositMaturedEvent` | A deposit was paid back: at maturity, or after the player took it out early (`isEarly()`). `getDeposit()`, `getPaid()`, `getPaymentId()`. | the player's, or global |
| `MarketEventStartEvent` | A server event is about to start, by chance or by `/bulwark event start`. Nothing has changed yet: no announcement, no news, no effect. Cancellable; Bulwark then tells players nothing (an admin who ran the command is told another plugin stopped it), and a chance start is not tried again until the next roll. `getEvent()` with its end time and effects. | global |
| `MarketEventEndEvent` | A server event ended: its time ran out, an admin stopped it, or its file was turned off or deleted. Its effects are gone already. `getEvent()`, `isEarly()`. One whose time ran out while the server was off ends soon after the server starts. Not cancellable. | global |

"The player's" thread is the main thread on Spigot and Paper, and the player's region thread on
Folia. "Global" is the main thread, or Folia's global region thread, used when the player is
offline or nothing ties the work to a place.

### The order of things

A purchase:

```
PolicyPurchaseEvent   (cancel here to stop it; you tell the player why)
  ...the premium is charged...
PolicyPurchasedEvent  (only if the charge went through)
```

A claim the rules decide at once (the default):

```
ClaimFiledEvent       isApproved() true, or getDenial() says why not
ClaimPaidEvent        a moment later, once the payout went through
```

A claim on a policy reviewed by agents or admins:

```
ClaimFiledEvent       isPending() true; getAmount() is what it would pay
ClaimDecidedEvent     isApproved(), getReviewer(), getReason()
ClaimPaidEvent        if it was approved
```

A payout that cannot go through yet (the currency is down, or needs the player online) is retried
on Bulwark's billing timer and when the player joins, so `ClaimPaidEvent` may come minutes or
hours after the claim was approved. It still comes once.

When you cancel `PolicyPurchaseEvent`, Bulwark sends the player nothing, so the message is yours
to send. Cheap checks (the file and tier exist, the player does not already hold one, the
currency works) run before the event, so you only see purchases that would otherwise go ahead.

Cancelling a policy has no event in API version 1.

A claim whose pool is short, under `pool.when-short: queue`:

```
ClaimFiledEvent       isApproved() true; getStatus() stays APPROVED
PoolShortEvent        getMode() QUEUE, getPaying() 0; once, when it starts to wait
  ...a premium or an admin top-up comes in...
PoolChangedEvent      getCause() PREMIUM or TOP_UP
PoolChangedEvent      getCause() PAYOUT, once the claim's payout went through
ClaimPaidEvent
```

Under `partial` each part paid gives a `PoolChangedEvent` with cause `PAYOUT`, and
`ClaimPaidEvent` comes once, with the last part. Under `pay-anyway` (the default) the claim is paid
at once, and `PoolShortEvent` tells you the pool went below zero for it.

A share purchase:

```
SharesBoughtEvent     (cancel here to stop it; you tell the player why)
  ...the money is charged; the shares are credited at the price then...
PoolChangedEvent      getCause() SHARES_BOUGHT (only if the charge went through)
```

A period ends with a profit (on Bulwark's billing timer, the first tick after the period's end):

```
DividendPaidEvent     once per holder with a part worth paying
PoolChangedEvent      getCause() DIVIDEND, with each payment
```

A server event:

```
MarketEventStartEvent (cancel here to stop it)
  ...it runs: announced, in the news, prices change...
MarketEventEndEvent   at its end time, or isEarly() when stopped
```

A period with a loss pays nothing and fires nothing. A sale gives `SharesSoldEvent` and a
`PoolChangedEvent` with cause `SHARES_SOLD`.

---

## Adding a currency

Implement `me.jaymar921.bulwark.api.CurrencyProvider` and register it as a Bukkit service while
your plugin enables:

```java
getServer().getServicesManager().register(CurrencyProvider.class, new GemCurrency(this), this,
        ServicePriority.Normal);
```

Bulwark picks it up at once and drops it when your plugin disables; you do not need to wait for
Bulwark or depend on it beyond the soft dependency. Server owners then use its id in a policy file
(`currency: gems`) or as `currency.default` in `config.yml`.

The contract, in short (the javadoc has the full text):

- **`id()`**: 1 to 64 lower case letters, digits, `-` and `_`, always the same. The built-in
  `xp`, `vault` and `kumandra` come first; a second currency with a taken id is refused with a
  warning in the log.
- **`withdraw` and `deposit` move all of it or nothing**, and say how it went with a
  `CurrencyResult`. Expected problems are results, not exceptions: `INSUFFICIENT_FUNDS`,
  `PLAYER_OFFLINE`, `NO_ACCOUNT`, `INVALID_AMOUNT`, `UNAVAILABLE`, `REFUSED`.
- **`ERROR` means "I don't know whether the money moved".** Bulwark then leaves the payment
  pending for an admin to check, rather than charging or paying twice. Return it only when that
  is really the case. A method that throws counts as `ERROR`.
- **Every call has a reason**, written for a player, such as
  `Bulwark & Co. premium: Death cover (Basic)`. Store or show it if your currency keeps a history.
- **`supportsOffline()` false** means Bulwark only charges and pays the player while they are
  online, and waits for them to join otherwise.
- **Threads:** `id`, `displayName`, `format`, `isAvailable` and `supportsOffline` may be called
  from any thread, so keep them quick and free of main-thread Bukkit calls. `balance`, `has`,
  `withdraw` and `deposit` are called on the main thread, or on Folia on the player's thread when
  they are online and the global thread when they are not, so two players can be served at once.

A complete example is in [Worked examples](#a-currency-of-your-own).

## Accounts that hold policies (API 2)

A plugin that keeps money of its own, such as company treasuries, can let those accounts hold
policies. Their premiums are taken from the account and their claims paid back to it, through your
code; no player's wallet is touched. Implement `me.jaymar921.bulwark.api.AccountProvider` and
register it while your plugin enables:

```java
getServer().getServicesManager().register(AccountProvider.class, new TreasuryAccounts(this), this,
        ServicePriority.Normal);
```

Account ids are `<id()>:<your own id>`, such as `venture:3f2a9c`; Bulwark asks the provider whose
`id()` starts the account id. Players pick an account with `/bulwark account use <account>` when
`mayAct` says they may; from then on the policy shop, `/bulwark buy` and `cancel`, and the business,
property and claims commands work on the account. Server owners choose which policy types an
account may buy (`accounts.policy-types`, business and property by default).

The contract, in short (the javadoc has the full text):

- **`charge` and `pay` return a `CompletableFuture<CurrencyResult>`**, so your own ledger may be
  asynchronous. Bulwark writes the payment as PENDING, calls you, and settles it when the future
  completes. It never waits on the future from a server thread.
- **They must happen at most once per key.** The key starts `bulwark:` and is the same every time
  Bulwark asks about the same payment. When a future fails, never completes before a restart, or
  completes with `ERROR`, Bulwark asks again later with the same key. Answer a key you already
  moved with `success()` and move nothing.
- **`ERROR` means "I don't know whether the money moved"**; any other failure means nothing moved.
  A missing provider, or one that throws, is treated as nothing moved (`UNAVAILABLE`) or unknown
  (`ERROR`) and logged.
- **The currency is Bulwark's.** `charge` and `pay` get the id of the currency of the policy file,
  such as `vault`. Refuse one you cannot book with `REFUSED`.
- **`losses(account, since)`** is optional: money taken from the account by something other than
  you, such as a theft from a treasury. Bulwark files a claim for each on the account's business
  policy, once per `AccountLoss.getId()`, as long as `accounts.treasury-claims` is on.
- **Threads:** every method may be called from any thread; keep `owns`, `name`, `mayAct` and
  `accountsOf` quick and free of main-thread calls.

To book premiums as an expense and payouts as income, either do it in `charge` and `pay`, which see
every movement once per key, or listen to `PremiumChargedEvent` and `ClaimPaidEvent` and check
`getHolder().isAccount()`.

```java
public final class TreasuryAccounts implements AccountProvider {
    @Override public String id() { return "myfirms"; }
    @Override public boolean owns(String account) { return firms.exists(strip(account)); }
    @Override public String name(String account) { return firms.name(strip(account)); }
    @Override public boolean mayAct(UUID player, String account) { return firms.isManager(strip(account), player); }
    @Override public List<String> accountsOf(UUID player) { return firms.managedBy(player).map(id -> "myfirms:" + id).collect(toList()); }

    @Override
    public CompletableFuture<CurrencyResult> charge(String account, String currency, double amount, String reason, String key) {
        if (!"vault".equals(currency)) return CompletableFuture.completedFuture(CurrencyResult.failed(Failure.REFUSED));
        // Your ledger moves the money and books it as an expense, once per key.
        return firms.expense(strip(account), amount, "insurance", reason, key)
                .thenApply(done -> done ? CurrencyResult.success() : CurrencyResult.failed(Failure.INSUFFICIENT_FUNDS));
    }

    @Override
    public CompletableFuture<CurrencyResult> pay(String account, String currency, double amount, String reason, String key) {
        return firms.income(strip(account), amount, "insurance-claims", reason, key)
                .thenApply(done -> CurrencyResult.success());
    }
}
```

---

## Owning Bulwark's companies (API 2)

A plugin that runs companies of every kind can own Bulwark's player-run insurance companies, so an
insurance company is one of its companies. Register a `me.jaymar921.bulwark.api.CompanyOwner`; only
the registration with the highest priority is used, and only while `companies.owner.enabled` is on.

- **`founding(founder, name)`** is asked before anything is charged. Answer `Answer.link(account)`
  with the account the new company belongs to (it must belong to a registered `AccountProvider`),
  or `Answer.refuse(message)`. A `null` answer or an exception counts as a refusal.
- A **linked** company takes its founding capital from the account (the founder pays only the fee),
  pays withdrawals and what is left when it is dissolved back to the account, and takes no
  investors in Bulwark: your plugin runs its shares and dividends. `Company.getOwnerAccount()`
  names the link.
- With `companies.owner.sweep.enabled` on, part of each linked company's spare money moves from its
  pools to the account every `companies.owner.sweep.every`, through `AccountProvider.pay`.
- **`isGone(account)`** is asked now and then: answer true only when the account is gone for good,
  such as a company that was wound up. Bulwark then winds the insurance company up by its own
  bankruptcy rules (claims first, then refunds), with `CompanyBankruptEvent` cause `OWNER_GONE`.
- **`closed(companyId, account, bankrupt)`** tells you when a linked company closed.

Companies founded before an owner was registered stay as they are.

---

## Return-value conventions

- **A lookup by id returns `null`** when there is nothing by that id: `getProduct`, `getPolicy`,
  `getHeldPolicy`, `getClaim`, `formatAmount`, and `ProductInfo.getTier`.
- **Lists are never `null`.** An empty list means there is nothing. They are unmodifiable copies:
  `add` or `clear` throws `UnsupportedOperationException`, and they do not follow later changes.
- **`getPremium` returns an empty `OptionalDouble`** when no price can be given. A free tier gives
  `0`, which is not empty.
- **A null `UUID` or `PolicyKind` throws `NullPointerException`.** A null id string returns `null`
  (or empty), like an unknown id.
- **Amounts are in the currency's units.** XP amounts are whole levels or points; `getPremium`
  rounds the way the currency charges, so it matches what the player is charged.
- **Times are `java.time.Instant`, lengths are `java.time.Duration`.**

---

## Threads and Folia

**Every `BulwarkAPI` method is safe from any thread**: the main thread, an async task, or any
region on Folia. Bulwark keeps its records in concurrent maps, and none of these methods calls a
currency's balance, moves money or touches the world. You can call it from a scoreboard updater,
a database task or a web request handler without hopping threads.

**Events arrive on server threads, never async.** On Folia they come on the thread that owns the
player (or reviewer), or the global region thread. Inside a handler you may touch that player
directly. To touch another entity or a block elsewhere, schedule onto its region, as you would
for any Folia event.

**Data is held in memory and written now and then** (`storage.autosave-interval` in `config.yml`, and on
shutdown). What the API returns is always the live state, whether or not it is on disk yet.

---

## Versions and compatibility

From 1.0 the API only grows. Nothing released is renamed, removed or given a different signature;
what has to go is deprecated and keeps working.

`getApiVersion()` rises whenever the API grows: a method, an event or a data class is added. It
stays the same when only the plugin changed. So, to use something added later than the version
you compiled against, check first:

```java
if (bulwark.getApiVersion() >= 2) {
    // a method added in API version 2
}
```

| API version | Bulwark & Co. | Added |
|---|---|---|
| 1 | 1.0 | Everything in this guide not marked *(API 2)*. |
| 2 | 1.1 | `PolicyHolder`, `AccountProvider`, `AccountLoss`, `CompanyOwner`; `PremiumChargedEvent`; `getHolder()` on `PolicyInfo`, `ClaimInfo` and `ClaimPaidEvent`; `Company.getOwnerAccount()`; `getAccountPolicies`, `getAccountClaims`, `getActingAccount`, `getCompanyByAccount`; `CompanyBankruptEvent.Cause.OWNER_GONE`. |

Values may be added to `PolicyKind`, to `CurrencyResult.Failure`, and to the strings for denials
and causes in any version. Handle ones you do not know.

---

## Worked examples

### Is this player insured?

```java
import me.jaymar921.bulwark.api.PolicyKind;

if (bulwark != null && !bulwark.hasLivePolicy(player.getUniqueId(), PolicyKind.DEATH)) {
    player.sendMessage("You are entering the arena without death cover. /bulwark shop");
}
```

### Listing a player's cover

```java
for (PolicyInfo policy : bulwark.getPolicies(player.getUniqueId())) {
    if (!policy.getStatus().isLive()) continue;
    ProductInfo product = bulwark.getProduct(policy.getProduct());
    String name = product == null ? policy.getProduct() : product.getDisplayName();
    String next = policy.getPaidUntil() == null ? "-" : policy.getPaidUntil().toString();
    player.sendMessage(name + " (" + policy.getTier() + "), " + policy.getStatus() + ", next bill " + next);
}
```

### Quoting a price

```java
ProductInfo death = bulwark.getProduct("death");
if (death != null && death.isForSale()) {
    for (TierInfo tier : death.getTiers()) {
        OptionalDouble premium = bulwark.getPremium(player.getUniqueId(), "death", tier.getId());
        if (!premium.isPresent()) continue;
        player.sendMessage(tier.getName() + ": "
                + bulwark.formatAmount(death.getCurrency(), premium.getAsDouble()));
    }
}
```

### Stopping purchases in a region

```java
public final class InsuranceListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onPurchase(PolicyPurchaseEvent event) {
        Player player = Bukkit.getPlayer(event.getPlayer());
        if (player != null && inWarZone(player.getLocation())) {
            event.setCancelled(true);
            player.sendMessage("No insurer will cover you here.");
        }
    }
}
```

The event comes on the player's own thread, so reading their location is safe on Folia too.

### Who insures a player

```java
PolicyInfo policy = bulwark.getHeldPolicy(player.getUniqueId(), "death");
if (policy != null) {
    String insurer = "the house";
    if (policy.getCompanyId() != null) {
        Company company = bulwark.getCompany(policy.getCompanyId());
        insurer = company == null ? policy.getCompanyId() : company.getName();
    }
    ProductInfo product = bulwark.getProduct(policy.getProduct());
    TierInfo tier = product == null ? null : product.getTier(policy.getTier());
    double cap = tier == null ? 0 : tier.getCoverageCap() * policy.getCoverFactor();
    player.sendMessage("Insured by " + insurer + ", up to " + cap + " a claim.");
}
```

A company's policy pays from the company's pools, so `getPools()` with its `getCompanyId()` shows
how much it can pay. `PolicyPurchaseEvent.getCompanyId()` names the seller before the charge, so
a listener can refuse purchases from some companies.

### Rewarding a paid claim

```java
@EventHandler
public void onPaid(ClaimPaidEvent event) {
    if (event.isRestore()) return;   // items given back, no money
    getLogger().info(event.getPlayer() + " was paid "
            + bulwark.formatAmount(event.getCurrency(), event.getAmount())
            + " for claim " + event.getClaimId());
}
```

### Warning staff when a pool runs short

```java
@EventHandler
public void onShort(PoolShortEvent event) {
    InsurancePool pool = bulwark.getPool(event.getKind(), event.getCurrency());
    String owed = bulwark.formatAmount(event.getCurrency(), event.getOwed());
    staffChat("The " + event.getKind() + " pool is short: claim " + event.getClaimId() + " is owed " + owed
            + ", the pool holds " + bulwark.formatAmount(event.getCurrency(), pool.getBalance()));
}
```

### Charting a pool's share price

```java
Instant weekAgo = Instant.now().minus(Duration.ofDays(7));
for (SharePrice point : bulwark.getPriceHistory(PolicyKind.DEATH, "vault", weekAgo)) {
    chart.add(point.getTime(), point.getPrice());
}
OptionalDouble now = bulwark.getSharePrice(PolicyKind.DEATH, "vault");
```

### Capping investments by rank

```java
@EventHandler(ignoreCancelled = true)
public void onBuy(SharesBoughtEvent event) {
    Player player = Bukkit.getPlayer(event.getPlayer());
    if (player != null && !player.hasPermission("myserver.investor")) {
        event.setCancelled(true);
        player.sendMessage("Only investors can buy shares.");
    }
}
```

### Letting only some players found companies

```java
@EventHandler(ignoreCancelled = true)
public void onFound(CompanyFoundedEvent event) {
    Player player = Bukkit.getPlayer(event.getOwner());
    if (player != null && !player.hasPermission("myserver.founder")) {
        event.setCancelled(true);
        player.sendMessage("Ask staff for a business licence first.");
    }
}
```

The fee is charged after the event, so a cancelled founding costs nothing.

### A company's money

```java
Company company = bulwark.getCompanyOf(player.getUniqueId());
if (company != null) {
    for (InsurancePool pool : bulwark.getPools()) {
        if (!company.getId().equals(pool.getCompanyId())) continue;
        player.sendMessage(pool.getKind() + ": "
                + bulwark.formatAmount(pool.getCurrency(), pool.getBalance()));
    }
}
```

### Lending only to known players

```java
@EventHandler(ignoreCancelled = true)
public void onLoan(LoanTakenEvent event) {
    Player player = Bukkit.getPlayer(event.getPlayer());
    if (player != null && player.getStatistic(Statistic.PLAY_ONE_MINUTE) < 20 * 60 * 60 * 10) {
        event.setCancelled(true);
        player.sendMessage("The bank lends only to players with ten hours on the server.");
    }
}
```

### What a player owes the bank

```java
double owed = 0;
for (Loan loan : bulwark.getLoans(player.getUniqueId())) {
    if (loan.getState() == LoanState.ACTIVE) owed += loan.getLeft();
}
```

### No plague in the spawn town's first week

```java
@EventHandler(ignoreCancelled = true)
public void onEventStart(MarketEventStartEvent event) {
    if (event.getEvent().getId().equals("plague") && serverAgeDays() < 7) {
        event.setCancelled(true);
    }
}
```

### Telling a Discord channel about server events

```java
@EventHandler
public void onEventEnd(MarketEventEndEvent event) {
    MarketEvent run = event.getEvent();
    String name = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', run.getDisplayName()));
    discord.send(event.isEarly() ? name + " was called off by " + run.getStoppedBy() : name + " is over.");
}
```

### Is life cover dearer right now?

```java
double factor = 1;
for (MarketEvent run : bulwark.getActiveEvents()) factor *= run.getPremiumFactor(PolicyKind.DEATH);
if (factor > 1) player.sendMessage("Life cover costs " + Math.round((factor - 1) * 100) + "% more right now.");
```

### Watching the review queue

```java
@EventHandler
public void onFiled(ClaimFiledEvent event) {
    if (event.isPending()) {
        discord.post("Claim " + event.getClaimId() + " waits for review ("
                + bulwark.getReviewQueue().size() + " in the queue)");
    }
}
```

Post from an async task, not from the handler: the handler runs on a server thread.

### A currency of your own

```java
public final class GemCurrency implements CurrencyProvider {

    private final GemsPlugin gems;

    public GemCurrency(GemsPlugin gems) {
        this.gems = gems;
    }

    @Override public String id() { return "gems"; }
    @Override public String displayName() { return "Gems"; }
    @Override public String format(double amount) { return (long) amount + " gems"; }
    @Override public boolean isAvailable() { return gems.isEnabled(); }
    @Override public boolean supportsOffline() { return true; }

    @Override
    public OptionalDouble balance(UUID player) {
        Long held = gems.wallet(player);
        return held == null ? OptionalDouble.empty() : OptionalDouble.of(held);
    }

    @Override
    public boolean has(UUID player, double amount) {
        Long held = gems.wallet(player);
        return held != null && held >= amount;
    }

    @Override
    public CurrencyResult withdraw(UUID player, double amount, String reason) {
        if (amount <= 0 || amount != Math.floor(amount)) {
            return CurrencyResult.failed(CurrencyResult.Failure.INVALID_AMOUNT);
        }
        Long held = gems.wallet(player);
        if (held == null) return CurrencyResult.failed(CurrencyResult.Failure.NO_ACCOUNT);
        if (held < amount) return CurrencyResult.failed(CurrencyResult.Failure.INSUFFICIENT_FUNDS);
        gems.setWallet(player, held - (long) amount, reason);
        return CurrencyResult.success();
    }

    @Override
    public CurrencyResult deposit(UUID player, double amount, String reason) {
        if (amount <= 0 || amount != Math.floor(amount)) {
            return CurrencyResult.failed(CurrencyResult.Failure.INVALID_AMOUNT);
        }
        Long held = gems.wallet(player);
        if (held == null) return CurrencyResult.failed(CurrencyResult.Failure.NO_ACCOUNT);
        gems.setWallet(player, held + (long) amount, reason);
        return CurrencyResult.success();
    }
}
```

On Folia, `withdraw` and `deposit` for two players can run at the same time, so `wallet` and
`setWallet` have to be safe for that (a `ConcurrentHashMap`, or a lock per player).

---

## Troubleshooting

**`getRegistration(BulwarkAPI.class)` returns null.**
Bulwark is not installed, failed to enable (its log says why: usually an unreadable file under
`data/`), or your jar has its own copy of the API classes. Check that the API dependency is
`provided` / `compileOnly` and that no `me/jaymar921/bulwark/api/` folder is inside your jar.

**`NoClassDefFoundError: me/jaymar921/bulwark/api/...` when Bulwark is absent.**
A class of yours that names a Bulwark type was loaded. Move Bulwark code into classes you only
touch after checking `getPlugin("BulwarkAndCo") != null`, listeners included.

**My event handler never runs.**
The same shading problem as above, or the listener was registered before the check and threw. Also
note that `PolicyPurchasedEvent` only follows a purchase whose charge went through, and
`ClaimDecidedEvent` only follows claims that were queued for review.

**My currency does not show in `/bulwark currency`.**
Its `id()` breaks the rules or is taken (the log says which), or `isAvailable()` returns false. It
must be registered as `CurrencyProvider.class`, not as your own class.

**A payment in my currency shows as stuck in `/bulwark ledger`.**
Your `withdraw` or `deposit` returned `ERROR` or threw. Bulwark cannot know whether the money
moved, so an admin settles it with `/bulwark ledger resolve <id> committed|failed`. Return a
specific failure whenever you know the money did not move.

**The premium in `getPremium` differs from the tier's premium.**
That is the player's multiplier, from their claims history and jobs: `getPremiumMultiplier`. The
tier's own `getPremium()` is the base price before it.
