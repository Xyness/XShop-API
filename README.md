<p align="center">
  <img src="https://celestis.dev/banners/xshop.png" alt="XShop">
</p>

<p align="center">
  <b>The server shop, set up from your browser: buy and sell menus, prices that follow demand,<br>and an audit that finds the loops that print money before your players do.</b>
</p>

<p align="center">
  <a href="https://celestis.dev/plugins/xshop"><img src="https://img.shields.io/badge/version-1.0-d9a441?style=flat-square&labelColor=24292f" alt="Version 1.0"></a>
  <a href="https://jitpack.io/#Xyness/XShop-API"><img src="https://img.shields.io/badge/API-1.0.0-57606a?style=flat-square&labelColor=24292f" alt="API 1.0.0"></a>
  <img src="https://img.shields.io/badge/Paper-1.21.1%2B-57606a?style=flat-square&labelColor=24292f" alt="Paper 1.21.1+">
  <img src="https://img.shields.io/badge/Folia-supported-57606a?style=flat-square&labelColor=24292f" alt="Folia supported">
  <img src="https://img.shields.io/badge/Java-21%2B-57606a?style=flat-square&labelColor=24292f" alt="Java 21+">
  <a href="https://github.com/Xyness/XCore"><img src="https://img.shields.io/badge/requires-XCore%202.1-4fb3a0?style=flat-square&labelColor=24292f" alt="Requires XCore 2.1"></a>
</p>

<p align="center">
  <a href="https://celestis.dev/plugins/xshop"><b>XShop on celestis.dev</b></a>&nbsp;&nbsp;&middot;&nbsp;
  <a href="https://celestis.dev/plugins/xshop/wiki/getting-started">Documentation</a>&nbsp;&nbsp;&middot;&nbsp;
  <a href="#add-it-to-your-build">The API</a>&nbsp;&nbsp;&middot;&nbsp;
  <a href="https://discord.com/invite/6sRTGprM95">Discord</a>
</p>

<br>

A server shop is easy to open and hard to keep sound. Logs sold at 8 and planks bought back at 3 look fine line by line, until somebody notices that a log makes four planks. XShop reads your server's real recipes and tells you, with the route spelled out, wherever buying, crafting and selling back pays. It also refuses, on its own, to ever buy something back for more than it can be bought for.

The rest is what a shop should be: menus players understand, `/sell all` that never takes the sword somebody spent an evening enchanting, prices that can follow demand, stocks and limits that hold across a whole network, and every product editable from XCore's dashboard, in a grid that looks like the menu in game.

This repository holds the plugin's changelog and its public API. The plugin itself is on [celestis.dev](https://celestis.dev/plugins/xshop).

<br>

## What it does

| | |
|---|---|
| **Shops** | One file per shop in `plugins/XShop/shops/`, edited by hand, from the dashboard or with `/xshop add`. A product is an item of the game, one exact item captured from your hand (name, enchantments, data from any plugin), console commands, or a spawner |
| **Buying** | A quantity screen with the total live, "as many as I can afford and carry", quick clicks of your choice. What no longer fits goes to XCore's delivery: nothing paid for is lost |
| **Selling** | `/sell` opens a chest to drop items in, `/sell hand`, `/sell all`, `/worth`, and sell wands that empty a container with a click. Renamed, enchanted or plugin-made items are never swept up by mistake, and used tools sell for what they have left |
| **Prices** | Discounts and bonuses by permission, personal boosters, sales for everyone started by hand or by the clock, and dynamic prices that rise and fall with what players do, between bounds you set |
| **Stock and limits** | Fixed stock with restocks, stock filled by what players sell, limits per player per day, week or month, and a rotating shop whose daily offers are the same on every server |
| **Audit** | `/xshop audit` and its dashboard page: sell prices above buy prices, loops through crafting, smelting, stonecutting and smithing, products without a price, files with a YAML mistake |
| **Dashboard** | The shops as grids with the real item icons, every product in a table, every trade with its player and its item, the market's curves, the stocks, the events, the audit, and the history of every change with a button to bring a version back |
| **Imports** | From ShopGUI+, EconomyShopGUI or the `worth.yml` of Essentials, with a report of what could not be brought over |

It ships with eleven shops and 549 products, priced from about a hundred base prices through the game's recipes, which pass the audit as they come.

<br>

## Money that adds up

- A purchase takes the money first, then hands the items over; a sale takes the items first, then pays. Whatever fails in between gives back what was taken.
- Stock, limits and the place in a dynamic price are taken with statements the database itself refuses when there is not enough, so two players on two servers cannot both buy the last unit.
- Every amount is rounded the server's way: up for what a player pays, down for what a player receives.
- No sale ever pays more than the lowest price the same item can be bought for, discounts, bonuses and dynamic bounds included. Buying and selling back can never pay, whatever the order, the moment or the rank.
- Every trade is written to the log before the player is told it happened.

