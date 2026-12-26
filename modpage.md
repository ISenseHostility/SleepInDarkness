<p align="center"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/banner.png" alt="Sleep in Darkness" width="100%"></p>

<p align="center">
<a href="https://fabricmc.net/use/"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://modrinth.com/mod/balm"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>
<a href="https://github.com/ISenseHostility/SleepInDarkness"><img src="https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/badges/github.png" alt="Source on GitHub" height="40"></a>
</p>

<p align="center"><b>Sunlight? Torches? Forget it. Only pure darkness lets you snooze!</b></p>

**Sleep in Darkness** adds one small rule to Minecraft that changes how you build: **you can only fall asleep where it's dark.** A bed in a brightly lit room is no longer a bed you can use. Snuff out the torches, move the lanterns, and turn your bedroom into a proper place to rest.

![Features](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/features.png)

- **🌑 Darkness-based sleeping:** the light level at your bed has to be at or below a limit (7 by default), otherwise you stay awake.
- **🔦 Every light counts:** torches, lanterns, glowstone, lava and modded light sources all count, because the mod reads the game's real light level.
- **💬 Clear feedback:** a red *"It's too bright to fall asleep here"* message tells you exactly why you can't sleep. Turn on `showLightLevelInMessage` to see the light level in it too.
- **⚙️ Your rules:** one light limit for everything, plus optional separate limits for block light and sky light, each from 0 (pitch black) to 15 (sleep anywhere).
- **😴 Sleep the day away:** if your bed is dark enough, like in a room without windows, you can go to bed by day too, and wake up at nightfall. Turn off `sleepThroughTheDay` to keep sleeping for the night.
- **🔍 Bed tooltip:** with Jade or WTHIT, look at a bed to see whether it's dark enough to sleep in, like *Dark enough to sleep (4/7)*. If it's only too bright because of the sun, it tells you whether the bed will be dark enough at night.
- **🔦 Held lights (optional):** turn on `heldLightKeepsYouAwake` and a torch or lantern in your hand keeps you awake too, just like with a dynamic lights mod.
- **💡 Light wakes you up (optional):** turn on `lightWakesYouUp` and a torch or lamp that lights up your bed while you sleep wakes you.
- **🌕 Moon phases (optional):** turn on `moonPhasesMatter` and the moon decides how bright the night is. A full moon keeps you awake outdoors and right by a window, and under a new moon the open sky is completely dark.
- **💚 Well rested (optional):** turn on `wellRested` and a full night in complete darkness gives you Regeneration for 30 seconds in the morning.
- **😵 Restless nights (optional):** turn on `restlessNights` and a night in a bed that's only just dark enough, like one under the open sky, leaves you with Slowness for 30 seconds in the morning.
- **👻 Phantoms after restless nights (optional):** turn on `phantomsAfterRestlessNights` and a restless night doesn't count as rest. Three in a row, and phantoms come for you as if you'd stayed up.
- **🎃 Sleep masks:** wear a carved pumpkin and you can sleep in any light. Data packs can turn other items into sleep masks.
- **🌍 Per-dimension rules:** a dimension type tag turns the light check off in the dimensions you choose, modded ones included.
- **🏆 Five advancements:** fall asleep in complete darkness, at light level 0, for *Lights Out*, in bright light with a sleep mask on for *Beauty Sleep*, and under the open sky at a new moon for *Under the Stars*. Sleep through a day for *Night Shift*, and get woken up by a light, with `lightWakesYouUp` on, for *Rude Awakening*.
- **🖥️ Server-side:** only the server needs it. Players can join without it and get its messages in English.
- **🌐 Translated:** English, German, Spanish, French, Italian, Japanese, Korean, Dutch, Polish, Brazilian Portuguese, Russian, Turkish, Ukrainian and Chinese.
- **🛏️ Plays fair with vanilla:** the usual rules still apply, by day as well: monsters nearby keep you awake, and enough players have to be asleep to skip the time.
- **🪶 Lightweight:** no new blocks, items or world generation, so it's safe to add to an existing world.
- **🌐 Multi-loader:** available for Fabric, Forge and NeoForge, powered by Balm.

![How it works](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/how-it-works.png)

