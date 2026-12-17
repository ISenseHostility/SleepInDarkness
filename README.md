# Sleep in Darkness

[![CurseForge](https://img.shields.io/curseforge/dt/630952?label=CurseForge)](https://www.curseforge.com/minecraft/mc-mods/sleep-in-darkness) [![Modrinth](https://img.shields.io/modrinth/dt/wldOCaX5?label=Modrinth)](https://modrinth.com/mod/sleep-in-darkness)

**Sleep in Darkness** is a Minecraft mod that introduces a new survival challenge: players must be in a dark enough environment to sleep. This adds a new strategic element to base building and night-time survival.

The mod is designed with maximum compatibility in mind, using Balm for seamless multi-loader support (Fabric, Forge, NeoForge).

## ✨ Features

- 🌌 **Sleep Restriction Based on Light Level**  
  Players can only sleep when their current light level is below a configurable threshold. Torches, lanterns, and other light sources must be avoided to find suitable sleeping spots.

- 🔧 **Configurable Settings**  
  Set the light level threshold in `config/sleep_in_darkness-common.toml` (`maxLightLevel`, 0 to 15). Block light and sky light can also get their own limits (`maxBlockLightLevel` and `maxSkyLightLevel`), for example to allow moonlight but not torches.

- 🏆 **Lights Out Advancement**  
  Fall asleep in complete darkness, at light level 0, to earn it.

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
- 🌌 **Mods that add new dimensions** - Light level checks work in any dimension, as long as beds are functional.
- 🛏️ **Comforts and Sleep Tight** - Their hammocks skip the light check, so you can nap in them during the day. The `sleep_in_darkness:ignores_light` block tag lists the beds that skip it, and data packs can change it.
- 💭 **Bad Dreams** - Good dreams need light level 8 or brighter, so set `good.minLight=6` in `config/BadDreams.properties` (or raise `maxLightLevel` to 8 or more) to get them alongside this mod.

If you encounter compatibility issues with a specific mod, please report it via the issue tracker.

## 🧪 Tests

The light rules are covered by GameTests, Minecraft's built-in automated tests. The tests themselves are in `common/src/gametest`, and each loader hooks them up in `<loader>/src/gametest`. Run them with a game test server for one loader:

```bash
./gradlew :fabric:runGameTestServer
```

Swap `fabric` for `forge` or `neoforge`. The server starts, runs every test and stops, and the task fails if a test does. The `gametest` workflow runs them for every loader on each push and pull request.
