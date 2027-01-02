<div align="center">

<img src="branding/banner.gif" alt="Sleep in Darkness" width="100%">

[![CurseForge downloads](https://img.shields.io/curseforge/dt/630952?style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&labelColor=1a1642&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness)
[![Latest release](https://img.shields.io/github/v/tag/ISenseHostility/SleepInDarkness?style=for-the-badge&label=Release&labelColor=1a1642&color=8f80ff)](https://github.com/ISenseHostility/SleepInDarkness/tags)
[![Minecraft LTS: 1.20.1, 1.21.1, 26.1.2, 26.4](https://img.shields.io/badge/Minecraft%20LTS-1.20.1%20%7C%201.21.1%20%7C%2026.1.2%20%7C%2026.4-8f80ff?style=for-the-badge&labelColor=1a1642)](#supported-versions)
[![License: MIT](https://img.shields.io/badge/License-MIT-8f80ff?style=for-the-badge&labelColor=1a1642)](LICENSE)

<a href="https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<br>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/balm"><img src="branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>

[Features](#features) · [How it works](#how-it-works) · [Installation](#installation) · [Supported versions](#supported-versions) · [Configuration](#configuration) · [Building](#building-from-source) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**Sleep in Darkness** is a small Minecraft mod with one rule: **you can only fall asleep where it's dark.** If the light level at your bed is above a configurable limit, you stay awake and get a message telling you it's too bright.

It's a light touch on survival that changes how you build. Your well-lit base suddenly needs a proper bedroom, and that bed you dropped next to a torch on the road won't do any more.

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

- **🌑 Darkness-based sleeping:** the light level at your bed has to be at or below a limit (7 by default), otherwise you stay awake.
- **🔦 Every light counts:** torches, lanterns, glowstone, lava and modded light sources all count, because the mod reads the game's real light level.
- **💬 Clear feedback:** a red *"It's too bright to fall asleep here"* message tells you exactly why you can't sleep. If a block lights up your bed, it names it too, like *Light source: Torch*, and makes it sparkle for a moment, so you know what to take away. If more lights are too bright, it counts them, like *Light source: Torch, and 2 more*, and they all sparkle. If it's the sky, it says *Light source: Sky* or *Full moon*. If your bed is only too bright because the sun is still up, it adds *until it gets dark*, so you know to wait. Turn on `showLightLevelInMessage` to see the light level in it too.
- **⚙️ Your rules:** one light limit for everything, plus optional separate limits for block light and sky light, each from 0 (pitch black) to 15 (sleep anywhere).
- **😴 Sleep the day away:** if your bed is dark enough, like in a room without windows, you can go to bed by day too, and wake up at nightfall. Turn off `sleepThroughTheDay` to keep sleeping for the night.
- **🔍 Bed tooltip:** with Jade or WTHIT, look at a bed to see whether it's dark enough to sleep in, like *Dark enough to sleep (4/7)*. If a block or the sky makes it too bright, it names that. If it's only too bright because of the sun, it tells you whether the bed will be dark enough at night.
- **🔦 Held lights (optional):** turn on `heldLightKeepsYouAwake` and a torch, lantern or lava bucket in your hand keeps you awake too, just like with a dynamic lights mod.
- **💡 Light wakes you up (optional):** turn on `lightWakesYouUp` and a torch or lamp that lights up your bed while you sleep wakes you.
- **🌕 Moon phases (optional):** turn on `moonPhasesMatter` and the moon decides how bright the night is. A full moon keeps you awake outdoors and right by a window, and under a new moon the open sky is completely dark.
- **💚 Well rested (optional):** turn on `wellRested` and a full night in complete darkness gives you Regeneration for 30 seconds in the morning.
- **😵 Restless nights (optional):** turn on `restlessNights` and a night in a bed that's only just dark enough, like one under the open sky, leaves you with Slowness for 30 seconds in the morning.
- **👻 Phantoms after restless nights (optional):** turn on `phantomsAfterRestlessNights` and a restless night doesn't count as rest. Three in a row, and phantoms come for you as if you'd stayed up.
- **🎃 Sleep masks:** wear a carved pumpkin and you can sleep in any light. Data packs can turn other items into sleep masks.
- **🌍 Per-dimension rules:** a dimension type tag turns the light check off in the dimensions you choose, modded ones included.
- **🏆 Five advancements:** fall asleep in complete darkness, at light level 0, for *Lights Out*, in bright light with a sleep mask on for *Beauty Sleep*, and under the open sky at a new moon for *Under the Stars*. Sleep through a day for *Night Shift*, and get woken up by a light, with `lightWakesYouUp` on, for *Rude Awakening*.
- **🖥️ Server-side:** only the server needs it. Players can join without it and get its messages in English.
- **🌐 Translated:** English, German, Spanish, French, Italian, Japanese, Korean, Dutch, Polish, Brazilian Portuguese, Russian, Turkish, Ukrainian and Chinese, with English fallback text for players who don't have the translations.
- **🛏️ Plays fair with vanilla:** the usual rules still apply, by day as well: monsters nearby keep you awake, and enough players have to be asleep to skip the time.
- **🪶 Lightweight:** no new blocks, items or world generation, so it's safe to add to an existing world.
- **🌐 Multi-loader:** one codebase for Fabric, Forge and NeoForge, built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm).

<a name="how-it-works"></a>
<img src="branding/headers/how-it-works.gif" alt="How it works" width="100%">

When a player tries to sleep, the mod reads the light level at the bed: the brighter of the block light (torches, lamps, lava…) and the sky light at that spot. If it's above `maxLightLevel`, the attempt is cancelled with a message. Block light and sky light can also get limits of their own (`maxBlockLightLevel` and `maxSkyLightLevel`), so a server can, for example, allow moonlight but not torches.

With Jade or WTHIT installed, looking at a bed shows the same check: *Dark enough to sleep (4/7)* or *Too bright (11/7)*, with the light at the bed first and the limit second. The server sends its config to every player who has the mod, so the tooltip uses the server's limits. By day, sunlight makes most beds near a window too bright, so until the sun is down the tooltip shows the light such a bed will have at night instead: *Dark enough at night (4/7)*. Where the time stands still, it shows the light there is now instead. With `moonPhasesMatter` on, it also tells you when it's the moon that makes a bed too bright, like *Too bright under a full moon (10/7)*. In the Nether and the End, where beds blow up, there's nothing to show.

By day, the sunlight that reaches your bed counts in full. If that makes it too bright, but the bed will be dark enough at night, the message says so: *It's too bright to fall asleep here until it gets dark*. It leaves that out where the time stands still. If it's dark enough even by day, you can go to bed, and once enough players are asleep, the game skips to nightfall instead of the next morning. If the others stay up, you sleep on until nightfall, or until you get up. Going to bed at sunset or during a thunderstorm takes you to the morning, as usual.

If a torch, lamp or other block is what makes your bed too bright, the message names the one that lights it up the most: *It's too bright to fall asleep here. Light source: Torch*. The message you get when a light wakes you up, with `lightWakesYouUp` on, does the same, and so does the bed tooltip, on a second line. If other lights are bright enough to keep you awake as well, the messages say how many: *Light source: Torch, and 2 more*. When you get one of the messages, all of those blocks also sparkle for a moment (the 16 brightest, if there are more), so you can tell them apart from your other lights. Only you see that.

If it's not a block but the light from the sky that keeps you awake, the message says *Light source: Sky*. With `moonPhasesMatter` on, it says *Full moon* or *Moon* when that's what makes the night too bright. The bed tooltip names the sky too.

The check only decides whether you fall asleep. Trying to sleep in a bright bed still makes it your respawn point.

<img src="branding/light-levels.gif" alt="Light levels 0 to 7 let you sleep, 8 to 15 are too bright" width="100%">

> [!TIP]
> A torch gives off light level 14, and light drops by one for every block it travels. With the default limit, keep your bed at least **7 blocks** away from a torch (8 from a lantern or glowstone). The F3 debug screen shows the light level where you're standing.

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

Download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness) and put it in your `mods` folder together with its dependencies:

| Loader | Also needs |
| --- | --- |
| [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| [Forge](https://files.minecraftforge.net/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| [NeoForge](https://neoforged.net/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |

For multiplayer, only the server needs it. Players without the mod can still join: the server does the light check, and they get its messages and the advancements in English. Players who install it as well get the Jade and WTHIT bed tooltip and the messages in their own language.

<a name="supported-versions"></a>
<img src="branding/headers/supported-versions.gif" alt="Supported versions" width="100%">

The newest Minecraft version and the long-term support (**LTS**) versions all get new features and bug fixes.

| Minecraft | Branch | Fabric | Forge | NeoForge | Support |
| --- | --- | :---: | :---: | :---: | --- |
| 26.4.1 | [`latest`](https://github.com/ISenseHostility/SleepInDarkness/tree/latest) | ✅ | ✅ | ✅ | Latest |
| 26.4 | [`26.4`](https://github.com/ISenseHostility/SleepInDarkness/tree/26.4) | ✅ | ✅ | ✅ | LTS |
| 26.1.2 | [`26.1.2`](https://github.com/ISenseHostility/SleepInDarkness/tree/26.1.2) | ✅ | ✅ | ✅ | LTS |
| 1.21.1 | [`1.21.1`](https://github.com/ISenseHostility/SleepInDarkness/tree/1.21.1) | ✅ | ✅ | ✅ | LTS |
| 1.20.1 | [`1.20.1`](https://github.com/ISenseHostility/SleepInDarkness/tree/1.20.1) | ✅ | ✅ | | LTS |

Files for other Minecraft versions stay available, but they don't get updates anymore.

<a name="configuration"></a>
<img src="branding/headers/configuration.gif" alt="Configuration" width="100%">

The config file is created the first time you start the game, at `config/sleep_in_darkness-common.toml`:

```toml
# The brightest light level a bed may be in for you to fall asleep, from 0 to 15. This counts block light and sky light, whichever is brighter. 0 needs complete darkness and 15 turns this limit off.
maxLightLevel = 7
# The brightest block light (torches, lanterns, lava...) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.
maxBlockLightLevel = 15
# The brightest sky light (sunlight and moonlight) a bed may be in, from 0 to 15. It applies on top of maxLightLevel. 15 turns this limit off.
maxSkyLightLevel = 15
# Whether you can also go to bed by day, if it's dark enough at your bed, like in a room without windows. You sleep until nightfall. The light limits are the same as at night.
sleepThroughTheDay = true
# Whether a light you hold in either hand, like a torch or a lantern, counts toward the light level at your bed, the way a dynamic lights mod lights up your surroundings.
heldLightKeepsYouAwake = false
# Whether light wakes you up: if block light (torches, lanterns, lava...) brightens your bed past the limits while you sleep, you wake up. Sunlight and moonlight don't wake you.
lightWakesYouUp = false
# Whether the phase of the moon changes how bright the night is. Under the open sky, a bed is at light level 10 at a full moon (or what fullMoonLightLevel says) and 0 at a new moon, instead of always 4. Rain hides the moon.
moonPhasesMatter = false
# How bright the full moon is with moonPhasesMatter on: the light level of a bed under the open sky, from 0 to 15. The other phases of the moon follow it.
fullMoonLightLevel = 10
# Whether you wake up well rested, with Regeneration, after you sleep through the night in complete darkness.
wellRested = false
# The brightest light level a bed may be in for wellRested, from 0 to 15. 0 needs complete darkness.
wellRestedLightLevel = 0
# How long the Regeneration from wellRested lasts, in seconds.
wellRestedSeconds = 30
# Whether you sleep badly in a bed that's only just dark enough, like one under the open sky on a usual night, and wake up with Slowness. A sleep mask keeps the light out.
restlessNights = false
# The light level at your bed that makes a night restless, from 0 to 15. This counts for restlessNights and phantomsAfterRestlessNights. A usual night under the open sky is 4.
restlessNightsLightLevel = 4
# How long the Slowness from restlessNights lasts, in seconds.
restlessNightsSeconds = 30
# Whether a restless night doesn't count as rest, so phantoms come for you after three of them in a row, as if you'd stayed up. It works with restlessNights on or off. A sleep mask keeps the light out.
phantomsAfterRestlessNights = false
# Whether the message that says it's too bright also shows the light level at your bed and the limit, like "It's too bright to fall asleep here (11/7)".
showLightLevelInMessage = false
```

| Option | Default | Range | What it does |
| --- | --- | --- | --- |
| `maxLightLevel` | `7` | `0` to `15` | The brightest light level a bed may be in for you to fall asleep, counting block light and sky light, whichever is brighter. Lower is stricter: `0` needs complete darkness, `15` turns this limit off. |
| `maxBlockLightLevel` | `15` | `0` to `15` | The brightest block light (torches, lanterns, lava, glowing blocks from other mods) a bed may be in. `15` turns this limit off. |
| `maxSkyLightLevel` | `15` | `0` to `15` | The brightest sky light a bed may be in. It's dimmed for the time of day and the weather, so under the open sky at night it's about 4, unless `moonPhasesMatter` is on. `15` turns this limit off. |
| `sleepThroughTheDay` | `true` | `true` or `false` | Whether you can also go to bed by day, if it's dark enough at your bed, like in a room without windows. You sleep until nightfall. The light limits are the same as at night, and a sleep mask helps by day too. Once enough players are asleep, the day is skipped for everyone, so think about turning this off on a server where one sleeper is enough. Beds and dimensions that skip the light check keep their own bedtimes. With it off, you can only sleep at night and during thunderstorms, like without the mod. |
| `heldLightKeepsYouAwake` | `false` | `true` or `false` | Whether a light in either hand counts toward the light at your bed, as block light as bright as the held block would give off (14 for a torch, 15 for a lantern or a lava bucket). Turn it on in packs with a dynamic lights mod, or if your shaders light up a held torch. |
| `lightWakesYouUp` | `false` | `true` or `false` | Whether you wake up when block light brightens your bed past the limits while you sleep, for example because someone places a torch or switches on a lamp. Sunlight and moonlight don't wake you, and neither does any light while you wear a sleep mask. |
| `moonPhasesMatter` | `false` | `true` or `false` | Whether the phase of the moon changes how bright the night is. Under the open sky, a bed is at light level 10 at a full moon, 8 on the nights right before and after it, 5 at a half moon, 3 at a crescent and 0 at a new moon, instead of always 4. Rain hides the moon, so a rainy night is never brighter than 4, and it isn't more restless than usual either. |
| `fullMoonLightLevel` | `10` | `0` to `15` | How bright the full moon is with `moonPhasesMatter` on: the light level of a bed under the open sky. The other phases follow it: with `7`, it's 6 on the nights around the full moon, 4 at a half moon, 2 at a crescent and still 0 at a new moon. With the default `maxLightLevel`, you can sleep under a full moon at `7` or lower. |
| `wellRested` | `false` | `true` or `false` | Whether you wake up with Regeneration after you sleep through the night in complete darkness. Getting up before the morning doesn't count, and wearing a sleep mask in a bright bed doesn't either. |
| `wellRestedLightLevel` | `0` | `0` to `15` | The brightest light level a bed may be in for `wellRested`. `0` needs complete darkness. A restless night never leaves you well rested, as long as `restlessNights` or `phantomsAfterRestlessNights` is on. |
| `wellRestedSeconds` | `30` | `0` or more | How long the Regeneration from `wellRested` lasts, in seconds. |
| `restlessNights` | `false` | `true` or `false` | Whether you wake up with Slowness after you sleep through the night in a bed that's only just dark enough, like one under the open sky on a usual night. Getting up before the morning doesn't count, a sleep mask keeps the light out, and beds and dimensions that skip the light check always give you a good night's sleep. |
| `restlessNightsLightLevel` | `4` | `0` to `15` | The light level at your bed that makes a night restless, for `restlessNights` and `phantomsAfterRestlessNights`. A usual night under the open sky is 4, so with `5` you sleep well outdoors. |
| `restlessNightsSeconds` | `30` | `0` or more | How long the Slowness from `restlessNights` lasts, in seconds. |
| `phantomsAfterRestlessNights` | `false` | `true` or `false` | Whether a restless night doesn't count as rest. The game sends phantoms once you haven't slept for three days, and with this on, nights in a bed at `restlessNightsLightLevel` or brighter count toward that as if you'd stayed up. One good night's sleep starts the count again. It works with `restlessNights` on or off, a sleep mask keeps the light out, and beds and dimensions that skip the light check always count as rest. |
| `showLightLevelInMessage` | `false` | `true` or `false` | Whether the message that says it's too bright also shows the light level at your bed and the limit, like *It's too bright to fall asleep here (11/7)*. |

A bed has to stay within all three limits. A light level outside 0 to 15 counts as the nearest end, so `-1` works like `0` and `20` like `15`.

- **Moonlight is fine, torches aren't:** set `maxBlockLightLevel = 0`. You can sleep under the stars, but no torchlight may reach your bed.
- **Torches are fine, the open sky isn't:** set `maxLightLevel = 15` and `maxSkyLightLevel = 0`. You have to sleep indoors, away from open windows and doors, but a lit bedroom is fine. Sky light shines through glass, so a glass roof counts as open sky.

**Data packs** can change where the light check is skipped and what counts as a sleep mask, through three tags:

- `data/sleep_in_darkness/tags/block/ignores_light.json` lists beds that skip it, like hammocks and coffins (`tags/blocks/` on 1.20.1).
- `data/sleep_in_darkness/tags/dimension_type/ignores_light.json` lists dimension types where beds skip it. It's empty by default.
- `data/sleep_in_darkness/tags/item/sleep_masks.json` lists the items that work as a sleep mask when you wear them on your head. It holds the carved pumpkin by default (`tags/items/` on 1.20.1).

For example, to skip the check in a modded dimension whose dimension type is `examplemod:sunny_realm` (usually the same id as the dimension), without breaking the tag when that mod isn't installed:

```json
{
  "values": [
    { "id": "examplemod:sunny_realm", "required": false }
  ]
}
```

<a name="compatibility"></a>
<img src="branding/headers/compatibility.gif" alt="Compatibility" width="100%">

- **Lighting mods:** the mod uses the game's own light values, so blocks from other mods that give off light count automatically.
- **Dimensions:** the light check works in any dimension where beds work. To turn it off in a dimension, add its dimension type to the `sleep_in_darkness:ignores_light` dimension type tag (see [Configuration](#configuration)).
- **Jade and WTHIT:** their tooltip on a bed shows whether it's dark enough to sleep in, and what makes it too bright. So does The One Probe on Forge 1.20.1 and NeoForge 1.21.1. On Forge 1.21.1, Balm doesn't connect to Jade, so Jade doesn't show the line there.
- **Dynamic lights mods:** turn on `heldLightKeepsYouAwake` so the torch in your hand keeps you awake, the same way it lights up the room.
- **Other sleep mods:** Sleep in Darkness only adds a check at the point where each loader lets other mods refuse sleep, and doesn't replace vanilla sleeping, so it generally gets along with mods that change what happens once you're asleep.
- **Vampirism** (Forge 1.20.1, NeoForge 1.21.1 and 26.1.2): a closed coffin is dark inside, so coffins skip the light check and vampires can sleep in them by day.
- **Traveler's Backpack:** its sleeping bags still need darkness, like any bed.
- **Hourglass** (Forge 1.20.1): it changes how the night passes once players are asleep, so the two work together. If you allow daytime naps in Hourglass, they still need a dark bed.
- **Enhanced Celestials:** blood moons and other events that keep you awake still do; both mods' rules apply.
- **Hammocks from Comforts and Sleep Tight:** hammocks are for napping during the day, so they skip the light check. Sleeping bags and ordinary beds still need darkness. The beds that skip the check are listed in the `sleep_in_darkness:ignores_light` block tag, so a data pack can add beds from other mods or take the hammocks out.
- **Bad Dreams:** works alongside it, but Bad Dreams only gives good dreams in beds at light level 8 or brighter, which Sleep in Darkness doesn't allow by default, so you'd only get nightmares. To get both, set `good.minLight=6` in `config/BadDreams.properties` (on the older NeoForge 1.21.1 build of Bad Dreams, set `GoodDreamLightLevel` to `6` in `config/BadDreamsConfig.toml`), or raise `maxLightLevel` to 8 or more.

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/SleepInDarkness/issues).

<a name="building-from-source"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

You'll need the JDK version set as `java_version` in [`gradle.properties`](gradle.properties): 25 for 26.x, 21 for 1.21.1 and 17 for 1.20.1.

```bash
git clone https://github.com/ISenseHostility/SleepInDarkness.git
cd SleepInDarkness
./gradlew build
```

The jars end up in `fabric/build/libs`, `forge/build/libs` and `neoforge/build/libs`.

**Branches:** older Minecraft versions each have their own branch (`1.20.1` … `26.4`). The default branch, `latest`, builds the newest one, 26.4.1. The LTS branches are listed under [Supported versions](#supported-versions).

**Tests:** the light rules are covered by GameTests, Minecraft's built-in automated tests. Run them on a game test server for one loader:

```bash
./gradlew :fabric:runGameTestServer
```

Swap `fabric` for `forge` or `neoforge`. The server starts, runs every test and stops, and the task fails if a test does. The [`gametest`](.github/workflows/gametest.yml) workflow runs them for every loader on each push to a version branch and on each pull request, and a release is only published once they pass.

**Project layout**

| Path | What's in it |
| --- | --- |
| [`common/`](common) | Shared code: the light check, the bed tooltip, the config and the translations |
| [`fabric/`](fabric) | Fabric entrypoint, hooked into `EntitySleepEvents.ALLOW_SLEEPING`, with mixins for sleeping by day |
| [`forge/`](forge) | Forge entrypoint, with a mixin into `Player#startSleepInBed`, since `PlayerSleepInBedEvent` fires before the bed becomes the respawn point |
| [`neoforge/`](neoforge) | NeoForge entrypoint, hooked into `CanPlayerSleepEvent` |
| [`common/src/gametest/`](common/src/gametest) | The GameTests, shared by every loader |
| `<loader>/src/gametest/` | Registers the GameTests with each loader |
| [`branding/`](branding) | Logo, banners, headers and badges, rendered from code |

**Translations:** the texts are in [`common/src/main/resources/assets/sleep_in_darkness/lang`](common/src/main/resources/assets/sleep_in_darkness/lang). To add a language, copy `en_us.json` to the game's code for it (like `sv_se.json`), translate the values and open a pull request. Keep every `%s`: the first is the light at the bed, the second the limit. Native speakers haven't checked the current translations, so corrections are welcome too. On 1.20.1 and 1.21.1, the config screen keys start with `config.sleep_in_darkness.` instead of `sleep_in_darkness.configuration.`.

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Bugs, crashes and ideas go to the [issue tracker](https://github.com/ISenseHostility/SleepInDarkness/issues). The bug report form asks for what's needed, like your Minecraft version, mod loader and a log if something crashed.

Sleep in Darkness is © 2025 ISenseHostility, under the [MIT License](LICENSE).

<img src="branding/footer.gif" alt="Sweet dreams" width="100%">