These are tested: a random walk of thousands of purchases, sales and waits, with every bonus at its maximum, never comes out ahead.

<br>

## Add it to your build

The API lets another plugin read XShop's prices and trade through it: a spawner plugin that pays what the shop pays, a sell wand of your own, a quest that buys for a player.

```gradle
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.Xyness:XShop-API:1.0.0'
}
```

<details>
<summary>Maven</summary>

<br>

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.Xyness</groupId>
        <artifactId>XShop-API</artifactId>
        <version>1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

</details>

> [!IMPORTANT]
> `compileOnly` only, never shaded. The classes come from XShop at runtime. Shading them gives you a different class with the same name, and a listener registered on it never fires.

XShop is a Paper plugin, so your plugin declares it to see those classes. In a `paper-plugin.yml`, under `dependencies.server`, with `join-classpath: true`:

```yaml
dependencies:
  server:
    XShop:
      load: BEFORE
      required: false
      join-classpath: true
```

In a `plugin.yml`, `depend: [XShop]` does the same. An XCore addon needs no declaration.

<br>

## Read a price

```java
if (XShopProvider.isRegistered()) {
    XShopAPI shop = XShopProvider.get();
    OptionalDouble worth = shop.getSellPrice(player, item, item.getAmount());
    worth.ifPresent(price -> player.sendMessage("Worth " + price));
}
```

| Method | Returns |
|---|---|
| `getShops()` | The ids of the shops of this server |
| `getProducts(shop)` / `getProduct(shop, product)` | Products: material, item handed over, lot size, base prices, currency, whether the price is dynamic |
| `findSellProduct(player, item)` | The product that buys an item back at the best price for that player |
| `getBuyPrice(player, item, amount)` | What the player would pay, at the cheapest product that sells the item |
| `getSellPrice(player, item, amount)` | What the player would be paid, at the best product that buys it |
| `getBuyPrice(player, shop, product, amount)` / `getSellPrice(...)` | The same for one product |

Prices depend on who asks (price groups, boosters), so they take the player; pass `null` for the price without anyone's own modifiers. A sale running for everyone, a rotating shop's discount and a dynamic price still count, as they would for any player. A used item is priced as a sale would price it: refused, at its share or at full price, as `selling.damaged-items` says. They answer from memory and may be called from any thread. A renamed or enchanted item only matches a product that names it exactly.

<br>

## Trade for a player

```java
XShopProvider.get().buy(player, "blocks", "stone", 64).thenAccept(result -> {
    if (result.success()) {
        // result.units(), result.total(), result.currency()
    }
});

XShopProvider.get().sellAll(player, chest.getInventory(), 1.5);   // what a wand would do
```

Both run exactly as a click in the menu: the player's limits and bonuses apply, the money is theirs, and everything is logged. Call them from the thread that owns the player (or the inventory, for `sellAll`); the future completes off the server threads. `TradeResult.Status` says why a trade did not go through: not enough money, no room, out of stock, limit reached, price moved, denied, busy, cancelled.

<br>

## Listen to trades

```java
@EventHandler
public void onTrade(ShopPreTransactionEvent event) {
    if (event.getType() == TradeType.SELL && inCombat(event.getPlayer())) {
        event.setCancelled(true);
    }
}

@EventHandler
public void onDone(ShopTransactionEvent event) {
    for (TradeLine line : event.getLines()) {
        quests.progress(event.getPlayerId(), line.product().material(), line.units());
    }
}
```

`ShopPreTransactionEvent` is fired on the player's thread before anything is taken, and can be cancelled. `ShopTransactionEvent` is fired asynchronously once the money has moved and the trade is logged, with the exact amounts; the player may have left by then, so it carries their UUID and name. A `/sell all` is one event with a line per product.

<br>

## Requirements

- Java 21+
- Paper 1.21.1+ or Folia
- XShop 1.0 and XCore 2.1 installed at runtime

## License

The API is free to use in any plugin, commercial ones included.

<p align="center">
  <sub>XShop is part of the XCore family, with <a href="https://celestis.dev/plugins/xbans">XBans</a>, <a href="https://celestis.dev/plugins/xlogin">XLogin</a>, <a href="https://celestis.dev/plugins/xauctionhouse">XAuctionHouse</a>, <a href="https://celestis.dev/plugins/xantilag">XAntiLag</a> and <a href="https://celestis.dev/plugins/xpass">XPass</a>, all built on <a href="https://github.com/Xyness/XCore">XCore</a>. Made by <a href="https://github.com/Xyness">Xyness</a>.</sub>
</p>
