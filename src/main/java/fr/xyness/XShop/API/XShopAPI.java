package fr.xyness.XShop.API;

import java.util.Collection;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * What other plugins can ask of XShop: what an item is worth, and to buy or sell on a player's behalf.
 *
 * <p>Obtain it with {@link XShopProvider#get()}.</p>
 *
 * <p>The price methods answer from memory and may be called from any thread. Prices depend on who
 * asks — price groups, boosters — so they take the player; pass {@code null} for the price without
 * a player's own modifiers (a sale running for everyone, a rotating shop's discount and a dynamic
 * price still count). The trade methods must be called from the player's thread (the
 * main thread on Paper); they answer with a future that completes off the server threads.</p>
 */
public interface XShopAPI {

    /**
     * @return The ids of the shops of this server.
     */
    Collection<String> getShops();

    /**
     * @param shop A shop's id.
     * @return That shop's products; empty when there is no such shop.
     */
    Collection<ShopProduct> getProducts(String shop);

    /**
     * @param shop    A shop's id.
     * @param product A product's id in that shop.
     * @return The product, if there is one.
     */
    Optional<ShopProduct> getProduct(String shop, String product);

    /**
     * Finds the product that buys an item back at the best price for a player.
     *
     * <p>A renamed, enchanted or otherwise particular item only matches a product that names it
     * exactly; it is never taken for the plain item of the same material.</p>
     *
     * @param player The player, or {@code null} to compare prices without a player's own modifiers.
     * @param item   The item.
     * @return The product, if the shop buys this item from that player.
     */
    Optional<ShopProduct> findSellProduct(Player player, ItemStack item);

    /**
     * What a player would pay for units of an item, at the cheapest of the products selling it.
     *
     * @param player The player, or {@code null} for the price without a player's own modifiers (price groups, boosters); a sale running for everyone, a rotating shop's discount and a dynamic price still count.
     * @param item   The item.
     * @param amount How many units.
     * @return The price, empty when no shop sells the item to that player.
     */
    OptionalDouble getBuyPrice(Player player, ItemStack item, int amount);

    /**
     * What a player would be paid for units of an item, at the best of the products buying it.
     *
     * @param player The player, or {@code null} for the price without a player's own modifiers (price groups, boosters); a sale running for everyone, a rotating shop's discount and a dynamic price still count.
     * @param item   The item.
     * @param amount How many units.
     * @return The price, empty when no shop buys the item from that player.
     */
    OptionalDouble getSellPrice(Player player, ItemStack item, int amount);

    /**
     * What a player would pay for units of a product.
     *
     * @param player  The player, or {@code null} for the price without a player's own modifiers (price groups, boosters); a sale running for everyone, a rotating shop's discount and a dynamic price still count.
     * @param shop    The shop's id.
     * @param product The product's id.
     * @param amount  How many units.
     * @return The price, empty when the product does not exist or is not for sale.
     */
    OptionalDouble getBuyPrice(Player player, String shop, String product, int amount);

    /**
     * What a player would be paid for units of a product.
     *
     * @param player  The player, or {@code null} for the price without a player's own modifiers (price groups, boosters); a sale running for everyone, a rotating shop's discount and a dynamic price still count.
     * @param shop    The shop's id.
     * @param product The product's id.
     * @param amount  How many units.
     * @return The price, empty when the product does not exist or is not bought back.
     */
    OptionalDouble getSellPrice(Player player, String shop, String product, int amount);

    /**
     * Buys units of a product for a player, as a click in the menu would: the money is taken, the
     * items are given, what does not fit goes to XCore's delivery.
     *
     * @param player  The player. Call from their thread.
     * @param shop    The shop's id.
     * @param product The product's id.
     * @param amount  How many units.
     * @return How it ended.
     */
    CompletableFuture<TradeResult> buy(Player player, String shop, String product, int amount);

    /**
     * Sells everything the shop buys out of an inventory, for a player, as {@code /sell all} does
     * with their own: the player's limits and bonuses apply and the money goes to them.
     *
     * @param player     The player. Call from the thread that owns the inventory.
     * @param inventory  The inventory to sell from: the player's, or a container's.
     * @param multiplier A multiplier on top of the player's own bonuses, as a sell wand has; 1 for none.
     * @return How it ended; the total is that of the first currency when several were paid.
     */
    CompletableFuture<TradeResult> sellAll(Player player, Inventory inventory, double multiplier);
}
