# Bulwark & Co. API changelog

The public API only: `BulwarkAPI`, its data classes, the events and `CurrencyProvider`. The
plugin's own changes are in the plugin's changelog. From 1.0 the API only grows; see
`docs/developer-api-guide.md`, "Versions and compatibility".

## API version 2 (Bulwark & Co. 1.1)

Additive only: everything from version 1 works as before, old constructors included.

- Accounts of other plugins can hold policies. `PolicyHolder` names a player or an account, and
  `PolicyHolder.accountId(String)` gives the name-based id an account is filed under, so the
  methods that take a player's `UUID` answer for an account too. `PolicyInfo.getHolder()`,
  `ClaimInfo.getHolder()` and `ClaimPaidEvent.getHolder()` say who holds or is paid.
- `AccountProvider`, a service another plugin registers: `id()`, `owns`, `name`, `mayAct`,
  `accountsOf`, and `charge` and `pay`, which return a `CompletableFuture<CurrencyResult>` and
  must move money at most once per key. Bulwark asks again with the same key about a payment left
  PENDING, such as after a restart. Optional `losses(account, since)` with the data class
  `AccountLoss`: money taken from an account, filed as a claim on its business policy once per loss.
- `CompanyOwner`, a service another plugin registers to own Bulwark's companies: asked before each
  founding (`Answer.link(account)` or `Answer.refuse(message)`), asked whether a linked account is
  gone (`isGone`), told when a linked company closes. `Company.getOwnerAccount()` names the link;
  `CompanyBankruptEvent.Cause` gains `OWNER_GONE`.
- The event `PremiumChargedEvent`: a premium went through, first or renewal, with its holder,
  amount, currency and ledger entry.
- `BulwarkAPI.getAccountPolicies`, `getAccountClaims`, `getActingAccount` and `getCompanyByAccount`.

## API version 1 (Bulwark & Co. 1.0)

First release.

- `BulwarkAPI`, registered as a Bukkit service: policy files and tiers, a player's policies and
  claims, the review queue, premiums with the player's multiplier, and the currencies. Every
  method is safe from any thread.
- Data classes `ProductInfo`, `TierInfo`, `PolicyInfo`, `ClaimInfo`, and the enums `PolicyKind`,
  `PolicyStatus`, `ClaimStatus`.
- Events `PolicyPurchaseEvent` (cancellable), `PolicyPurchasedEvent`, `PolicyLapsedEvent`,
  `ClaimFiledEvent`, `ClaimDecidedEvent`, `ClaimPaidEvent`.
- `CurrencyProvider` and `CurrencyResult`, for a currency of another plugin.
- Insurance pools: `InsurancePool`, `BulwarkAPI.getPool` and `getPools`, and the events
  `PoolChangedEvent` (money into or out of a pool, with its cause) and `PoolShortEvent` (a payout
  bigger than its pool, with what was done about it).
- Shares in the insurance pools: the data classes `Holding` and `SharePrice`,
  `BulwarkAPI.getHoldings`, `getSharePrice` and `getPriceHistory`, and the events
  `SharesBoughtEvent` (cancellable, before the charge), `SharesSoldEvent` and
  `DividendPaidEvent`.
- Player-run companies: the data class `Company` and the enums `CompanyState` and `CompanyRole`,
  `BulwarkAPI.getCompany`, `getCompanies` and `getCompanyOf`, and the event
  `CompanyFoundedEvent` (cancellable, before the fee is charged). `InsurancePool`, `Holding`,
  `PoolChangedEvent`, `SharesBoughtEvent`, `SharesSoldEvent` and `DividendPaidEvent` gain
  `getCompanyId()`, `null` for the house's pools; `getPools()` lists the companies' pools too.
  Companies sell policies: `PolicyInfo` gains `getCompanyId()`, `getPremiumFactor()` and
  `getCoverFactor()`, and `PolicyPurchaseEvent` gains `getCompanyId()`, `null` for the house
  (the old constructors are kept). Bankruptcy: the event `CompanyBankruptEvent` (not cancellable,
  with its cause) and the state `CompanyState.WINDING_UP`, between `DISSOLVING` and `CLOSED`.
- Bank: `PoolChangedEvent.Cause` gains `DEPOSIT`, `DEPOSIT_RETURNED`, `LOAN` and `LOAN_REPAYMENT`, for
  the bank's fund. What a loan in default takes from deposits and shares leaves their pools as
  `DEPOSIT_RETURNED` and `SHARES_SOLD`, and comes into the fund as `LOAN_REPAYMENT`. The data
  classes `Deposit` and `Loan` with the enums `DepositState` and `LoanState`,
  `BulwarkAPI.getDeposits` and `getLoans`, and the events `LoanTakenEvent` (cancellable, before
  the money is paid out), `LoanDefaultedEvent` and `DepositMaturedEvent`.
- Server events: the data class `MarketEvent` (one run of an event from the `events/` folder,
  with its premium and payout factors per kind and its dividend, deposit and loan rate shifts),
  `BulwarkAPI.getActiveEvents`, and the events `MarketEventStartEvent` (cancellable, before
  anything changes) and `MarketEventEndEvent`.
