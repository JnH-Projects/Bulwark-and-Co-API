# Bulwark & Co. API changelog

The public API only: `BulwarkAPI`, its data classes, the events and `CurrencyProvider`. The
plugin's own changes are in the plugin's changelog. From 1.0 the API only grows; see
`docs/developer-api-guide.md`, "Versions and compatibility".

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