When you try to sleep, the mod looks up the light level at your bed: the brighter of the block light (torches, lamps, lava…) and the sky light at that spot. If it's above the configured limit, you won't fall asleep. Block light and sky light can also get limits of their own, so you can, for example, allow moonlight but not torches.

With Jade or WTHIT installed, looking at a bed shows the same check: *Dark enough to sleep (4/7)* or *Too bright (11/7)*, with the light at the bed first and the limit second. By day, sunlight makes most beds near a window too bright, so until the sun is down the tooltip shows the light such a bed will have at night instead: *Dark enough at night (4/7)*. With `moonPhasesMatter` on, it also tells you when it's the moon that makes a bed too bright, like *Too bright under a full moon (10/7)*.

By day, the sunlight that reaches your bed counts in full. If it's still dark enough, you can go to bed, and once enough players are asleep, the game skips to nightfall instead of the next morning. If the others stay up, you sleep on until nightfall, or until you get up. Going to bed at sunset or during a thunderstorm takes you to the morning, as usual.

The check only decides whether you fall asleep. Trying to sleep in a bright bed still makes it your respawn point.

![Light levels 0 to 7 let you sleep, 8 to 15 are too bright](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/light-levels.png)

**Tips for a good night's rest**

- A torch gives off light level 14, and light drops by one for every block it travels. With the default limit, keep your bed at least **7 blocks** away from a torch (8 from a lantern or glowstone).
- Light your base, then build a separate dark bedroom. Doors and walls are your friends.
- The F3 debug screen shows the light level where you're standing.

![Installation](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/installation.png)

