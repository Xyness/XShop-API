package fr.xyness.XShop.API;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * A product of a shop, as other plugins see it.
 *
 * @param shop     The shop's id.
 * @param id       The product's id in its shop.
 * @param material The material traded, or the icon of a product that is not an item.
 * @param item     One unit of what is handed over; {@code null} for a product that runs commands.
 * @param amount   How many units a lot holds: the prices below are for that many.
 * @param buy      The base price of a lot; negative when the product is not for sale.
 * @param sell     What a lot is bought back for; negative when it is not.
 * @param currency The currency's id.
 * @param dynamic  Whether the price moves with what players buy and sell.
 */
public record ShopProduct(String shop, String id, Material material, ItemStack item, int amount,
                          double buy, double sell, String currency, boolean dynamic) {

    /** @return {@code shop.id}, the product's name across the network. */
    public String key() {
        return shop + "." + id;
    }
}
