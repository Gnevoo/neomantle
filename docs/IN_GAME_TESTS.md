# In-game tests

Manual checks for what automated tests cannot see. Do them before a release, and after changing the feature they cover.
Each test has its steps and the expected result. Write down the ones that fail along with the log.

Start a client with `./gradlew runClient`, in a creative world with cheats, unless the test says otherwise.
Tests marked **[Tinkers]** need Neo Tinkers' on top of Mantle, because Mantle alone has no content that uses the feature.

## 1. Start

| # | Steps | Expected |
|---|---|---|
| 1.1 | Start the client with only Fabric API and Mantle | Title screen. No errors from `mantle` in the log |
| 1.2 | Start a dedicated server (`./gradlew runServer`), join with the client | The client joins. No errors in either log |
| 1.3 | Run `/reload` in the world, then press F3+T | Both finish, with no errors from `mantle` |

## 2. Commands

| # | Steps | Expected |
|---|---|---|
| 2.1 | Type `/mantle ` in chat | Lists the server subcommands. Running one works, it does not say "Incorrect argument" |
| 2.2 | Look at a log and run `/mantle tags for targeted block` | Prints the tags of the block, sorted by namespace |
| 2.3 | Look at water and run `/mantle tags for targeted fluid` | Prints the tags of water |
| 2.4 | Run `/mantle tags add minecraft:item minecraft:logs minecraft:stick`, then run `/reload` and check the tag | The entry is in the tag. The chat has a link to the pack |
| 2.5 | Run `/mantle tags remove minecraft:item minecraft:logs minecraft:oak_log` (use an entry of a vanilla tag file) | Fails with a message that explains that the tag must be cleared instead |
| 2.6 | Type `/mantle-client ` | Lists `book`, `clear_book_cache` and `sources` |

## 3. Books

| # | Steps | Expected |
|---|---|---|
| 3.1 | Run `/mantle-client book open mantle:test` | The book opens, not blurred. The arrows and the index button work |
| 3.2 | Go through every page | Text, images, items, recipes and structures draw inside the page. No page says that it failed to load |
| 3.3 | Drag a structure page with the mouse | It rotates. Blocks are not black nor inside out |
| 3.4 | Hover over an item in a page | Its tooltip shows over the page |
| 3.5 | Run `/mantle-client book export_images mantle:test` | Images are created, with the same content as in the screen |
| 3.6 | **[Tinkers]** Put a book on a lectern, open it, take it | Opens our screen and not the vanilla one. Taking it returns the same book |

## 4. HUD

| # | Steps | Expected |
|---|---|---|
| 4.1 | In survival run `/attribute @s minecraft:generic.max_health base set 60`, then heal | One row of hearts, with colors for the extra health. Armor does not overlap it |
| 4.2 | Repeat with poison, wither, freezing, absorption and in hardcore | Hearts change as in vanilla |
| 4.3 | Change `heartRenderer` in the client config, restart | The hearts follow the option. With the vanilla option there are several rows |
| 4.4 | **[Tinkers]** Attack with a tool in the offhand | The cooldown indicator shows next to the crosshair or the hotbar, as the vanilla option says |
| 4.5 | **[Tinkers]** Look at a tank or a gauge | A tooltip shows the fluid and its amount |

## 5. Fluids

| # | Steps | Expected |
|---|---|---|
| 5.1 | **[Tinkers]** Stand in the current of a fluid that is not in the water tag | It pushes the player. Hold jump: the player floats up |
| 5.2 | **[Tinkers]** Sprint under the fluid | The player swims, and stops when leaving the fluid |
| 5.3 | **[Tinkers]** Stay under the fluid in survival | Air goes down only in the fluids that drown, then the player takes damage |
| 5.4 | **[Tinkers]** Throw an item in the fluid, and fall in it from 20 blocks | The item floats. The fall does less damage, or none |
| 5.5 | **[Tinkers]** Put the camera in the fluid | Fog and overlay have the color of the fluid |
| 5.6 | **[Tinkers]** Place a boat on water next to the fluid, and stand in water | Water and boats behave as in vanilla |
| 5.7 | **[Tinkers]** Fill and empty a tank with a bucket, a glass bottle and a potion | Amounts match, sounds play, containers come back. Nothing is lost if the tank lacks space |
| 5.8 | **[Tinkers]** Make a zombie follow you around a pool of a molten fluid | It walks around the pool |

## 6. Models

| # | Steps | Expected |
|---|---|---|
| 6.1 | **[Tinkers]** Place retextured blocks (tables made from several woods) | Each one has the texture of its wood, in the world and in the inventory |
| 6.2 | Break one of those blocks and walk over it | Particles have the texture of the wood |
| 6.3 | **[Tinkers]** Place connected glass in a line, a square and a cube | Borders join, with no seams. Removing one block updates the rest |
| 6.4 | **[Tinkers]** Look at colored and glowing items in the hand, on the ground and in a frame | Colors are right, and glowing parts shine in the dark |
| 6.5 | **[Tinkers]** Repeat 6.1 to 6.4 with Sodium installed | Same result |

## 7. Combat and inventory

| # | Steps | Expected |
|---|---|---|
| 7.1 | In survival hit a mob while falling, then sweep a group with a sword | Critical particles and more damage. The sweep hits the group |
| 7.2 | Give yourself an item of the tag `mantle:soulbound` (add it with a data pack) and another one, then die with `keepInventory` false | The soulbound item stays in its slot after respawning, the other one drops |
| 7.3 | Repeat 7.2 with the item as armor and in the offhand | Same slot after respawning |

## 8. Blocks

| # | Steps | Expected |
|---|---|---|
| 8.1 | **[Tinkers]** Place standing, wall and hanging signs, write on them, color and wax them | They draw with their wood, and keep the text after reloading the world |
| 8.2 | **[Tinkers]** Strip a log with an axe | It turns into the stripped log keeping its direction, and the axe loses durability |
| 8.3 | **[Tinkers]** Open a menu of a block, on a dedicated server too | It opens with its content |
| 8.4 | **[Tinkers]** Use planks, doors and signs as fuel | They burn for as long as the vanilla ones |

## 9. Sync

| # | Steps | Expected |
|---|---|---|
| 9.1 | Change `tagPreferences` in the config of a dedicated server and join | `/mantle tags preference` results follow the server. After leaving, the client uses its own config |
| 9.2 | Join a server with the same mods, open JEI and the recipe book | Recipes of Mantle types show, no network errors |
