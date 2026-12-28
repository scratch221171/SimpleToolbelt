# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Simple Toolbelt is a mod for Minecraft 1.20.1 (Forge and Fabric), 1.21.1 and 26.1.2 (NeoForge and Fabric): a toolbelt item whose tools are switched from a radial menu or hotkeys, with each tool returning to its own slot. Accessory slots are optional integrations: Curios on Forge and NeoForge, Trinkets on Fabric (its fork Trinkets Updated in 26.1.2).

## Commands

```bash
# projects: 1.20.1-forge, 1.20.1-fabric, 1.21.1-neo, 1.21.1-fabric, 26.1.2-neo, 26.1.2-fabric (runData does not exist for fabric)
./gradlew :1.21.1-neo:build        # build the mod (jar in 1.21.1/neo/build/libs)
./gradlew :1.21.1-neo:compileJava  # quick compile check
./gradlew :1.21.1-neo:runClient    # launch the game with the mod
./gradlew :1.21.1-neo:runServer
./gradlew :1.21.1-neo:runData      # regenerate 1.21.1/common/src/generated/resources
./gradlew spotlessApply            # format Java (palantirJavaFormat); spotlessCheck to verify
./gradlew -p buildSrc test         # test for the Gradle conventions (only needed when buildSrc changes)
```

- The mod itself has no automated tests; verify behaviour in `runClient`. `runGameTestServer` does not exist for 1.21.1.
- `build` does not run Spotless. CI does not run it either, but it does check `.editorconfig` (LF, UTF-8, final newline).
- A first build has to set up Minecraft and takes several minutes.

## Repository layout

The repo is derived from the multi-version template `Meatwo310/custom-mdk`. Only the projects enabled in `settings.gradle.kts` are built: `common`, `1.20.1-common`, `1.20.1-forge`, `1.20.1-fabric`, `1.21.1-common`, `1.21.1-neo`, `1.21.1-fabric`, `26.1.2-common`, `26.1.2-neo` and `26.1.2-fabric`. The other version/loader directories (including `1.21.1/forge`) are unported template code using the `examplemod` package; ignore them unless porting.

- `common/`: code independent of the Minecraft version (`Const`, config declarations and framework). No Minecraft classes here.
- `1.21.1/common/`: almost all of the mod, including client code, assets and generated resources. It compiles against vanilla only, so NeoForge APIs and extension methods are unavailable.
- `1.21.1/neo/`: entry points, event subscribers, platform implementations, mixins, Curios support and datagen.
- `1.21.1/fabric/`: the same for Fabric. `src/main` cannot see client classes; client code goes in `src/client`. The config API comes from Forge Config API Port, a required dependency. The Trinkets slot data in `src/main/resources/data/trinkets` is hand-written, as Fabric has no datagen here. Accessories users are supported through its Compatibility Layer, which wraps Trinkets.
- `26.1.2/common/`, `26.1.2/neo/`, `26.1.2/fabric/`, `1.20.1/common/`, `1.20.1/forge/` and `1.20.1/fabric/`: ports of the 1.21.1 counterparts, mostly with the same class names. Nothing is shared between versions except the top-level `common/`, so make a change to the mod in every version. 1.20.1 is compiled for Java 17.
- Besides `src/main` there are `src/config` (config code) and `src/configClient` (config screen) source sets.
- `buildSrc/`: Gradle convention plugins. Mod metadata values live in the root `gradle.properties`, dependency versions in each subproject's `gradle.properties`, and the mod version in `version.txt` (bumped by the Release workflow).

`docs/` is maintained by the upstream template; avoid editing it, as changes conflict on template merges. `docs/mdk/` is useful reference, especially `config-api.md` and `change-recipes.md` (its `net.meatwo310` paths mostly correspond to `net.scratch221171` here).

## Architecture

### Loader boundary

Common code reaches the loader through `STPlatform` and, on the client only, `STClientPlatform`. Implementations are found with `ServiceLoader` (`META-INF/services` in the loader project). Never reference `STClientPlatform` from code that runs on a dedicated server.

