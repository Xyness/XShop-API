package fr.xyness.XShop.API;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Called before a purchase or a sale, when nothing has been taken yet. Cancel it to stop the trade.
 *
 * <p>Called on the player's thread. The totals are estimates, worked out at the click from the
 * prices of that moment: the exact amounts are in {@link ShopTransactionEvent}.</p>
 */
public class ShopPreTransactionEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final TradeType type;
    private final List<TradeLine> lines;
    private boolean cancelled;

    /**
     * @param player The player.
     * @param type   Which way the trade goes.
     * @param lines  What is traded.
     */
    public ShopPreTransactionEvent(Player player, TradeType type, List<TradeLine> lines) {
        this.player = player;
        this.type = type;
        this.lines = List.copyOf(lines);
    }

    /** @return The player trading. */
    public Player getPlayer() { return player; }

    /** @return Which way the trade goes. */
    public TradeType getType() { return type; }

    /** @return What is traded, one line per product. */
    public List<TradeLine> getLines() { return lines; }

    @Override
    public boolean isCancelled() { return cancelled; }

    @Override
    public void setCancelled(boolean cancel) { this.cancelled = cancel; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }

    /** @return The handler list, as the server asks for it. */
    public static HandlerList getHandlerList() { return HANDLERS; }
}
