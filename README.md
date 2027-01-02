# Sleep in Darkness

[![CurseForge](https://img.shields.io/curseforge/dt/630952?label=CurseForge)](https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness)

**Sleep in Darkness** is a Minecraft mod that introduces a new survival challenge: players must be in a dark enough environment to sleep. This adds a new strategic element to base building and night-time survival.

The mod is designed with maximum compatibility in mind, using Balm for seamless multi-loader support (Fabric, Forge, NeoForge).

## ✨ Features

- 🌌 **Sleep Restriction Based on Light Level**  
  Players can only sleep when their current light level is below a configurable threshold. Torches, lanterns, and other light sources must be avoided to find suitable sleeping spots.

- 🔧 **Configurable Settings**  
  Set the light level threshold in `config/sleep_in_darkness-common.toml` (`maxLightLevel`, 0 to 15). Block light and sky light can also get their own limits (`maxBlockLightLevel` and `maxSkyLightLevel`), for example to allow moonlight but not torches. With `showLightLevelInMessage = true`, the message that says it's too bright also shows the light level and the limit, like *(11/7)*. In multiplayer, the server sends its config to every player who has the mod.

- 😴 **Sleep the Day Away**  
  If your bed is dark enough, like in a room without windows, you can go to bed by day too, and wake up at nightfall. The light limits are the same as at night. It's on by default; set `sleepThroughTheDay = false` to only sleep at night.

- 💬 **Clear Messages**  
  If you can't fall asleep, a message tells you why. For a bed that's only too bright because the sun is still up, it says *It's too bright to fall asleep here until it gets dark*, so you know that waiting is enough. It leaves that out where the time stands still. If a torch, lamp or other block lights up your bed, it names the one that does so the most: *It's too bright to fall asleep here. Light source: Torch*. If other lights are bright enough to keep you awake as well, it says how many: *Light source: Torch, and 2 more*. All of those blocks also sparkle for a moment (the 16 brightest, if there are more), only for you, so you can tell them apart from your other lights. If it's not a block but the sky, it says *Light source: Sky*, or with `moonPhasesMatter` on, *Full moon* or *Moon*.

- 🔍 **Bed Tooltip in Jade and WTHIT**  
  Look at a bed to see whether it's dark enough to sleep in, like *Dark enough to sleep (4/7)* or *Too bright (11/7)*: the light at the bed, then the limit. If a block or the sky makes it too bright, a second line names it, like *Light source: Torch*. If it's only too bright because of the sun, it shows the light the bed will have at night: *Dark enough at night (4/7)*. Where the time stands still, it shows the light there is now instead. With `moonPhasesMatter` on, it also tells you when the moon is what makes it too bright. In the Nether and the End, where beds blow up, there's no tooltip.

- 🔦 **Held Lights (optional)**  
  With `heldLightKeepsYouAwake = true`, a torch, lantern, lava bucket or other light in either hand counts toward the light at your bed. It's off by default; turn it on to match a dynamic lights mod or shaders that light up a held torch.

- 💡 **Light Wakes You Up (optional)**  
  With `lightWakesYouUp = true`, you wake up when a torch, lamp or other block light brightens your bed past the limits while you sleep. Sunlight and moonlight don't wake you. It's off by default.

- 🌕 **Moon Phases (optional)**  
  With `moonPhasesMatter = true`, the moon decides how bright the night is: under the open sky, a bed is at light level 10 at a full moon and 0 at a new moon, instead of always 4. A full moon keeps you awake outdoors and right by a window, unless it rains. `fullMoonLightLevel` makes the moon brighter or dimmer. It's off by default.

- 💚 **Well Rested (optional)**  
  With `wellRested = true`, sleeping through the night in complete darkness, at light level 0, gives you Regeneration for 30 seconds in the morning. Change how dark it has to be with `wellRestedLightLevel`, and how long it lasts with `wellRestedSeconds`. It's off by default.

- 😵 **Restless Nights (optional)**  
  With `restlessNights = true`, sleeping through the night at light level 4 or higher, like under the open sky, gives you Slowness for 30 seconds in the morning. A sleep mask keeps the light out. Change the light level with `restlessNightsLightLevel`, and how long it lasts with `restlessNightsSeconds`. It's off by default.

- 👻 **Phantoms After Restless Nights (optional)**  
  With `phantomsAfterRestlessNights = true`, a restless night doesn't count as rest: after three in a row, phantoms come for you as if you'd stayed up. It works with `restlessNights` on or off, and it's off by default.

- 🎃 **Sleep Masks**  
  Wear a carved pumpkin and you can sleep in any light. The `sleep_in_darkness:sleep_masks` item tag lists what counts as a sleep mask, and data packs can change it.

- 🌍 **Per-Dimension Rules**  
  Beds in the dimensions listed in the `sleep_in_darkness:ignores_light` dimension type tag skip the light check. The tag is empty by default, and a data pack can add vanilla or modded dimensions.

- 🏆 **Five Advancements**  
  Fall asleep in complete darkness, at light level 0, for *Lights Out*, in bright light with a sleep mask on for *Beauty Sleep*, and under the open sky at a new moon for *Under the Stars*. Sleep through a day for *Night Shift*, and get woken up by a light, with `lightWakesYouUp` on, for *Rude Awakening*.

- 🖥️ **Server-Side**  
  Only the server needs it. Players can join without the mod and get its messages and the advancements in English; players who install it as well get the bed tooltip and the messages in their own language.

## 🗓️ Supported Versions

These Minecraft versions get long-term support (**LTS**): new features and bug fixes come out for all of them.

| Minecraft | Branch | Loaders | Support |
| --- | --- | --- | --- |
| 26.4 | [`26.4`](https://github.com/ISenseHostility/SleepInDarkness/tree/26.4) | Fabric, Forge, NeoForge | LTS |
| 26.1.2 | [`26.1.2`](https://github.com/ISenseHostility/SleepInDarkness/tree/26.1.2) | Fabric, Forge, NeoForge | LTS |
| 1.21.1 | [`1.21.1`](https://github.com/ISenseHostility/SleepInDarkness/tree/1.21.1) | Fabric, Forge, NeoForge | LTS |
| 1.20.1 | [`1.20.1`](https://github.com/ISenseHostility/SleepInDarkness/tree/1.20.1) | Fabric, Forge | LTS |

Files for other Minecraft versions stay available, but they don't get updates anymore.

## 🛠️ Compatible Mods

Sleep in Darkness is designed to work well alongside many popular mods that modify sleeping mechanics, world generation, or survival difficulty.

It is fully compatible with:

- 🔗 **Balm** - Used as the multi-loader foundation.
- 🔦 **Mods that adjust world lighting** - Sleep in Darkness reads actual in-game light levels and should not conflict.
- 🌌 **Mods that add new dimensions** - Light level checks work in any dimension, as long as beds are functional. To turn the check off in a dimension, add its dimension type to the `sleep_in_darkness:ignores_light` dimension type tag with a data pack.
- 🔍 **Jade and WTHIT** - Their tooltip on a bed shows whether it's dark enough to sleep in, and which block makes it too bright. So does The One Probe on Forge 1.20.1 and NeoForge 1.21.1. On Forge 1.21.1, Balm doesn't connect to Jade, so Jade doesn't show the line there.
- 🧛 **Vampirism** (Forge 1.20.1, NeoForge 1.21.1 and 26.1.2) - A closed coffin is dark inside, so coffins skip the light check and vampires can sleep in them by day.
- 🔦 **Dynamic lights mods** - Turn on `heldLightKeepsYouAwake` so a torch in your hand keeps you awake, the way it lights up your surroundings.
- 🛏️ **Comforts and Sleep Tight** - Their hammocks skip the light check, so you can nap in them during the day. The `sleep_in_darkness:ignores_light` block tag lists the beds that skip it, and data packs can change it.
- 🎒 **Traveler's Backpack** - Its sleeping bags still need darkness, like the sleeping bags from Comforts.
- ⏳ **Hourglass** (Forge 1.20.1) - It changes how the night passes once players are asleep, so the two work together. Daytime naps, if you allow them in Hourglass, still need a dark bed.
- 🌕 **Enhanced Celestials** - Blood moons and other events that keep you awake still do; both mods' rules apply.
- 💭 **Bad Dreams** - Good dreams need light level 8 or brighter, so set `good.minLight=6` in `config/BadDreams.properties` (or raise `maxLightLevel` to 8 or more) to get them alongside this mod.

If you encounter compatibility issues with a specific mod, please report it via the issue tracker.

## 🗂️ Data Packs

Three tags change where the light check is skipped and what counts as a sleep mask:

- `data/sleep_in_darkness/tags/blocks/ignores_light.json` lists beds that skip it, like hammocks.
- `data/sleep_in_darkness/tags/dimension_type/ignores_light.json` lists dimension types where beds skip it. Empty by default.
- `data/sleep_in_darkness/tags/items/sleep_masks.json` lists the items that work as a sleep mask when you wear them on your head. It holds the carved pumpkin by default.

For example, to skip the check in a modded dimension whose dimension type is `examplemod:sunny_realm` (usually the same id as the dimension), without breaking the tag when that mod isn't installed:

```json
{
  "values": [
    { "id": "examplemod:sunny_realm", "required": false }
  ]
}
```

## 🌐 Translations

The texts are in `common/src/main/resources/assets/sleep_in_darkness/lang`. To add a language, copy `en_us.json` to the game's code for it (like `sv_se.json`), translate the values and open a pull request. Keep every `%s`: the first is the light at the bed, the second the limit. Native speakers haven't checked the current translations, so corrections are welcome too.

The messages also carry their English text as a fallback, so a player whose game doesn't have these files reads English instead of a translation key.

## 🧪 Tests

The light rules are covered by GameTests, Minecraft's built-in automated tests. The tests themselves are in `common/src/gametest`, and each loader hooks them up in `<loader>/src/gametest`. Run them with a game test server for one loader:

```bash
./gradlew :fabric:runGameTestServer
```

Swap `fabric` for `forge` or `neoforge`. The server starts, runs every test and stops, and the task fails if a test does. The `gametest` workflow runs them for every loader on each push to a version branch and on each pull request, and a release is only published once they pass.