- Registry entries are declared in `common.registry` through `STPlatform.register` and exposed as `Supplier`.
- Payloads are listed once in `STPayloads.registerAll`; each loader supplies a `Registrar` that calls the handlers on the main thread. On the server they must go through `STPayloads.handleOnServer`: a payload can still be queued when its player disconnects, and items given to a player who is already saved are lost. For the same reason, use the connection's current player, not the one captured on arrival, which is outdated after a respawn.
- `STEvents`, `STClientEvents`, `HotbarScrollHandler` and `ToolbeltKeyDispatcher` are plain methods. `NeoEvents` and `NeoClientEvents` subscribe to the loader events and call them.
- On Fabric the entry points register the callbacks. Where Fabric API has no equivalent event (key, mouse, scroll, HUD order), the mixins in `client.mixin` call the same methods.
- In 26.1.2 Fabric the HUD is registered through `HudElementRegistry`, and Trinkets Updated has the mod ID `trinkets_updated` and the API package `eu.pb4.trinkets.api`, while its data still lives in `data/trinkets`.
- The mixins that are not specific to a loader (the two menu mixins, `ExperienceOrbMixin`, `ServerPlayerGameModeMixin`, `ServerGamePacketListenerImplMixin`, `KeyMappingMixin`, and `MinecraftMixin` except in 26.1.2) are duplicated in every loader project, so change them together.
- A Fabric client can join a server without this mod, so `FabricClientPlatform.sendToServer` drops payloads the server does not accept.

### Belt contents live on the server, not in the item

A belt `ItemStack` carries only a UUID (`BELT_ID`) and `EXTRA_PAGES`. Contents are in `ToolbeltStorage`, a `SavedData` on the overworld keyed by that UUID. Stacks with the same UUID therefore share contents, which the netherite clone recipe and `/simpletoolbelt restore <uuid>` rely on.

- `ensureId` assigns the UUID; `resolve` grows the contents to the size the stack requires. Contents never shrink.
- If saved data contains unreadable items (e.g. from a removed mod), `load` backs up the `.dat` file and blanks only those slots, so slot positions are preserved.
- Write through `ToolbeltStorage.update`, not `set`, so that the player and anyone else viewing the belt are synced. Mending and FE charging are the exception, see below.

26.1.2 stores the contents in `<world>/data/simpletoolbelt/belts.dat`. When that file is missing, `LegacyToolbeltData` reads the 1.21.1 file (`data/simpletoolbelt_belts.dat`) and upgrades its items with DataFixerUpper; the old file is left in place.

1.20.1 has no data components: `STItemData` reads and writes the belt UUID, `EXTRA_PAGES` and the wrapped item as item NBT. Contents are in `data/simpletoolbelt_belts_nbt.dat`. The name differs from 1.21.1 on purpose, because 1.21.1 would read the old item format without an error and lose the item data. There is no migration from 1.20.1 to later versions yet.

### Other differences in 1.20.1

- Payloads implement `STPayload` (a `write` method and a `FriendlyByteBuf` constructor) and go through the `SimpleChannel` in `ForgeNetwork`, or one channel per payload class in `FabricNetwork`.
- Forge limits the data sent when a menu opens to about 32 KB, so `ToolbeltMenu.OpenData` holds only sizes and the contents follow in `SyncBeltContentsPayload`.
- Handy is a registered `HandyEnchantment`, not a data-driven enchantment.
- There is no built-in config screen.
- Names of tags shared between mods differ by loader: `forge:nuggets/gold` on Forge, `c:gold_nuggets` on Fabric. Common code gets them from `CommonTagIds`, which each loader implements in `src/config`.

Only in 1.20.1 Fabric:

- The recipes in `src/main/resources/data/simpletoolbelt/recipes` are hand-written and replace the generated ones, which use `forge` tags. Change them together with `STRecipeProvider`.
- Fabric API for 1.20.1 defines only some `c` tags (e.g. `c:netherite_ingots`). The others used here are defined in `src/main/resources/data/c/tags`.
- Enchantment categories cannot be added. `HandyEnchantment` gets a placeholder category, and `EnchantmentMixin` (anvil, `/enchant`) and `EnchantmentHelperMixin` (enchanting table) decide what Handy and Mending can be applied to.
- The server announces its channels only after the client's `JOIN` event. Settings sent before that are dropped, so they are sent again on `C2SPlayChannelEvents.REGISTER`.
- Trinkets stays at 3.7.1, because the 3.7.2 jar on its Maven crashes on launch. The one on Modrinth works.

