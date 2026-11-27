package fr.xyness.XShop.API;

/**
 * Gives access to the {@link XShopAPI} of the running XShop plugin.
 *
 * <pre>{@code
 * if (XShopProvider.isRegistered()) {
 *     XShopAPI shop = XShopProvider.get();
 *     OptionalDouble worth = shop.getSellPrice(player, item, item.getAmount());
 * }
 * }</pre>
 *
 * <p>The API is registered while XShop is enabled. A plugin that uses it declares XShop among its
 * dependencies ({@code join-classpath: true} in a {@code paper-plugin.yml}) and does not shade
 * these classes: the one copy that counts is in XShop's own jar.</p>
 */
public final class XShopProvider {

    private static volatile XShopAPI api;

    private XShopProvider() {}

    /**
     * @return The API.
     * @throws IllegalStateException When XShop is not enabled.
     */
    public static XShopAPI get() {
        XShopAPI current = api;
        if (current == null) {
            throw new IllegalStateException("XShop API is not loaded yet!");
        }
        return current;
    }

    /**
     * @return Whether XShop is enabled and its API can be used.
     */
    public static boolean isRegistered() {
        return api != null;
    }

    /**
     * Called by XShop when it starts. Not for other plugins.
     *
     * @param instance The API.
     */
    public static void register(XShopAPI instance) {
        api = instance;
    }

    /** Called by XShop when it stops. Not for other plugins. */
    public static void unregister() {
        api = null;
    }
}
