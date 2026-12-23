package me.jaymar921.bulwark.api;

import java.util.UUID;

/**
 * Another plugin that owns Bulwark's player-run insurance companies, such as one that runs companies
 * of every kind. While one is registered, each new Bulwark company is linked to an account of
 * that plugin: founding, shares, investors and dividends are the other plugin's business, and Bulwark
 * keeps the pools, policies, claims and solvency.
 *
 * <p>Register it as a Bukkit service while your plugin enables:</p>
 *
 * <pre>{@code
 * getServer().getServicesManager().register(CompanyOwner.class, new LinkedFirms(), this, ServicePriority.Normal);
 * }</pre>
 *
 * <p>Only the registration with the highest priority is used. The account it names must belong to a
 * registered {@link AccountProvider}, which then receives the linked company's profit
 * ({@code companies.owner.sweep}) and is asked whether the account still exists.</p>
 *
 * <p><b>Threads.</b> {@link #founding} is called on the founder's thread; the others on any
 * thread. Keep them quick.</p>
 *
 * @since API version 2
 */
public interface CompanyOwner {

    /**
     * A player wants to found a Bulwark company. Nothing is charged yet.
     *
     * @param founder who founds it
     * @param name    its name, as they typed it
     * @return {@link Answer#link(String)} with the account it belongs to, or {@link Answer#refuse(String)}
     */
    Answer founding(UUID founder, String name);

    /**
     * Whether a linked account is gone for good, such as a company that was wound up. Bulwark then
     * winds the Bulwark company up by its own bankruptcy rules: claims first, then refunds. Answer
     * false while you cannot tell, such as while loading.
     *
     * @param account the linked account
     * @return true only when it is known to be gone
     */
    boolean isGone(String account);

    /**
     * A linked Bulwark company closed: dissolved by its owner, or wound up.
     *
     * @param companyId the Bulwark company's id
     * @param account   the account it was linked to
     * @param bankrupt  whether it was wound up rather than dissolved
     */
    default void closed(String companyId, String account, boolean bankrupt) {
    }

    /** What {@link #founding} decided. */
    final class Answer {

        private final String account;
        private final String message;

        private Answer(String account, String message) {
            this.account = account;
            this.message = message;
        }

        /**
         * The company may be founded and belongs to this account.
         *
         * @param account an account id a registered {@link AccountProvider} owns
         * @return the answer
         */
        public static Answer link(String account) {
            if (account == null || account.isEmpty()) throw new IllegalArgumentException("account");
            return new Answer(account, null);
        }

        /**
         * The company may not be founded.
         *
         * @param message what to tell the founder, with {@code &} colour codes, or null for Bulwark's own text
         * @return the answer
         */
        public static Answer refuse(String message) {
            return new Answer(null, message);
        }

        /** @return whether founding may go on */
        public boolean isAllowed() {
            return account != null;
        }

        /** @return the account to link to, or null when refused */
        public String getAccount() {
            return account;
        }

        /** @return what to tell the founder when refused, or null */
        public String getMessage() {
            return message;
        }
    }
}