### `initial` and `current`

`ToolbeltContents` is an immutable pair of equally sized lists. `initial[i]` is the item the slot is reserved for; `current[i]` is what is in it now. `initial` set with `current` empty means "taken out", and the matching item may be returned there. Clicking such an empty slot in the menu clears the reservation.

`ToolMatcher` pairs items with reservations and keeps two questions apart:

- **May it return?** (`canReturn`) Unstackable items need the same type and anvil name, and for potions, enchanted books and Menu Openers the same content. Stackable items must be equal in all data. Never refuse for any other difference: mods change tool data in ways this mod cannot interpret.
- **Which slot?** Among the empty slots it may return to, the one with the fewest differing components (top-level NBT tags in 1.20.1) wins, then belt order. Components stored as a plain number (durability, FE) are not counted.

In the other direction, `belongsTo` excludes an item that fits another empty slot strictly better, so that a Silk Touch pickaxe is not picked for the slot of a Fortune one. Ties are kept, or one of two identical tools could not be selected. The HUD uses the same rule; the menu slots only check `canReturn`, because the player chooses the slot. A menu slot that holds a tool accepts any item except a belt: vanilla swaps the two, and `writeBack` updates the reservation. A slot whose tool is taken out refuses other items, so that the reservation is not lost by accident.

Taken-out tools are searched for in `ToolMatcher.searchedSlots`: the main inventory, then the offhand. The main hand wins ties.

`initial` must stay what the item looked like last, so take tools out with `withTakenOut` and put them back with `withReturned`, which update both lists.

### Selecting a tool

The radial menu and hotkeys send `SelectBeltSlotPayload` (slot `-1` = stow all) and end in `ToolbeltItem.applySelection`; auto-switch (`STEvents.onStartDestroyBlock`, needs the Handy enchantment) starts on the server and ends in `ToolbeltItem.autoSwitch`. Both stash the main-hand item into its reserved slot or the inventory, equip the new tool, then update storage and any open menu. Failure paths must leave every item where it was; item loss has been a real bug here.

`ToolbeltMenu` works on a copy of the contents: `writeBack` saves menu edits to storage, and `applyExternalUpdate` pulls storage changes in with `suppressWriteBack` set to avoid a loop. Keep both directions in mind when changing either side. Several players can view the same belt, so the comparison must include stack counts (`ItemStack.matches`); test with stackable items, not only tools.

**Pick block:** when the picked block is only in a belt, it is taken out through `applySelection`. In 1.20.1 and 1.21.1 the search runs on the client (`MinecraftMixin`), which sends the item in `PickFromBeltPayload`, not the slot number, as its cached contents may be outdated. In 26.1.2 the search runs on the server: the stack is moved from the belt to the hand first, and vanilla then finds and selects it.

**Right-clicking a belt with an item on the cursor** inserts it (`ToolbeltItem.overrideOtherStackedOnMe`). The client does not predict the result. In the creative inventory screen only the client knows the cursor item, so it sends the stack in `InsertInCreativePayload` and removes from the cursor what `CreativeInsertResultPayload` reports as inserted.

**Placing from the radial menu:** the offhand key and the hotbar keys send `PlaceBeltSlotPayload`, which ends in `ToolbeltItem.place`. The selected hotbar slot never changes. The displaced item is stashed anywhere but the target and the selected slot, as filling an empty hand would change the held item. After a placement, releasing the menu key only closes the menu. `PlacementKeys` yields to belt hotkeys on the same key; the screen must not return `true` for those, or `ToolbeltKeyDispatcher` never sees them on NeoForge and Forge.

### Returning to the previous item

A key (unbound by default) undoes the last selection made from the radial menu or a hotkey, one step only. `SelectionReturn` keeps the record on the server, in memory only, separate from `AutoSwitchReturn`.

