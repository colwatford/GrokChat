# Bulls & Bears: Game Rules

**Status: DRAFT.** This is a proposal for Colin and Harvey to decide on. Nothing here is agreed yet.
**Once agreed, the code will be checked against this document.** Where the code and these rules differ, the difference is listed in section 6 (open questions) or section 7 (known code gaps).

## 1. Introduction

The rules have changed several times, so this document collects them in one place so they can be decided and finalised.

It draws on three sources:

- **The server code as it plays today.** This is BoardGame_up and BoardGameCommon on the `campaignStart` branch.
- **The game data.** This is `stockgame/imports/` in GrokChat, which is the true source of card data.
- **Harvey's intended rules.** These come from the **Rules** tab of `induction/game spreadsheet/Trader Board Game Spreadsheet.xlsx`, plus notes on the Playtests tab and `README.md`. The spreadsheet's Event, Influence and Stocks sheets are not used for card data. The card sources are `Stock_Dad` and `Influence_2_Dad ` (that name has a trailing space).

Each rule below says what the server does today. Where Harvey's rules differ, the difference is shown in a line starting **"Harvey's rules:"**. Setup in section 2.1 follows Harvey's setup wording. What the current game does differently is listed under **Differences from the current game**.

Code locations are listed in the [Appendix](#appendix-code-references) as [A1], [A2] and so on, so the rules themselves stay easy to read.

StakeHolder events are for campaign 2. They are kept out of the core rules and described briefly in section 8.

---

## 2. Core rules as the server plays them today

### 2.1 Setup

The printed setup spread is [docs/setup-spread.html](setup-spread.html), with a PDF at [docs/setup-spread.pdf](setup-spread.pdf) and a preview at [docs/setup-spread.png](setup-spread.png). The left page is the table laid out for a 4-trader first game. The right page has these steps, the starting-money box, and the season-length table.

Harvey's setup text is used verbatim, with two typo fixes: "faced down" is written "face down" in step 2 and in step 5. Step 4 is left without a final full stop, as in the source text.

1. Place the Stock Market Board in the middle and place the Sector Markers on the 'Base Price' of each sector.
2. Shuffle each Event Card deck separately and lay the decks face down.
3. Shuffle the Stock Card deck and deal out 1 high risk, 1 medium risk and 2 low risk stock cards face-up to each trader. If an excess stock card is revealed, replace it back into the bottom of the deck.
4. Lay the remaining Stock Card deck face down and turn over the top 3 Stock Cards to create the Stockbroker
5. Shuffle the Influence Cards and give each trader 2 influence cards face down.
6. Lay the remaining Influence Card deck face down.
7. Give each trader a corrupt tracker and counter. All traders place the corrupt counter on stage 0.
8. Give each trader tokens. 1st Game: £15m each, Bullish Game: £10m each, Bearish Game: £5m each.

**Starting money.** 1st game: £15m. Bullish game: £10m. Bearish game: £5m.

**Recommended Length of the Trading Season.** A quarter is one round.

| Traders | Up to 30 mins | Up to an hour | Up to 2 hours |
|---|---|---|---|
| 2 Traders | 4 Quarters | 8 Quarters | — |
| 3 Traders | 3 Quarters | 6 Quarters | — |
| 4 Traders | — | 4 Quarters | 8 Quarters |
| 5 Traders | — | 5 Quarters | 10 Quarters |
| 6–8 Traders | 6–8 Quarters. Larger games last the same number of quarters as there are players. | | |

The digital game still seats players and chooses decks as follows. These points are not part of Harvey's setup steps.

- **Players.** A default match has 4 players: the human (id 100, "Colin") plus 3 AI players. A skirmish uses the human plus the chosen opponents. [A1]
- **Seating order.** The players are shuffled into a random order. Then the starting player, set to id 100, is moved to the front. So in practice the human always sits first and goes first in round 1, and only the AI seats are shuffled. [A2]
- **Sectors.** Every sector starts at the **Base** level (level 4). There are 7 sectors: Finance, Technology, Energy, Medicine, Retail, Real Estate and Mining. [A3]
- **Decks.** The stock, influence and event decks are chosen by deck id. Id 1 is the standard deck, and id 0 means "no deck". If a requested deck id doesn't exist, the game falls back to deck 1. [A4]

#### Differences from the current game

Checked against BoardGame_up on `campaignStart`.

- **Starting stocks.** The server deals 2 high-risk, 2 medium-risk and 1 low-risk stock, 5 cards in all (`qtyStartingHighRiskStocks = 2`, `qtyStartingMediumRiskStocks = 2`, `qtyStartingLowRiskStocks = 1`). Harvey's step 3 deals 1 high, 1 medium and 2 low, 4 cards in all. [A5]
- **Stockbroker.** The server turns over 5 stock cards (`numberStockOnOffer = 5`). Harvey's step 4 turns over 3. [A8]
- **Starting cash.** Each player is created with the rules cash of 10, and the opening deal adds that amount again, so each player starts with **20**. There is no first-game, Bullish or Bearish cash. Harvey's step 8 gives £15m, £10m or £5m. [A6]
- **Corruption.** Setup step 7 gives each trader a corrupt tracker with the counter on stage 0. The server has `corruptionEnabled = false`, and nothing deals a tracker. [A22]
- **Influence cards.** The opening deal gives each player 2 influence cards, which matches step 5 (`qtyStartingInfluenceCards = 2`). The server then deals 1 more influence card to each player at the start of every round, including round 1. Harvey's setup does not include that extra card. [A7]
- **Round count.** The server's default is 4 rounds (`maxRounds = 4`). A skirmish or campaign level can set its own number. Harvey's table sets the length from the number of traders and the time available. For 4 traders that is 4 quarters for up to an hour, or 8 quarters for up to 2 hours. The default of 4 matches the 4-trader, up-to-an-hour row. The server does not choose the length from the table. [A31]
- **Event decks.** Step 2 shuffles each event card deck separately. The server shuffles one filtered list of world events. The card data has both MICRO and MACRO events, and `eventDecks.json` currently lists one deck.
- **Excess stock cards.** Step 3 puts an excess revealed stock card on the bottom of the deck. The server deals by risk quota. A card that no player can take is put on the bottom and the deal continues. If the requested risk levels are missing, the remaining cards are dealt regardless of risk.

### 2.2 The deal

The deal is steps 3 to 8 of [Setup](#21-setup). The current game's deal is listed under **Differences from the current game**.

### 2.3 Round structure

Colin confirmed these round rules, and the server follows them:

1. **Each round, the first player rotates** by one seat. Round 1 starts with the first seat, round 2 with the second seat, and so on. [A9]
2. **The round starts with the event.** Only the round's first player takes part (see 2.4).
3. **Every player then takes a turn, in seat order, starting from the round's first player.** On each turn the player **sells, then buys**. [A10]
4. **At the end of the round,** players may sell influence cards, and dividends are paid.

The steps in order: [A11]

| Stage | Steps |
|---|---|
| Round start | Choose the round's first player → deal 1 influence card to each player → roll the event dice → draw the event → the first player may choose or reroll the event → all players may play influence cards (PostEvent) → apply the event |
| Each player's turn: sell | The player chooses a stock to sell → all players may play influence cards (PostSell) → settle the sell → check for fired players → the player may sell again (this repeats the sell steps) → sell complete |
| Each player's turn: buy | The player chooses a stock to buy → all players may play influence cards (PostBuy) → settle the buy → check for fired players → deal 1 stock to the market → the player may buy again (this repeats the buy steps) → buy complete |
| Turn end | Check for fired players → turn complete |
| Round end | Sell influence cards → pay dividends |

- **Later players in the round** skip the event and go straight to selling. [A10]
- **Influence cards at round start.** One influence card is dealt to each player at the start of every round, including round 1. [A11]
- **Harvey's rules:** each quarter, every trader takes one turn. A turn has four phases: Event, Sell Stocks, Buy Stocks, End of Turn. Play passes to the left. At the end of the quarter, dividends are paid and influence cards are handed out. The next quarter starts with the trader to the left of the last starting trader. This matches the server, except that Harvey's rules give the Event phase to each trader's turn, while the server and Colin's rules give one event per round, handled by the round's first player.

### 2.4 The event

- **One event per round,** at the start of the round.
- **The dice roll.** The server picks the roll itself, a number from 1 to 5. A roll of 1–3 draws a **Macro** event, and 4–5 draws a **Micro** event. If the chosen type has run out, the other type is used. [A12]
- **Only the round's first player can alter the event.** The dice roll is sent to the first player. If the first player holds a ChooseMicroOrMacro card ("Reveal the top card of each event deck. Choose 1"), they may choose the event. ChooseMicroOrMacro and RollAgain can only be played by the turn player, in the OnEvent or PostEvent phase. [A13]
- **Applying the event.** The chosen event, or the drawn one if none was chosen, moves each sector up or down by the amount shown on the card. This happens after the PostEvent step. [A14]
- **Harvey's rules:** a roll of 1–3 is Macro, 4–5 is Micro, and 6 is Macro and Micro. A Micro event has a "Monopoly Effect": the trader who owns the most stocks in a named sector may move another sector up or down 1. The server has no Monopoly Effect, and its roll never gives 6.

### 2.5 Selling

- The turn player picks **one** stock from their own stocks. The server records the choice but doesn't settle it yet. [A15]
- All players may then play influence cards (PostSell).
- **Settlement** applies the influence cards first, then sells the stock at its price for the sector's level **at that moment**. [A16]
- The player may then sell again, which repeats the sell steps. The rules allow up to 10 sells and 10 sectors per turn. [A17]
- **Minimum sell.** The rules say at least 1 stock must be sold. If the player doesn't, the penalty ("Game Over") is commented out, so nothing happens. [A16]
- **Harvey's rules:** the trader must sell. They announce all the stocks they plan to sell before any exchange, and may sell several stocks, but from only one sector. Sold cards go to a discard pile. A trader with no stocks skips to buying.

### 2.6 Buying

- The turn player picks **one** stock from the market. The server records the choice. It does **not** check the price or the player's cash, and it doesn't reserve the stock. [A15]
- All players may then play influence cards (PostBuy).
- **Settlement** applies the influence cards first, including any that raise or lower sectors. It then prices the stock at the sector's level **at that moment**. [A16]
- **If the buyer can afford it,** the cash is taken and the stock moves to the buyer.
- **If the buyer can't afford it,** the purchase is **cancelled**. No cash is taken, the stock stays on the market, and the result is marked "couldn't afford" (`couldntAfforBuy`). The buyer does not go into debt. [A18]
- After the buy, 1 stock is dealt to the market. The player may then buy again. The rules allow up to 6 buys per turn. [A17]
- **Minimum buy.** The rules say at least 1 stock must be bought. If the player doesn't, the penalty is commented out, so nothing happens. [A16]
- **Price rises after a buy is chosen.** Another player can raise the sector during PostBuy, after the buy was chosen and accepted. The price is then higher at settlement. If the buyer can still afford it, they pay the higher price. If not, the buy is cancelled.
- **Harvey's rules:** the trader must buy, announces the purchase first, may buy from several sectors, and may buy as many as they can afford. The market is refilled after each purchase. A trader who cannot buy a single stock on their turn is fired. `README.md` adds: "True to life is if the price goes up just before you buy, you can change your mind, but in the game you still have to buy it."

### 2.7 Influence cards: types, phases and timing

**How cards are played and settled**

- A card can only be played if the player holds it and it is allowed in the current phase. The allowed phases can differ for the turn player and for the other players. [A19]
- A played card is taken from the hand, put on the bottom of the influence deck, and queued. It takes effect at the next settlement: the event, the sell or the buy. [A20]
- **Settlement order for a sell or buy:** blockers first, then sector changes, then the trade itself, then sector busts, then scores. [A16]
- **Settlement order for the event:** blockers, then stock switches, then event-choice cards (already handled), then the event, then sector changes, then sector busts, then scores. [A14]

**Card types** (from `stockgame/imports/influences.json`)

| Ids | Type | What it does | When it can be played |
|---|---|---|---|
| 1–4 | DecChosenSector (1, 3), IncChosenSector (2, 4) | Moves a chosen sector by 2 levels. The change is permanent. | Buy phases (OnBuy, PostBuy) |
| 5–8 | IncChosenSector (5, 7), DecChosenSector (6, 8) | Moves a chosen sector by 2 levels. The change is permanent. | Sell phases (OnSell, PostSell) |
| 9–12 | IncChosenSectorTurn (9, 11), DecChosenSectorTurn (10, 12) | Moves a chosen sector by 2 levels, "then return it after an exchange". Marked to reverse at turn end. | OnSell, PostSell, OnBuy, PostBuy, PostEvent |
| 13, 15, 17 | EffectBlocker ("Fake News") | Blocks another player's influence card. | OnSell, PostSell, OnBuy, PostBuy, PostEvent |
| 14, 16, 18 | KeepBustStocks | If a sector goes bust, the player keeps their stocks in it. | OnSell, PostSell, OnBuy, PostBuy, PostEvent |
| 19, 21 | ChooseMicroOrMacro | Reveals the top card of each event deck. The player chooses 1. | Turn player only: OnEvent, PostEvent |
| 20, 22 | RollAgain | Rolls the event die again. (Quantity 0, so not in the deck.) | Turn player only: OnEvent, PostEvent |
| 23, 24 | DealUntilCompanyDealt | Adds 2 company stocks to the market, discarding funds on the way. | Turn player only: OnBuy, PostBuy |
| 25, 26 | DealUntilFundDealt | Adds 2 fund stocks to the market, discarding companies on the way. | Turn player only: OnBuy, PostBuy |
| 27, 28 | StockSwitch | Swaps 1 of your stocks for another player's stock, before the event is applied. | PostEvent |
| 29 | ForceBuyAgain | The trader must make one more buy. | PostBuy |
| 30 | SellExtraSector | The trader must sell from two sectors. | PostSell |
| 31–33 | Commission ("Capital Gains Tax") | Takes half of another trader's sale, rounded down, and gives it to the card's player. | PostSell |

**Notes on the cards**

- **Turn-only sector cards (ids 9–12) are never reversed today.** They are recorded for reversal, but the reversal code is never called, so their change lasts for the rest of the game. See issue [#17](https://github.com/colwatford/BoardGame_up/issues/17). [A21]
- **Data error:** in `influences.json`, the descriptions of ids 1–4 are swapped. Ids 1 and 3 are decrease cards but say "Increase", and ids 2 and 4 are increase cards but say "Decrease". The spreadsheet's `Influence_2_Dad ` tab has them the right way round. The `descCode` values match the spreadsheet, so only the description text is wrong.
- **Corruption.** 16 of the influence cards are marked corrupt, but nothing in the server ever adds a corruption point. Corruption is switched off in the rules (`corruptionEnabled = false`). [A22]
- **Harvey's rules:** cards can only be played at certain stages, shown by colour. At the end of a quarter, traders may hold up to 2 influence cards and may sell any extras. They then draw until everyone has at least 1. Playing some cards adds corruption. A player with 3 corruption is fired, and a player may pay £5m on their turn to remove one corruption point.

### 2.8 Sector levels and prices

- **Levels.** There are 8 levels: 0 Bust, 1 Worst, 2 Weak, 3 Bad, 4 Base, 5 Good, 6 Strong, 7 Best. [A23]
- **Price.** A stock's price is its price band for its sector's current level. Each stock has 7 price bands, for levels 0 to 6. [A24]
- **Level 7.** Influence cards can push a sector up to level 7, but there is no price band for level 7. Pricing at level 7 would read past the end of the price bands. Events are not clamped. See section 6, question 14. [A24]
- **Harvey's rules:** each stock card has price levels matching the board. Find the sector, then read the price at the sector marker.

### 2.9 Sector bust (level 0)

- When a settlement leaves a sector at level 0, the stocks in that sector held by players are listed as bust, unless that player played KeepBustStocks for that sector. The sector then goes back to Base (level 4). [A25]
- **The server lists the bust stocks but does not remove them from players' hands.** The only removal is in the fired-players check, and that is always called with removal switched off. After the sector returns to Base, the stocks are still held and valued at the Base price. [A26]
- **Harvey's rules:** all stocks in a bust sector are discarded, and the sector marker returns to Base. A trader's stock cannot bust until they have made their first trade of the game.

### 2.10 Dividends and selling influence cards (round end)

- At the end of each round, players may sell influence cards for the card's discard price (2, 3 or 4). [A27]
- Each stock with a dividend pays its dividend (2 in the data) at the end of each round. [A27]
- **Harvey's rules:** £2m per dividend stock at the end of each quarter, and influence cards may be sold at the end of a quarter.

### 2.11 Scoring

- A player's score is their **cash plus the current value of the stocks they hold**. Scores are recalculated after every settlement. [A28]
- **Harvey's rules:** the same. The final score is the stock portfolio value plus the money tokens.

### 2.12 Firing

- Fired players are checked after each sell, after each buy, and at turn end. [A11]
- A player is listed to be fired if their **cash is below 0**, or their **corruption is 3 or more**. [A29]
- **Fired players are not removed from the turn order.** They keep taking turns. [A30]
- A cancelled buy cannot make cash negative, because nothing is charged.
- **Harvey's rules:** a trader is fired for going bankrupt (no debt allowed), for holding 3 corruption, or for being unable to buy at least 1 stock on their turn.

### 2.13 Game end

- The game ends after the number of rounds set in the rules. The default is 4, and a skirmish or campaign level can set its own number. [A31]
- When the round limit is reached, the game is marked ended straight away. The game-end steps never run, and no Game Over or winner is sent. This is **on hold**. [A32]
- The skipped game-end steps would sell influence cards, pay dividends and draw one final Macro event. [A11]
- **Harvey's rules:** after the final quarter, one final Macro card is drawn, then final scores are counted. The richest trader wins.
- **Win condition today:** most money (cash plus stock value) after N rounds, but the server doesn't announce a winner.

---

## 3. Game options

These are rules Colin suggested making into options with defaults.

| Option | Choices | Suggested default | What the code does today | What's needed |
|---|---|---|---|---|
| Turn-only sector cards (ids 9–12) | Last until **turn end** / last until **round end** | Turn end (as the card text says, "after an exchange") | Never reversed. The change lasts for the rest of the game ([#17](https://github.com/colwatford/BoardGame_up/issues/17)). | Add the option. Call the reversal at turn end or round end. Colin's idea: pin the card to its sector on the 3D stock market and reverse it when it expires. Care is needed when the level was clamped at 0 or 7, because the reversal may not restore the exact old level. |
| Win condition | **Most money after N rounds** / first to reach X money / most money when all stocks have been sold | Most money after N rounds | The game stops after N rounds, but no winner is announced and the game-end steps are skipped (on hold). | Finish the game-end handling. Add a target amount X and a check after each settlement. Add a check for an empty stock deck and empty market. |
| Buy that becomes unaffordable after a price move | **Cancelled** (today) / pay and risk going bust | Cancelled | The buy is cancelled, no cash is taken, and the result is marked `couldntAfforBuy`. | Nothing for "cancelled", apart from telling the player clearly. "Pay and risk bust" would charge the higher price and let cash go below 0, which the fired check would then catch. |
| Player seating shuffle | On / off | Off for the human seat (today the human is always first anyway) | Players are shuffled, then player 100 is moved to the front. There is no option. | Add the option. Decide whether "off" means the lobby order. |

Other settings that already exist in the rules (`GameRules`) and could become options: [A33]

- `maxRounds` (4)
- `cash` (10, effectively 20 after the deal)
- starting stocks by risk (2 high, 2 medium, 1 low)
- `qtyStartingInfluenceCards` (2)
- `numberStockOnOffer` (5)
- minimum and maximum buys and sells per turn
- `rotateFirstPlayer` (true, but never read)
- `corruptionEnabled` (false)
- `gameOverIfCannotAffordBuy` (never set or read)

---

## 4. Secret options (`GameSecretOptions`)

These are hidden settings in the shared model. They are meant for testing and scripted games. [A34]

| Field | Default | What it does |
|---|---|---|
| `timeTowWaitForPlayers` | 15000 | Wait time for players, in milliseconds. The receiver adds 100. |
| `aiStartDelay` | 3000 | Delay before the AI starts acting. |
| `aiDelay` | 12000 | Delay between AI actions. |
| `animationComplexTimeMS` | 5000 | Timing hint for complex animations. |
| `animationSimpleTimeMS` | 2000 | Timing hint for simple animations. |
| `pollingIntervalMS` | 500 | Polling interval. |
| `dealingAnimationTimeMS` | 500 | Dealing animation time. |
| `fadeOutSceneTimeMs` | 1200 | Scene fade-out time. |
| `showPlayerCards` | false | Show players' cards. Not read by the server. |
| `clientInfluenceCardId` | 0, then set to 10 | **Influence card id** guaranteed as the first card dealt to each human player at a round-start influence deal. Despite the variable name `eventChooseCardId`, card 10 is **DecChosenSectorTurn** (a turn-only decrease), not an event-choice card. [A35] |
| `clientStartingCash` | 500, then set to 200 | If above 0, every human player gets this cash instead of the normal amount, but only in the `DEAL_TOKEN` step. That step isn't in the game-start steps, so it has no effect today. It also overrides `startingPlayerCash`. [A36] |
| `startingPlayerId` | 0, then set to 100 | The player moved to the front seat, so they go first in round 1. On `campaignStart`, if that id isn't seated the game fails. The `daily/2027-01-02c` branch falls back to the first seated player. [A2] |
| `startingPlayerInfluenceCardId` | 0 | Guarantees a card as the first card dealt to the current turn player at a round-start deal. |
| `startingPlayerCash` | 0 | Only used if `clientStartingCash` is 0. Gives this cash in the `DEAL_TOKEN` step. |
| `aiPlayerId` | 0 | Which AI player `aiPlayerInfluenceCardId` applies to. |
| `aiPlayerInfluenceCardId` | 0 | Guarantees a card as the first card dealt to that AI player at a round-start deal. |
| `aiPlayerForceInfluenceId` | 0 | Not read by the server. |

**How the guaranteed cards work**

- They only apply to the **first card** of a round-start influence deal (`DEAL_INFLUENCE`), and only if the card is still in the deck. Otherwise the top card is dealt. [A35]
- The **opening deal** of 2 influence cards ignores all secret options. [A7]
- **Bug:** in the unused `dealerDealFirstInfluenceCard` method, the human branch looks up `aiPlayerInfluenceCardId` instead of `clientInfluenceCardId`. [A37]

**How `clientInfluenceCardId` and `clientStartingCash` relate**

Both are set together in `RunGameManager.setupState`, after the defaults are built. They are test aids that favour the human player: a chosen first influence card each round, and extra starting cash. Today only the card has an effect, because the cash is only applied in a step that never runs.

---

## 5. Presets

### 5.1 Campaign level 1: Rat Trap (tutorial against the Kitchen Rat)

Colin describes this level as a guaranteed win: the rat holds stocks that fall after the event, and only two events are drawn.

**Level data** (`campaignLevels.json`, matching `CampaignLevels_dad`): [A38]

| Setting | Value |
|---|---|
| Name | Rat Trap, marked "Tutorial" |
| Opponent | Kitchen Rat (rat, Easy) |
| Players | 1–2 |
| Rounds (`noOfRounds`) | 2 |
| Stock market | TinCanStockMarket |
| Sectors used | Finance, Energy, Retail |
| Event type unlocked | Micro |
| Stock deck | 2 |
| Influence deck | 0 (no influence cards) |
| Event deck | 2 |

**What already expresses the preset**

- `influenceDeckId = 0` turns off influence cards, so nobody can change the event or the sectors.
- `noOfRounds = 2` gives a short game.
- The secret option `startingPlayerId = 100` makes the human go first.

**What's missing or inconsistent**

- **Event deck 2 is missing from the JSON.** `stockgame/imports/eventDecks.json` only has deck 1, so the game falls back to the full deck of 69 events. The spreadsheet's EventDeck tab defines deck 2 as events **1 and 10**. [A4]
- **Stock deck 2 differs.** The JSON deck 2 is stocks 51–60, all **Retail**. The spreadsheet's StockDeck Dad tab defines deck 2 as stocks 11–20 (Energy), 21–30 (Technology) and 51–60 (Retail). [A39]
- **The events don't lower any sector.** Event 1, "Gold Rush", raises Finance by 1 and Mining by 2. Event 10, "Planning Permission", raises Energy by 1 and Real Estate by 2. Neither lowers a sector, and neither changes Retail. So with the JSON stock deck (Retail only), the events don't change any stock price. The "stocks that fall after the event" part can't be reproduced from the current data. It may depend on which stocks each player is dealt, or on data that has since changed.
- **No fixed deal or fixed event order.** Nothing fixes which stocks each player is dealt, or the order of the two events. The deck is shuffled. [A2]
- **Campaign deck ids may not reach the server.** The server only copies deck ids from a skirmish setup. I found no server code that copies a campaign level's deck ids or rounds into the game setup. The client may send them; I didn't check the client. [A40]

### 5.2 Skirmish default

| Setting | Value |
|---|---|
| Players | Human plus chosen opponents |
| Rounds | Chosen in the skirmish setup (`numberOfRounds`) |
| Decks | Chosen in the skirmish setup; 1 is standard |
| Rules | Basic rules: 20 starting cash, 5 starting stocks, 2 starting influence cards, 5 stocks on the market |
| Secret options | As set in `RunGameManager`: human first, human gets card 10 first each round |
| Round rules | As in section 2.3 |

---

## 6. Open questions for Colin & Harvey

1. **PostEvent cards before the event.** After the event is chosen, all players may play influence cards (PostEvent) before the event is applied. These include the turn-only sector cards (ids 9–12), blockers and KeepBustStocks. Options: (a) keep it, since these cards don't change which event happens; (b) allow only blockers there; (c) remove the PostEvent step.
2. **A buy that becomes unaffordable after a price move.** Options: (a) cancelled, as today (`couldntAfforBuy`); (b) the buyer pays the new price and may go bust; (c) lock the price when the buy is chosen; (d) warn the buyer and let them confirm or withdraw. `README.md` says that in this game you still have to buy.
3. **Required buy and sell penalties.** The "Game Over" for not making a required buy or sell is commented out. Harvey's rules say a trader who cannot buy a single stock is fired. Options: (a) leave it unenforced; (b) fire the player; (c) enforce it only when the player could have traded.
4. **Fired players stay in the turn order.** Options: (a) remove fired players from the turn order; (b) let them keep playing but mark them as fired; (c) end the game when only one player remains.
5. **Turn-only sector cards (#17).** Options: (a) reverse at turn end; (b) reverse at round end; (c) make it a game option with one of these as the default. Also: should the card be pinned to its sector on the 3D market until it expires?
6. **TurnManager skip fixme.** When skipping an eliminated player, the code increases the round number, which shifts the rotation. Options: (a) fix it to move to the next seat without changing the round; (b) leave it, since fired players aren't removed today.
7. **Starting stocks.** Updated: the draft setup in section 2.1 now uses Harvey's deal of 1 high, 1 medium and 2 low. The server still deals 2 high, 2 medium and 1 low. Still open: should the server be changed to match the draft setup?
8. **Starting cash.** Updated: the draft setup now uses Harvey's amounts, £15m, £10m or £5m by game type. The server still gives 20 (10 plus 10). Still open: should the server be changed to match, and how should a digital game choose the game type?
9. **Stocks on offer.** Updated: the draft setup now uses Harvey's 3 Stockbroker cards. The server still shows 5. Still open: should the server be changed to match the draft setup?
10. **Selling several stocks.** Harvey's rules say several stocks may be sold, but only from one sector, all announced first. The server sells one stock at a time, with "sell again", and allows up to 10 sectors. Should the one-sector limit be enforced?
11. **Sector bust.** The server lists bust stocks but doesn't remove them. Harvey's rules discard them, and say stocks can't bust before a player's first trade. Should bust stocks be removed, and should the first-trade protection apply?
12. **Influence descriptions 1–4.** In `influences.json`, ids 1 and 3 (decrease) say "Increase", and ids 2 and 4 (increase) say "Decrease". The spreadsheet has them correct. Should the text be corrected to match the spreadsheet?
13. **Corruption.** Updated: the draft setup now includes Harvey's step 7, a corrupt tracker with the counter on stage 0. Corruption is still switched off in the server and never increases, although 16 cards are marked corrupt. Harvey's rules fire a player at 3 corruption and allow paying £5m to remove one. Still open: (a) leave scoring off for now; (b) implement it.
14. **Level 7.** Sectors can reach level 7, but stocks have price bands only for levels 0–6. Options: (a) cap sectors at level 6; (b) add a level 7 price.
15. **Micro event Monopoly Effect.** Harvey's rules give a Monopoly Effect on Micro events. The server has none. Options: (a) drop it; (b) add it later.
16. **Win condition.** Updated: Harvey's season-length table is now in section 2.1. A quarter is one round, and the recommended length depends on the number of traders and the time available. The server default is still 4 rounds. Still open: (a) most money after N rounds; (b) first to X money; (c) most money when all stocks are sold. Should the digital game pick N from that table?
17. **Seating shuffle.** Options: (a) keep the shuffle, with the human moved first; (b) shuffle everyone, including the human; (c) no shuffle, using the lobby order.
18. **Level 1 rat tutorial.** Event deck 2 (events 1 and 10) is missing from the JSON, and stock deck 2 differs between the JSON and the spreadsheet. Neither event lowers a sector. Which decks and events should level 1 use, and how is the rat's loss guaranteed?
19. **Final Macro event.** Harvey's rules draw one final Macro event before scoring. The server's game-end steps include it, but they never run. Should it be kept?
20. **Secret options.** `clientInfluenceCardId = 10` gives the human a turn-only decrease card each round, and `clientStartingCash = 200` has no effect today. Should these test aids stay on in normal games?

---

## 7. Known code gaps against the rules

- **[#16](https://github.com/colwatford/BoardGame_up/issues/16):** `waitOnAllPlayers` can be released by stale influence messages from an earlier step. A fix is in PR [#18](https://github.com/colwatford/BoardGame_up/pull/18) on `daily/2027-01-02c`, not yet merged.
- **[#17](https://github.com/colwatford/BoardGame_up/issues/17):** turn-only sector cards (ids 9–12) are never reversed.
- **Game Over at the round limit (on hold):** the game ends without running the game-end steps or announcing a winner. [A32]
- Fired players are not removed from the turn order. [A30]
- Bust stocks are not removed from players' hands. [A26]
- The required buy and sell penalties are commented out. [A16]
- Turn-only sector cards and other gaps: `rotateFirstPlayer` is never read. [A33]
- Influence descriptions 1–4 are swapped in `influences.json`.
- Event deck 2 (and 3) from the spreadsheet is missing from `eventDecks.json`, and stock deck 2 differs from the spreadsheet.
- `dealerDealFirstInfluenceCard` uses the AI card id for the human. It is unused. [A37]
- On `campaignStart`, a missing starting player id 100 would cause an error. This is fixed on `daily/2027-01-02c`.

---

## 8. Campaign 2 (later): StakeHolder events

**Not for now.** StakeHolder events are for campaign 2 and are not part of the core rules.

- **Harvey's rules:** if a Macro or Micro event has an SH symbol, a Stakeholder card is drawn and its instructions are followed after all Macro and Micro sector moves. A roll of 6 gives Macro and Micro together. The Rules tab lists 18 Stakeholder cards.
- **Playtests tab:** ideas include making Stakeholder events an underdog catch-up mechanic, and changing the dice ranges (for example 1–2 Macro, 3–4 Micro, 5–6 Stakeholder).
- **Code:** the rules have `useStakeHolderEvents` (false) and `rollAboveForStakeHolder` (6). There is a StakeHolder event holder, and StakeHolder events count when checking whether any events exist. The event data has only MICRO and MACRO events, and the dice roll is 1–5, so StakeHolder events never occur today. [A41]

---

## Appendix: code references

Paths are relative to each repository, on `campaignStart`.

- **[A1]** BoardGame_up `src/main/java/com/common/game/setup/GameSetupBuilder.java:87-100, 114-120`
- **[A2]** BoardGame_up `src/main/java/com/api/service/RunGameManager.java:143-157`
- **[A3]** BoardGame_up `src/main/java/com/common/game/setup/FileConfigurationLoad.java:253-265`; `stockgame/imports/stockSectors.json`
- **[A4]** BoardGame_up `src/main/java/com/common/game/setup/DeckCardFilter.java:73-93`; BoardGameCommon `src/main/java/com/stockgame/type/Deck.java:18-19`
- **[A5]** BoardGame_up `src/main/java/com/stockgame/activitytask/DealFirstHandTask.java:48-97`; GameSetupBuilder.java:190-192
- **[A6]** BoardGame_up `RunGameManager.java:185`; `DealFirstHandTask.java:100-104`; GameSetupBuilder.java:188
- **[A7]** BoardGame_up `DealFirstHandTask.java:199-211`; GameSetupBuilder.java:193
- **[A8]** BoardGame_up `src/main/java/com/api/service/start/ConfigLoader.java:146`; GameSetupBuilder.java:194
- **[A9]** BoardGame_up `src/main/java/com/common/core/engine/TurnManager.java:107-117`
- **[A10]** BoardGame_up `src/main/java/com/common/core/activity/stockgame/StockGameActivityMessageReceiver.java:282-306`
- **[A11]** BoardGame_up `ConfigLoader.java:142-232`
- **[A12]** BoardGame_up `src/main/java/com/common/core/activity/stockgame/StockGameActivityRunner.java:174, 310-332`
- **[A13]** BoardGame_up `src/main/java/com/stockgame/activitytask/ChooseEventTask.java:23-27`; `StockGameActivityMessageReceiver.java:82-89, 190-214`; `influences.json` ids 19–22
- **[A14]** BoardGame_up `src/main/java/com/stockgame/service/StateChangeService.java:97-145`; BoardGameCommon `src/main/java/com/common/state/BankOld.java:111-123`
- **[A15]** BoardGame_up `StockGameActivityMessageReceiver.java:237-265`
- **[A16]** BoardGame_up `StateChangeService.java:148-223`
- **[A17]** BoardGame_up `ConfigLoader.java:180, 198`; GameSetupBuilder.java:196-204
- **[A18]** BoardGameCommon `src/main/java/com/common/utils/TradeUtils.java:63-87`
- **[A19]** BoardGameCommon `src/main/java/com/common/utils/BridgeUtils.java:368-393`
- **[A20]** BoardGame_up `src/main/java/com/common/core/activity/stockgame/ActivityRunner.java:332-337`
- **[A21]** BoardGame_up `StateChangeService.java:152, 212-213`; BoardGameCommon `BridgeUtils.java:219-233`
- **[A22]** BoardGame_up GameSetupBuilder.java:183; `CorruptTracker.addCorruptCounter` has no callers
- **[A23]** BoardGameCommon `src/main/java/com/stockgame/type/SectorLevels.java:4-11`
- **[A24]** BoardGameCommon `src/main/java/com/common/utils/ScoreUtils.java:65-73`; `SectorLevel.java:15-16`; BankOld.java:126-140
- **[A25]** BoardGame_up `StateChangeService.java:205-209, 285-299, 302-327`
- **[A26]** BoardGame_up `StateChangeService.java:63`; `StockGameActivityRunner.java:238-243, 454-459`
- **[A27]** BoardGame_up `StateChangeService.java:226-255`
- **[A28]** BoardGameCommon `ScoreUtils.java:25-48`
- **[A29]** BoardGame_up `StateChangeService.java:40-86`
- **[A30]** BoardGame_up `TurnManager.java:132, 199`; `StockGameActivityRunner.java:490-495` (only called with game overs, which are never added)
- **[A31]** BoardGame_up `TurnManager.java:153-155`; GameSetupBuilder.java:189, 238
- **[A32]** BoardGame_up `StockGameActivityMessageReceiver.java:308-323`; `RunGameManager.java:214-219`
- **[A33]** BoardGameCommon `src/main/java/com/common/core/setup/GameRules.java`; GameSetupBuilder.java:176-208
- **[A34]** BoardGameCommon `src/main/java/com/common/core/setup/GameSecretOptions.java`; GameSetupBuilder.java:140-150
- **[A35]** BoardGame_up `StockGameActivityRunner.java:382-419`; `RunGameManager.java:145-152`
- **[A36]** BoardGame_up `StockGameActivityRunner.java:361-371`
- **[A37]** BoardGame_up `StockGameActivityRunner.java:423-438`
- **[A38]** GrokChat `stockgame/campaigns/findingAllies/campaignLevels.json`, level 1
- **[A39]** GrokChat `stockgame/imports/stockDecks.json`; spreadsheet StockDeck Dad tab
- **[A40]** BoardGame_up GameSetupBuilder.java:236-242; BoardGameCommon `GameSetup.java:26-28`
- **[A41]** BoardGame_up GameSetupBuilder.java:179, 184; `StockGameActivityRunner.java:99-100, 174`
