# Trakteer Actions — Setup & Testing Guide (Minecraft 26.3)

This mod runs Minecraft commands in response to Trakteer donations. It has two modes:

- **real** — polls the live Trakteer API (`https://api.trakteer.id`). For production.
- **test** — polls a local fake API you run yourself (`http://localhost:6883`). For trying out your config without spending real donations.

The mod is **server-side**. On a dedicated server it runs on the server; in singleplayer it runs on your integrated server, so test mode works in singleplayer too.

---

## Requirements

- A Fabric server or client for **Minecraft 26.3**, Fabric Loader **0.20.1**.
- **Fabric API** for 26.3 (e.g. `fabric-api-0.169.0+26.3`) in `mods/`.
- The mod jar: `build/libs/trakteer-actions-1.2.3+mc26.3.jar`.
- For test mode only: **Node.js** (v18+), to run the fake API in `testing-api/`.

Install: drop the mod jar **and** the Fabric API jar into the server/client `mods/` folder. Remove any older `trakteer-actions*.jar` first.

---

## Command reference

Get a value: `/trakteermod <option>` · Set a value: `/trakteermod <option> <value>`

| Command | Who | What it does |
|---|---|---|
| `/trakteermod` | everyone | Shows mod status |
| `/trakteermod apiKey <key>` | everyone | Sets YOUR Trakteer (or test) API key |
| `/trakteermod apiKey` | everyone | Shows your key (click to copy) |
| `/trakteermod enable` | everyone | Starts polling for your account |
| `/trakteermod disable` | everyone | Stops polling for your account |
| `/trakteermod status` | everyone | Shows your polling status |
| `/trakteermod mode <test\|real>` | admin (op 4) | Switches which API the server polls |
| `/trakteermod mode` | admin | Shows current mode |
| `/trakteermod interval <seconds>` | admin | Seconds between polls |
| `/trakteermod interval` | admin | Shows current interval |
| `/trakteermod reload` | admin | Reloads the action config file |

`mode` and `interval` are **server-wide**. `apiKey` / `enable` / `disable` are **per player**: each streamer links their own key and polls their own donations.

Defaults on a fresh world: `mode = real`, `interval = 10`.

---

## The action config file

**Location:** `config/trakteer-actions.txt` in the server (or client) run directory. Created with example content on first start. Edit it, then run `/trakteermod reload` (no restart needed).

### Syntax

| Line | Meaning |
|---|---|
| `### <name>` | Start a new action named `<name>` |
| `:offline` | Allow this action even when the receiver is offline |
| `:if <property> <operator> <value>` | A condition that must match (an action with no `:if` is `default`) |
| `:include <action>` | Also run that action's commands |
| any other line | A Minecraft command to run, **without** the leading `/` |

The action named `default` runs when no other action's conditions match. Custom actions need at least one `:if`.

### Donation properties (usable in `:if` and as `{placeholders}` in commands)

`supporter_name`, `support_message`, `amount`, `unit_name`, `quantity`, `receiver`

In commands, `{receiver}` is the player who got the donation, `{amount}` the amount, etc.

### Operators

`contains`, `equals` (`=`), `gte` (`>=`), `lte` (`<=`), `gt` (`>`), `lt` (`<`)

### Minimal example

```
### default
:offline
say {supporter_name} donated {amount}!
give {receiver} minecraft:diamond 1

### kaboom
:if support_message contains boom
:if amount >= 10000
:include default
execute at {receiver} run summon minecraft:creeper ~ ~ ~ {ignited:1}
```

See `README.md` for a longer example.

---

## Production setup (real donations)

1. Put the mod jar + Fabric API in `mods/`, start the server.
2. Edit `config/trakteer-actions.txt` with the actions you want, then `/trakteermod reload`.
3. As admin, set the mode and poll rate:
   ```
   /trakteermod mode real
   /trakteermod interval 10
   ```
   Keep the interval reasonable (10s is fine). Very low intervals mean more requests; the mod will raise the interval on its own if too many players are tracked.
4. Each streamer gets their **Trakteer API key** from their Trakteer dashboard and links it in-game:
   ```
   /trakteermod apiKey <your-real-trakteer-key>
   /trakteermod enable
   ```
5. Make a real (or small) donation on your Trakteer page and watch the configured commands fire for the receiver.

Notes:
- An API key can be linked to only one account at a time.
- If a key becomes invalid, the mod removes it and tells the player.
- Keys are stored per-world in `trakteer-actions.nbt` inside the world save.

---

## Testing setup (fake API, no real donations)

The fake API lives in this repo under `testing-api/`. It serves donations the mod reads exactly like the real Trakteer API.

### 1. Start the fake API

```
cd testing-api
npm install      # first time only
node .
```
You should see: `Fake Trakteer API listning on http://localhost:6883`. Leave it running.

### 2. Point the mod at it

In-game (singleplayer or your server), as admin:
```
/trakteermod mode test
/trakteermod interval 5
```

### 3. Link a test user

The fake API ships three users in `testing-api/users.json`:

| Name | apiKey |
|---|---|
| TestUser1 | `testapi1` |
| TestUser2 | `testapi2` |
| TestUser3 | `testapi3` |

Pick one and link its key, then enable polling:
```
/trakteermod apiKey testapi1
/trakteermod enable
```
The key must belong to the player running the command (donations are delivered to that player as `{receiver}`), so link `testapi1` as the account whose name matches how you want `{receiver}` to resolve — in singleplayer that's just you.

### 4. Send a fake donation

1. Open `http://localhost:6883/` in a browser.
2. Click the user whose key you linked (e.g. TestUser1).
3. Choose a supporter name, message, unit, and quantity, then submit.
4. Within one poll interval the mod picks it up and runs the matching action in-game.

Craft the **message** / **amount** / **quantity** to match your `:if` rules (e.g. a message containing `boom` with amount ≥ 10000 to trigger the `kaboom` example).

### 5. Iterate

Edit `config/trakteer-actions.txt`, run `/trakteermod reload`, send another fake donation. Repeat until the actions behave the way you want, then switch the real server to `mode real`.

### Customizing test data

- `testing-api/users.json` — add more test streamers (`id`, `name`, `apiKey`). Restart `node .` after editing.
- `testing-api/units.json` — change donation units and prices (`amount` = price × quantity).
- `testing-api/supports.json` — the running log of fake donations; safe to delete/reset to `[]`.

---

## Troubleshooting

| Symptom | Likely cause / fix |
|---|---|
| Server won't start, mixin error mentioning `trakteer-actions` | Wrong jar for the server version. Use the `+mc26.3` jar built here, and make sure Fabric API is the `+26.3` build. |
| `/trakteermod` says config invalid / mod disabled | `config/trakteer-actions.txt` has a syntax error. Check the console log on startup; fix and `/trakteermod reload`. |
| Nothing happens on a test donation | Confirm: `mode test`, polling `enable`d, the linked `apiKey` matches a user in `users.json`, the fake API is still running, and your donation actually matches an action's `:if` rules. |
| "Unable to connect to API" in test mode | The `node .` server isn't running, or not on port 6883. |
| Polling seems slow | That's the `interval`. Lower it with `/trakteermod interval <seconds>`. |
| Default action didn't run for a custom action | Add `:include default` to that action if you want the default commands too. |
