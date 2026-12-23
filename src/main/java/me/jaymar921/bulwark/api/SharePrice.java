package me.jaymar921.bulwark.api;

import java.time.Instant;
import java.util.Objects;

/**
 * One point of a pool's share price history. Bulwark takes one per pool with shares out every
 * {@code invest.history.interval} and keeps them for {@code invest.history.keep}. A plain value.
 */
public final class SharePrice {

    private final Instant time;
    private final double price;
    private final double sharesOut;

    /**
     * Made by Bulwark; there is no need to make one.
     *
     * @param time      when the point was taken
     * @param price     what one share was worth then
     * @param sharesOut the shares out then, the house's included
     */
    public SharePrice(Instant time, double price, double sharesOut) {
        this.time = Objects.requireNonNull(time, "time");
        this.price = price;
        this.sharesOut = sharesOut;
    }

    /** @return when the point was taken */
    public Instant getTime() {
        return time;
    }

    /** @return what one share was worth then */
    public double getPrice() {
        return price;
    }

    /** @return the shares out then, the house's own included */
    public double getSharesOut() {
        return sharesOut;
    }

    @Override
    public String toString() {
        return "SharePrice{" + time + " " + price + "}";
    }
}
