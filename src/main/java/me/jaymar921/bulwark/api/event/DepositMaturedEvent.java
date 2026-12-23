package me.jaymar921.bulwark.api.event;

import me.jaymar921.bulwark.api.Deposit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * A bank deposit was paid back to its player: at maturity with all its interest, or, when
 * {@link #isEarly()}, after they took it out early, less the early penalty. The money has moved;
 * a {@link PoolChangedEvent} with cause {@link PoolChangedEvent.Cause#DEPOSIT_RETURNED} comes with it.
 *
 * <p>Not cancellable. Called on a server thread: the main thread, or on Folia the player's region
 * or the global region.</p>
 */
public final class DepositMaturedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Deposit deposit;
    private final double paid;
    private final String paymentId;

    /**
     * Called by Bulwark; there is no need to make one.
     *
     * @param deposit   the deposit, as it is now, {@link me.jaymar921.bulwark.api.DepositState#CLOSED}
     * @param paid      what reached the player
     * @param paymentId the id of the payment in the ledger
     */
    public DepositMaturedEvent(Deposit deposit, double paid, String paymentId) {
        this.deposit = deposit;
        this.paid = paid;
        this.paymentId = paymentId;
    }

    /** @return the deposit, as it is now */
    public Deposit getDeposit() {
        return deposit;
    }

    /** @return whether the player took it out before maturity */
    public boolean isEarly() {
        return deposit.isEarly();
    }

    /** @return what reached the player: what they put in and the interest, less what a loan in default took */
    public double getPaid() {
        return paid;
    }

    /** @return the id of the payment in the ledger, as {@code /bulwark ledger} shows it */
    public String getPaymentId() {
        return paymentId;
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
