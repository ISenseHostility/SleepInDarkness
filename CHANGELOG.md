# CHANGELOG

---

## 26.1.2.3

- 🌗 Block light and sky light can have their own limits: `maxBlockLightLevel` and `maxSkyLightLevel` in the config. For example, allow moonlight but not torches, or the other way round. Both default to 15, which turns them off, so nothing changes unless you set them.
- ⚙️ Light limits outside 0 to 15 now count as the nearest end. A negative `maxLightLevel` used to make sleeping impossible everywhere; now it needs complete darkness, like 0.
- 🏆 New advancement, **Lights Out**: fall asleep in complete darkness, at light level 0.
- 🔗 Removed the Discord link from Mod Menu, which led nowhere.
- 🧪 The light rules are now covered by automated GameTests on every loader.

## 26.1.2.2

- 🛏️ Hammocks from Comforts and Sleep Tight skip the light check, so you can nap in them during the day. Data packs can change which beds skip it through the `sleep_in_darkness:ignores_light` block tag.
- 🐛 On NeoForge, a refusal from another mod (like Sleep Tight's bedbugs) is no longer overridden when the bed is dark enough.

## 26.1.2.1

- ⬆️ Updated to Minecraft 26.1.2.

## 21.5.0

- ⬆️ Updated to Minecraft 1.21.5.
- ➕ Added Balm as a required dependency.
- 🌐 Added multi-loader support for Fabric, Forge, and NeoForge.

