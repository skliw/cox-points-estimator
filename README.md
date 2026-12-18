# CoX Points Estimator

A RuneLite side panel that estimates the points a Chambers of Xeric raid will produce (Normal, Normal full layout, or Challenge Mode) and turns them into purple chances. Everything lives in the side panel; there are no plugin settings.

## Features
- **Raid size:** participants, alts, and any added scale the leader set on the recruitment board (total scale up to 100). Grubs and kindling follow the accounts in the raid; monster HP and spawns follow the total scale.
- **Layout:** build a Normal layout from monster icons (rooms can repeat, drag to reorder), or load it from the raid you are in. Challenge Mode and Normal (full layout) use the fixed full layout.
- **Room helpers:** grubs to finish Thieving, kindling to free the Ice Demon, lizardman shaman and Skeletal Mystic spawn counts, and a Tightrope rope skip option that adjusts the points.
- **Potions + Food:** overload and other potion sips and food eaten, with the scale-based caps applied.
- **Estimate:** team points with a per-room breakdown, the chance of a purple, the chance of exactly 1, 2, ... purples, each unique's chance in the team (hover for your own odds), Olmlet, and CM dust/kit.
- **Multi-target reference:** how many targets chinchompas and burst/barrage spells hit.
- Sections can be collapsed; inputs are remembered between sessions.

## Sources
- Unique rules and weights (August 2026 update), thieving and potion caps, shaman and mystic spawn tables, Olm phases: [OSRS Wiki](https://oldschool.runescape.wiki/w/Chambers_of_Xeric/Strategies).
- Food points and caps, overload points: community CoX guide.
- Combat room, Olm, Tightrope and Ice Demon point curves are ported from [CoX Assistant](https://github.com/caasssh/cox-assistant) by Cash (BSD-2-Clause), which calibrated them against observed raids.
- Monster icons in `src/main/resources/com/coxpointsestimator/rooms` are resized NPC images from the OSRS Wiki (game art © Jagex).

All values are estimates.

## License
BSD-2-Clause
