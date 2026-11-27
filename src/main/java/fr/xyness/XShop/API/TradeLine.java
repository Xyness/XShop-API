package fr.xyness.XShop.API;

/**
 * One product of a trade. A purchase has one line; a {@code /sell all} has one per product sold.
 *
 * @param product  The product.
 * @param units    How many units.
 * @param total    The money for these units: an estimate in {@link ShopPreTransactionEvent}, the
 *                 exact amount in {@link ShopTransactionEvent}.
 */
public record TradeLine(ShopProduct product, long units, double total) {}
