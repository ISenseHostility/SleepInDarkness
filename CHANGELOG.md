# CHANGELOG

---

## 20.1.3

- 🌗 Block light and sky light can have their own limits: `maxBlockLightLevel` and `maxSkyLightLevel` in the config. For example, allow moonlight but not torches, or the other way round. Both default to 15, which turns them off, so nothing changes unless you set them.
- ⚙️ Light limits outside 0 to 15 now count as the nearest end. A negative `maxLightLevel` used to make sleeping impossible everywhere; now it needs complete darkness, like 0.
- 🏆 New advancement, **Lights Out**: fall asleep in complete darkness, at light level 0.
- 🔗 Removed the Discord link from Mod Menu, which led nowhere.
- 🧪 The light rules are now covered by automated GameTests on every loader.

## 20.1.2

- 📦 Forge only: re-release of 20.1.1, whose Forge file did not reach CurseForge. Nothing changes in game.

## 20.1.1

- ⬆️ Ported the multi-loader version to Minecraft 1.20.1, for Fabric and Forge.
- ➕ Added Balm as a required dependency.
- 🛏️ Hammocks from Comforts and Sleep Tight skip the light check, so you can nap in them during the day. Data packs can change which beds skip it through the `sleep_in_darkness:ignores_light` block tag.
- 🐛 Other mods' reasons for refusing sleep are no longer overridden on Forge.
- ⚙️ The light limit is now the `maxLightLevel` option (default 7) in `config/sleep_in_darkness-common.toml`. The old `highestAllowedLightLevel` server option is not carried over.

## 21.5.0

- ⬆️ Updated to Minecraft 1.21.5.
- ➕ Added Balm as a required dependency.
- 🌐 Added multi-loader support for Fabric, Forge, and NeoForge.

