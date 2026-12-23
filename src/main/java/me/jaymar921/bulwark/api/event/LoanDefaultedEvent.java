package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.Loan;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A bank loan defaulted: {@code bank.loans.default-after} instalments were missed in a row. By now
 * what was owed has been taken from the player's deposits in that currency, oldest first, then from
 * their shares at the share price, and the rest written off against the fund. Each step is a
 * ledger note; a {@link PoolChangedEvent} follows for each. The player gets no new loans or
 * policies for {@code bank.loans.default-ban}, and the default counts in their risk rating.
 *
 * <p>Not cancellable: by now it is done. Called on a server thread: the main thread, or on Folia
 * the player's region or the global region.</p>
 */
public final class LoanDefaultedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Loan loan;
    private final double owed;
    private final double fromDeposits;
    private final double fromShares;
    private final double writtenOff;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param loan         the loan, as it is now
     * @param owed         what it owed when it defaulted
     * @param fromDeposits what was taken from the player's deposits
     * @param fromShares   what was taken from their shares
     * @param writtenOff   what the fund lost
     */
    public LoanDefaultedEvent(Loan loan, double owed, double fromDeposits, double fromShares, double writtenOff) {
        this.loan = loan;
        this.owed = owed;
        this.fromDeposits = fromDeposits;
        this.fromShares = fromShares;
        this.writtenOff = writtenOff;
    }

    /** @return the loan, as it is now, {@link me.jaymar921.bulwark.api.LoanState#DEFAULTED} */
    public Loan getLoan() {
        return loan;
    }

    /** @return what it owed when it defaulted: the total and late fees, less what was paid */
    public double getOwed() {
        return owed;
    }

    /** @return what was taken from the player's deposits */
    public double getFromDeposits() {
        return fromDeposits;
    }

    /** @return what was taken from the player's shares */
    public double getFromShares() {
        return fromShares;
    }

    /** @return what could not be collected and was written off against the fund */
    public double getWrittenOff() {
        return writtenOff;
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
