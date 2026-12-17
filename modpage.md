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
- **💬 Clear feedback:** a red *"It's too bright to fall asleep here"* message tells you exactly why you can't sleep.
- **⚙️ Your rules:** one light limit for everything, plus optional separate limits for block light and sky light, each from 0 (pitch black) to 15 (sleep anywhere).
- **🏆 Lights Out:** fall asleep in complete darkness, at light level 0, to earn a new advancement.
- **🛏️ Plays fair with vanilla:** the usual rules still apply (it has to be night, no monsters nearby); this adds one more.
- **🪶 Lightweight:** no new blocks, items or world generation, so it's safe to add to an existing world.
- **🌐 Multi-loader:** available for Fabric, Forge and NeoForge, powered by Balm.

![How it works](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/how-it-works.png)

When you try to sleep, the mod looks up the light level at your bed: the brighter of the block light (torches, lamps, lava…) and the sky light at that spot. If it's above the configured limit, you won't fall asleep. Block light and sky light can also get limits of their own, so you can, for example, allow moonlight but not torches.

![Light levels 0 to 7 let you sleep, 8 to 15 are too bright](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/light-levels.png)

**Tips for a good night's rest**

- A torch gives off light level 14, and light drops by one for every block it travels. With the default limit, keep your bed at least **7 blocks** away from a torch (8 from a lantern or glowstone).
- Light your base, then build a separate dark bedroom. Doors and walls are your friends.
- The F3 debug screen shows the light level where you're standing.

![Installation](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/installation.png)

1. Install [Fabric](https://fabricmc.net/use/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Download [**Balm**](https://modrinth.com/mod/balm) (required on every loader) and, on Fabric, [**Fabric API**](https://modrinth.com/mod/fabric-api).
3. Put Sleep in Darkness and its dependencies in your `mods` folder.
4. Playing multiplayer? Install it on the server and on every client.

![Supported versions](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/supported-versions.png)

These Minecraft versions get long-term support (**LTS**): new features and bug fixes come out for all of them.

| Minecraft | Fabric | Forge | NeoForge | Support |
| --- | :---: | :---: | :---: | --- |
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
```

| Option | Default | Range | What it does |
| --- | --- | --- | --- |
| `maxLightLevel` | 7 | 0 to 15 | The brightest light level a bed may be in for you to fall asleep, counting block light and sky light, whichever is brighter. Lower is stricter: `0` needs complete darkness, `15` turns this limit off. |
| `maxBlockLightLevel` | 15 | 0 to 15 | The brightest block light (torches, lanterns, lava, glowing blocks from other mods) a bed may be in. `15` turns this limit off. |
| `maxSkyLightLevel` | 15 | 0 to 15 | The brightest sky light a bed may be in. It's dimmed for the time of day and the weather, so under the open sky at night it's about 4. `15` turns this limit off. |

A bed has to stay within all three limits. A value outside 0 to 15 counts as the nearest end, so `-1` works like `0` and `20` like `15`.

**Examples**

- **Moonlight is fine, torches aren't:** set `maxBlockLightLevel = 0`. You can sleep under the stars, but no torchlight may reach your bed.
- **Torches are fine, the open sky isn't:** set `maxLightLevel = 15` and `maxSkyLightLevel = 0`. You have to sleep indoors, away from open windows and doors, but a lit bedroom is fine. Sky light shines through glass, so a glass roof counts as open sky.

![Compatibility](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/compatibility.png)

- **Lighting mods:** the mod uses the game's own light values, so blocks from other mods that give off light count automatically.
- **Dimensions:** the light check works in any dimension where beds work.
- **Other sleep mods:** Sleep in Darkness only adds a check, it doesn't replace vanilla sleeping, so it generally gets along with mods that change what happens once you're asleep.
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

**How do I get the Lights Out advancement?**<br>
Fall asleep in a bed at light level 0. Moonlight alone is about 4 under the open sky, so you'll need a roof over your head and no lights nearby.

**Can I add it to an existing world?**<br>
Yes. It doesn't add any blocks, items or world generation.

**Does it need to be on the server?**<br>
Yes. In multiplayer, install it on the server and on every client.

![Support](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/headers/support.png)

Bugs, crashes and suggestions go to the [issue tracker on GitHub](https://github.com/ISenseHostility/SleepInDarkness/issues). Please include your Minecraft version, mod loader and a log if something crashed.

![Sweet dreams](https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/footer.png)