1. Install [Fabric](https://fabricmc.net/use/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Download [**Balm**](https://modrinth.com/mod/balm) (required on every loader) and, on Fabric, [**Fabric API**](https://modrinth.com/mod/fabric-api).
3. Put Sleep in Darkness and its dependencies in your `mods` folder.
4. Playing multiplayer? Only the server needs it. Players can join without it, or install it too for the bed tooltip and messages in their own language.

![Supported versions](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/supported-versions.png)

The newest Minecraft version and the long-term support (**LTS**) versions all get new features and bug fixes.

| Minecraft | Fabric | Forge | NeoForge | Support |
| --- | :---: | :---: | :---: | --- |
| 26.4.1 | ✅ | ✅ | ✅ | Latest |
| 26.4 | ✅ | ✅ | ✅ | LTS |
| 26.1.2 | ✅ | ✅ | ✅ | LTS |
| 1.21.1 | ✅ | ✅ | ✅ | LTS |
| 1.20.1 | ✅ | ✅ | | LTS |

Files for other Minecraft versions stay available, but they don't get updates anymore.

![Configuration](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/configuration.png)

The config file is created the first time you start the game, at `config/sleep_in_darkness-common.toml`.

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
| `maxLightLevel` | 7 | 0 to 15 | The brightest light level a bed may be in for you to fall asleep, counting block light and sky light, whichever is brighter. Lower is stricter: `0` needs complete darkness, `15` turns this limit off. |
| `maxBlockLightLevel` | 15 | 0 to 15 | The brightest block light (torches, lanterns, lava, glowing blocks from other mods) a bed may be in. `15` turns this limit off. |
| `maxSkyLightLevel` | 15 | 0 to 15 | The brightest sky light a bed may be in. It's dimmed for the time of day and the weather, so under the open sky at night it's about 4, unless `moonPhasesMatter` is on. `15` turns this limit off. |
| `sleepThroughTheDay` | true | true or false | Whether you can also go to bed by day, if it's dark enough at your bed, like in a room without windows. You sleep until nightfall. The light limits are the same as at night, and a sleep mask helps by day too. Once enough players are asleep, the day is skipped for everyone, so think about turning this off on a server where one sleeper is enough. Beds and dimensions that skip the light check keep their own bedtimes. With it off, you can only sleep at night and during thunderstorms, like without the mod. |
| `heldLightKeepsYouAwake` | false | true or false | Whether a light in either hand counts toward the light at your bed, as block light as bright as the held block would give off (14 for a torch, 15 for a lantern). Turn it on in packs with a dynamic lights mod, or if your shaders light up a held torch. |
| `lightWakesYouUp` | false | true or false | Whether you wake up when block light brightens your bed past the limits while you sleep, for example because someone places a torch or switches on a lamp. Sunlight and moonlight don't wake you, and neither does any light while you wear a sleep mask. |
| `moonPhasesMatter` | false | true or false | Whether the phase of the moon changes how bright the night is. Under the open sky, a bed is at light level 10 at a full moon, 8 on the nights right before and after it, 5 at a half moon, 3 at a crescent and 0 at a new moon, instead of always 4. Rain hides the moon, so a rainy night is never brighter than 4. |
| `fullMoonLightLevel` | 10 | 0 to 15 | How bright the full moon is with `moonPhasesMatter` on: the light level of a bed under the open sky. The other phases follow it: with `7`, it's 6 on the nights around the full moon, 4 at a half moon, 2 at a crescent and still 0 at a new moon. With the default `maxLightLevel`, you can sleep under a full moon at `7` or lower. |
| `wellRested` | false | true or false | Whether you wake up with Regeneration after you sleep through the night in complete darkness. Getting up before the morning doesn't count, and wearing a sleep mask in a bright bed doesn't either. |
| `wellRestedLightLevel` | 0 | 0 to 15 | The brightest light level a bed may be in for `wellRested`. `0` needs complete darkness. A restless night never leaves you well rested, as long as `restlessNights` or `phantomsAfterRestlessNights` is on. |
| `wellRestedSeconds` | 30 | 0 or more | How long the Regeneration from `wellRested` lasts, in seconds. |
| `restlessNights` | false | true or false | Whether you wake up with Slowness after you sleep through the night in a bed that's only just dark enough, like one under the open sky on a usual night. Getting up before the morning doesn't count, a sleep mask keeps the light out, and beds and dimensions that skip the light check always give you a good night's sleep. |
| `restlessNightsLightLevel` | 4 | 0 to 15 | The light level at your bed that makes a night restless, for `restlessNights` and `phantomsAfterRestlessNights`. A usual night under the open sky is 4, so with `5` you sleep well outdoors. |
| `restlessNightsSeconds` | 30 | 0 or more | How long the Slowness from `restlessNights` lasts, in seconds. |
| `phantomsAfterRestlessNights` | false | true or false | Whether a restless night doesn't count as rest. The game sends phantoms once you haven't slept for three days, and with this on, nights in a bed at `restlessNightsLightLevel` or brighter count toward that as if you'd stayed up. One good night's sleep starts the count again. It works with `restlessNights` on or off, a sleep mask keeps the light out, and beds and dimensions that skip the light check always count as rest. |
| `showLightLevelInMessage` | false | true or false | Whether the message that says it's too bright also shows the light level at your bed and the limit, like *It's too bright to fall asleep here (11/7)*. |

A bed has to stay within all three limits. A light level outside 0 to 15 counts as the nearest end, so `-1` works like `0` and `20` like `15`.

On a server, the server's config applies, and the server sends it to every player who has the mod so their bed tooltip shows the same limits.

**Examples**

- **Moonlight is fine, torches aren't:** set `maxBlockLightLevel = 0`. You can sleep under the stars, but no torchlight may reach your bed.
- **Torches are fine, the open sky isn't:** set `maxLightLevel = 15` and `maxSkyLightLevel = 0`. You have to sleep indoors, away from open windows and doors, but a lit bedroom is fine. Sky light shines through glass, so a glass roof counts as open sky.

![Compatibility](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/compatibility.png)

- **Lighting mods:** the mod uses the game's own light values, so blocks from other mods that give off light count automatically.
- **Dimensions:** the light check works in any dimension where beds work. To turn it off in a dimension, add its dimension type to the `sleep_in_darkness:ignores_light` dimension type tag with a data pack (`data/sleep_in_darkness/tags/dimension_type/ignores_light.json`). It's empty by default and takes modded dimension types too.
- **Jade and WTHIT:** their tooltip on a bed shows whether it's dark enough to sleep in. So does The One Probe on Forge 1.20.1 and NeoForge 1.21.1. On Forge 1.21.1, Balm doesn't connect to Jade, so Jade doesn't show the line there.
- **Dynamic lights mods:** turn on `heldLightKeepsYouAwake` so the torch in your hand keeps you awake, the same way it lights up the room.
- **Other sleep mods:** Sleep in Darkness only adds a check, it doesn't replace vanilla sleeping, so it generally gets along with mods that change what happens once you're asleep.
- **Vampirism** (Forge 1.20.1, NeoForge 1.21.1 and 26.1.2): a closed coffin is dark inside, so coffins skip the light check and vampires can sleep in them by day.
- **Traveler's Backpack:** its sleeping bags still need darkness, like any bed.
- **Hourglass** (Forge 1.20.1): it changes how the night passes once players are asleep, so the two work together. If you allow daytime naps in Hourglass, they still need a dark bed.
- **Enhanced Celestials:** blood moons and other events that keep you awake still do; both mods' rules apply.
- **Hammocks from Comforts and Sleep Tight:** hammocks are for napping during the day, so they skip the light check. Sleeping bags and ordinary beds still need darkness. The beds that skip the check are listed in the `sleep_in_darkness:ignores_light` block tag, so a data pack can add beds from other mods or take the hammocks out.
- **Bad Dreams:** works alongside it, but Bad Dreams only gives good dreams in beds at light level 8 or brighter, which Sleep in Darkness doesn't allow by default, so you'd only get nightmares. To get both, set `good.minLight=6` in `config/BadDreams.properties` (on the older NeoForge 1.21.1 build of Bad Dreams, set `GoodDreamLightLevel` to `6` in `config/BadDreamsConfig.toml`), or raise `maxLightLevel` to 8 or more.

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/SleepInDarkness/issues).

