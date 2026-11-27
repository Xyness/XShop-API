package fr.xyness.XShop.API;

import java.util.List;
import java.util.UUID;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Called once a purchase or a sale has gone through: the money has moved and the trade is logged.
 *
 * <p>Asynchronous: it is called off the server threads, and the player may have left meanwhile,
 * which is why it carries their UUID and name rather than a {@code Player}.</p>
 */
public class ShopTransactionEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID playerId;
    private final String playerName;
    private final TradeType type;
    private final List<TradeLine> lines;

    /**
     * @param playerId   The player's UUID.
     * @param playerName The player's name.
     * @param type       Which way the trade went.
     * @param lines      What was traded, with the exact amounts.
     */
    public ShopTransactionEvent(UUID playerId, String playerName, TradeType type, List<TradeLine> lines) {
        super(true);
        this.playerId = playerId;
        this.playerName = playerName;
        this.type = type;
        this.lines = List.copyOf(lines);
    }

    /** @return The player's UUID. */
    public UUID getPlayerId() { return playerId; }

    /** @return The player's name. */
    public String getPlayerName() { return playerName; }

    /** @return Which way the trade went. */
    public TradeType getType() { return type; }

    /** @return What was traded, one line per product. */
    public List<TradeLine> getLines() { return lines; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }

    /** @return The handler list, as the server asks for it. */
    public static HandlerList getHandlerList() { return HANDLERS; }
}