- `applySelection` creates the record when the held item changed, and so does placing a tool in the selected slot. Selecting a tool already held, opening a Menu Opener and failures leave it alone.
- Stowing, scrolling into the HUD, picking a block and moving to another hotbar slot erase it. So does moving the tool out of the hand (dropping, swapping with the offhand, menu clicks). `ServerGamePacketListenerImplMixin` detects these at `RETURN`, because `HEAD` also runs on the network thread. Auto switch and its return must not erase it.
- After the server changes the selected slot, the client sends the same number back. Comparing it with the slot the tool is in keeps this from being taken for a hotbar move.
- With a fixed hotbar slot, the previous item is what the player held before, not what was in the fixed slot. The `StashedHand` is recorded only if the selected slot did not change.
- The stashed location is checked first, so that similar tools are not mixed up. Nothing is moved unless the whole return succeeds.

### Moving while the radial menu is open

Opening a screen releases every key, and on NeoForge and Forge movement keys report `false` while any screen is open. `KeyMappingMixin` therefore makes `isDown` return the physical state of the movement keys while `ToolbeltRadialMenuScreen` is open. The decision is made in `RadialMenuMovement`, which checks the screen first, as `isDown` is called often.

- NeoForge and Forge override `isDown` in `ToggleKeyMapping`, so they need `ToggleKeyMappingMixin` too. In 26.1.2 a mixin of the same name exists on both loaders, to read whether a toggle was on before the screen opened.
- `RadialMenuMovement.keepWhile` carries the state over when the menu closes. Vanilla does not restore mouse buttons (or any key on macOS), and flips toggle keys that are held down. For keys that are not toggles it reads the physical state, not `isDown`: InvMove keeps the sneak key down while a screen is open, which would leave the player sneaking afterwards.

### Returning after an auto switch

With `behavior.auto_switch.return_after_auto_switch` (client config, on by default), releasing the attack key puts the auto-switched tool back and restores the previous item.

- `MiningTracker` detects the end of mining on the client: a block was hit, and the attack key is up at the end of the tick. It then sends `FinishMiningPayload`. The setting is not synced; the client just does not send the payload when it is off.
- `AutoSwitchReturn` keeps the record on the server, in memory only: where the previous item was stashed (`StashedHand`), and which slot the tool came from. A second switch during the same mining keeps the first record's item. Selecting a tool in any other way discards the record.
- The map uses weak keys and compares by identity, so the record does not survive death or reconnecting.
- All conditions are checked before anything is moved. If one fails, the hand is left as it is.
- When the server lags, it may still be breaking a block that the client has finished. Returning the tool then would lose the drops, so `ServerPlayerGameModeMixin` delays the return until the block is broken.

### Scrolling into the HUD

The HUD lists the slots that have hotkeys, in belt order. While `scroll_access` is on (off by default), `HotbarScrollHandler` treats them as slots to the left of the hotbar, and the fixed hotbar slot is reserved for belt tools and skipped while scrolling, whatever it holds.

Read the fixed slot through `ClientConfig.Behaviour.fixedHotbarSlot()`, not `FORCED_HOTBAR_SLOT`: the setting defaults to 0 (tools go to the selected slot), which becomes 9 while scroll access is in effect.

- While scroll access is on and none of the carried belts has a hotkey, the HUD shows a hint in place of the slots (`needsHotkeyForScrollAccess`). It checks the assignments, not the synced contents, so that it does not flash on login.
- Whether a held tool came from a belt is never recorded, except by `AutoSwitchReturn` while mining and by `SelectionReturn`, which must not be used for anything else. `ToolbeltHudEntries` derives the position from the selected hotbar slot and item matching, and uses the last scrolled slot only while awaiting the server or to break ties.
- The client selects the hotbar slot itself and sends that before `ScrollToBeltSlotPayload`. `ToolbeltItem.equipByScroll` must not send a selected slot back, or it would undo scrolling done in the meantime.
- When the selection leaves the fixed slot by any means, `HotbarScrollHandler.onClientTick` sends `StowForcedHotbarSlotPayload` and the server returns the tool in that slot to its reserved belt slot. This applies only while scroll access is enabled.
- `ToolbeltHudLayer` marks the fixed slot with the belt icon. While a HUD slot is selected, the `GuiMixin` of each loader hides the vanilla hotbar selection (`replacesHotbarSelection`), so that only one selection frame is visible.