![FAQ](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/faq.png)

**Does this replace the vanilla sleeping rules?**<br>
No. It still has to be night (or a thunderstorm) and there can't be monsters nearby. Sleep in Darkness only adds the light check on top.

**Can I make it stricter, or turn it off?**<br>
Yes. Set `maxLightLevel` to `0` to require pitch-black darkness, or to `15` to allow sleeping anywhere (as long as `maxBlockLightLevel` and `maxSkyLightLevel` are left at `15`).

**Can torches and moonlight count differently?**<br>
Yes. `maxBlockLightLevel` limits the light from torches, lamps and other blocks, and `maxSkyLightLevel` limits the light from the sky. See the examples under Configuration.

**What do the numbers in the bed tooltip mean?**<br>
The first is the light at the bed, the second the limit it has to stay within. *Dark enough to sleep (4/7)* means light level 4 with a limit of 7. If you set separate block or sky light limits, the tooltip shows whichever is closest to being too bright.

**Can I turn the light check off in one dimension?**<br>
Yes. Add the dimension's type to the `sleep_in_darkness:ignores_light` dimension type tag in a data pack.

**How do I get the Lights Out advancement?**<br>
Fall asleep in a bed at light level 0. Moonlight alone is about 4 under the open sky, so you'll need a roof over your head and no lights nearby.

**What counts as a sleep mask?**<br>
A carved pumpkin, worn on your head. A data pack can add other items to the `sleep_in_darkness:sleep_masks` item tag, or take the pumpkin out.

**Can I still set my respawn point at a bright bed?**<br>
Yes. Trying to sleep in it sets your respawn point, like in vanilla. You just don't fall asleep.

**Can I add it to an existing world?**<br>
Yes. It doesn't add any blocks, items or world generation.

**Does it need to be on the server?**<br>
Yes, the server does the light check. Players don't need it: without it they can still join, and they get the messages and the advancements in English. With it, they also get the Jade and WTHIT bed tooltip and the messages in their own language.

**My language is missing or a translation is off. Can I help?**<br>
Please do. Native speakers haven't checked the translations yet. The texts are in `common/src/main/resources/assets/sleep_in_darkness/lang` on [GitHub](https://github.com/ISenseHostility/SleepInDarkness); open an issue or a pull request with your changes.

![Support](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/support.png)

Bugs, crashes and suggestions go to the [issue tracker on GitHub](https://github.com/ISenseHostility/SleepInDarkness/issues). Please include your Minecraft version, mod loader and a log if something crashed.

![Sweet dreams](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/footer.png)
