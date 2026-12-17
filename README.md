# Sleep in Darkness

[![CurseForge](https://img.shields.io/curseforge/dt/630952?label=CurseForge)](https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness) [![Modrinth](https://img.shields.io/modrinth/dt/wldOCaX5?label=Modrinth)](https://modrinth.com/mod/sleep-in-darkness)

**Sleep in Darkness** is a Minecraft mod that introduces a new survival challenge: players must be in a dark enough environment to sleep. This adds a new strategic element to base building and night-time survival.

The mod is designed with maximum compatibility in mind, using Balm for seamless multi-loader support (Fabric, Forge, NeoForge).

## ✨ Features

- 🌌 **Sleep Restriction Based on Light Level**  
  Players can only sleep when their current light level is below a configurable threshold. Torches, lanterns, and other light sources must be avoided to find suitable sleeping spots.

- 🔧 **Configurable Settings**  
  The light level threshold can be easily customized through the mod's config file. Adjust the challenge to fit your gameplay style.

## 🛠️ Compatible Mods

Sleep in Darkness is designed to work well alongside many popular mods that modify sleeping mechanics, world generation, or survival difficulty.

It is fully compatible with:

- 🔗 **Balm** - Used as the multi-loader foundation.
- 🔦 **Mods that adjust world lighting** - Sleep in Darkness reads actual in-game light levels and should not conflict.
- 🌌 **Mods that add new dimensions** - Light level checks work in any dimension, as long as beds are functional.
- 🛏️ **Comforts and Sleep Tight** - Their hammocks skip the light check, so you can nap in them during the day. The `sleep_in_darkness:ignores_light` block tag lists the beds that skip it, and data packs can change it.
- 💭 **Bad Dreams** - Good dreams need light level 8 or brighter, so set `good.minLight=6` in `config/BadDreams.properties` (or raise `maxLightLevel` to 8 or more) to get them alongside this mod.

If you encounter compatibility issues with a specific mod, please report it via the issue tracker.