### Client state

- `RadialBeltScreen` draws the wheel and handles paging and hovering for both `ToolbeltRadialMenuScreen` (takes tools out) and `KeyMapScreen` (assigns hotkeys). `KeyMapScreen` always shows empty slots, so that they can be given a key.
- `ClientBeltCache` holds synced contents for tooltips, HUD and screens; reading it also sends a throttled refresh request.
- Hotkeys (`ToolbeltKeyMap`) are stored per world/server in `config/simpletoolbelt-keymaps.json`. The older single-map `simpletoolbelt-keymap.json` is only read, to seed worlds without an entry.
- Client config that affects server logic (auto-switch condition, forced hotbar slot, already-taken-out mode) is sent by payload on login and config reload, and kept per player in `SyncedClientSettings`. A new setting of this kind needs a payload, registration in `STPayloads.registerAll`, a `SyncedClientSettings` entry (including `remove`), and a send in `ClientSettingsSync.sendToServer`.
- Common code must not load client classes on a dedicated server; see the lambda kept for this purpose in `STPayloads`.

### Changing tools inside the belt

Mending and FE charging replace items in `current` without the player selecting anything. Both save with `ToolbeltStorage.set`: there may be no player (a belt in a charger), and sending the contents every tick would be wasteful. Open menus pick the change up in `broadcastChanges`, and `ClientBeltCache` refreshes itself. Copy a stack before changing it and replace it with `withCurrent`; never mutate a stack inside `ToolbeltContents`, and do not save when nothing changed.

- **Mending:** `STEvents.repairBeltTools` spends the XP left over after vanilla has repaired the equipment. Both the belt and the tool need Mending. The `ExperienceOrbMixin` of every loader project calls it, so change them together. It wraps the result inside `playerTouch`, because `repairPlayerItems` is recursive. Belts accept Mending on an anvil only, and are deliberately not in `minecraft:enchantable/durability`, which would also allow Unbreaking.
- **FE charging:** `BeltEnergyStorage` (`BeltEnergyHandler` in 26.1.2) stores nothing itself and passes energy on to the tools in slot order. Fabric has no common energy API, so it is unsupported there and `allow_energy_charging` has no effect.
- Energy capabilities are queried from the render thread too. Outside the server thread they must not touch `ToolbeltStorage`; they return a read-only value from `ClientBeltCache`, injected by the client entry point so that a dedicated server never loads it.
- In 26.1.2 charging takes part in transactions. All belts with the same UUID share one `BeltContentsJournal`, otherwise rollbacks would restore the wrong contents. `ItemAccess.forStack` throws on empty stacks.

### Menu Opener

`MenuOpenerItem` wraps a block item and opens that block's menu without the block being placed. `WrapperMenuFlag` marks such menus, and the two mixins bypass `stillValid` only for them. The interface must stay outside the `mixin` package.

### Config

Entries are declared in `ClientConfig` / `ServerConfig` with keys in `ConfigID`. Entries needing Minecraft classes go in `VersionedClientConfig` (in `1.21.1/common`), which `VersionedModConfigs` merges into the client config.

### Resources and translations

Do not hand-edit `src/generated/resources`; change the providers in the `datagen` package and run `runData`. IDs and translation keys are constants in `Const`. Add new strings to both `STEnglishLangProvider` and `STJapaneseLangProvider`.

Exception: `zh_tw.json` is a community translation with no provider. It is hand-edited in `<version>/common/src/main/resources/assets/simpletoolbelt/lang/`; do not put it in the generated directory.

## Commits

Use Conventional Commits in English (`feat: ...`, `fix: ...`). `feat`, `fix`, `perf` and breaking changes appear in the release notes, and the types drive the automatic version bump. `mdk` is reserved for template changes.
