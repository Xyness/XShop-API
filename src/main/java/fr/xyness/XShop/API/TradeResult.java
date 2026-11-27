package fr.xyness.XShop.API;

/**
 * How a trade asked through the API ended.
 *
 * @param status   What happened.
 * @param units    How many units were traded; zero unless the status is {@link Status#SUCCESS}.
 * @param total    The money that moved, in {@code currency}: paid by the player for a purchase,
 *                 received for a sale. For a sale across several currencies, the first one's.
 * @param currency The currency's id; an empty string when nothing was traded.
 */
public record TradeResult(Status status, long units, double total, String currency) {

    /** What happened to a trade. */
    public enum Status {
        /** It went through, for {@code units} units. */
        SUCCESS,
        /** There was nothing to trade: no such product, nothing the shop buys in the inventory. */
        NOTHING,
        /** The player cannot pay. */
        NOT_ENOUGH_MONEY,
        /** The player's inventory has no room, or their balance is at its cap. */
        NO_ROOM,
        /** The shop does not hold enough, or its stock cannot take more. */
        OUT_OF_STOCK,
        /** The player's limit for the period does not allow it. */
        LIMIT_REACHED,
        /** The price changed between the quote and the trade. */
        PRICE_MOVED,
        /** The player may not trade this product: permission, world, rank, playtime. */
        DENIED,
        /** The player already has a trade under way. */
        BUSY,
        /** A plugin cancelled the {@link ShopPreTransactionEvent}. */
        CANCELLED,
        /** The trade could not be completed; nothing was taken. */
        FAILED
    }

    /** @return Whether the trade went through. */
    public boolean success() {
        return status == Status.SUCCESS;
    }
}
