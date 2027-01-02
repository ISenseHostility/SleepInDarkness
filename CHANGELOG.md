# CHANGELOG

---

## 21.1.15

- 🌕 If it's the sky that keeps you awake, and not a lamp, the message now says so: *It's too bright to fall asleep here. Light source: Full moon*. It says *Full moon* or *Moon* with `moonPhasesMatter` on, which is off by default, and *Sky* in all other cases, like a bed by a window while `maxSkyLightLevel` is low. So you know that your bed needs a roof, and you don't go looking for a torch. It's always on, and only the server needs the mod. The Jade and WTHIT bed tooltip names the sky as well.
- 🐛 On a server that stopped the time by turning off the daylight cycle, the Jade and WTHIT bed tooltip no longer says *Dark enough at night* by day, since the night never comes. It now shows how bright the bed is, like *Too bright (15/7)*.

## 21.1.14

- 💡 If more than one light is too bright for your bed, the message now says how many others there are, like *Light source: Torch, and 2 more*, and they all sparkle. So you can take them away in one go, instead of finding the next one each time you try to sleep. Lights behind a wall or too far away to keep you awake don't count. It works the same when a light wakes you up with `lightWakesYouUp` on, which is off by default. It's always on, and only the server needs the mod.
- 🐛 On a server that turned off the daylight cycle with a game rule, the message no longer tells you that it's too bright to fall asleep *until it gets dark*, since it never does.

## 21.1.13

- ✨ The light that keeps you awake now sparkles for a moment when you try to sleep, so you can see which of your torches the *Light source* in the message means. With `lightWakesYouUp` on, which is off by default, the light that woke you up sparkles too. It's always on, only you see it, and only the server needs the mod.
- 🌧️ With `moonPhasesMatter` on, which is off by default, a full moon behind rain clouds no longer makes your night restless or spoils `wellRested`. The rain already hid the moon when you went to bed, but the rest of the night still counted as moonlit.
- 🐛 The Jade and WTHIT bed tooltip no longer says *Dark enough to sleep* in the Nether and the End, where beds blow up. The same goes for dimensions from other mods where beds blow up.

## 21.1.12

- 🔍 If a block makes a bed too bright, the Jade and WTHIT bed tooltip now names it on a line of its own, like *Light source: Torch*. Look at the bed and you know which lamp to take away, without trying to sleep first. It's always on, and like the rest of the tooltip it needs the mod on your side too.
- 🐛 The *Light source* in the message no longer names the wrong block when a solid light, like a lit furnace or a magma block, has a brighter light right behind it. That light doesn't get through to your bed, so the message now names the furnace or the magma block.

## 21.1.11

- 🔦 The message that says it's too bright now names the light that keeps you awake, like *It's too bright to fall asleep here. Light source: Torch*. That saves you a search for the lamp you forgot, and it works with blocks from other mods too. If it's the sun or the moon that's too bright, the message stays as it was.
- 💡 With `lightWakesYouUp` on, which is off by default, the message that a light woke you up names it as well: *The light woke you up. Light source: Torch*.

## 21.1.10

- 💬 If your bed is only too bright because the sun is still up, the message now says so: *It's too bright to fall asleep here until it gets dark*. You see it by day and at dusk, so you know whether to wait or to move your torches. A bed that would be too bright at night as well keeps the usual message.
- 🔦 With `heldLightKeepsYouAwake` on, which is off by default, a lava bucket in either hand now counts as a light too, as bright as lava itself.

## 21.1.9

- 😴 Sleep the day away: if your bed is dark enough, like in a room without windows, you can now go to bed by day and wake up at nightfall. The light limits are the same as at night, a sleep mask works by day too, and monsters nearby still keep you awake. It's on by default; the new option `sleepThroughTheDay` turns it off.
- 💬 By day, a bed in the sun now tells you that it's too bright to fall asleep there, instead of that you can only sleep at night.
- 🏆 Two new advancements: **Night Shift** for sleeping through a day, and **Rude Awakening** for getting woken up by a light, with `lightWakesYouUp` on.

## 21.1.8

- 👻 New option `phantomsAfterRestlessNights`, off by default: a night in a bed that's only just dark enough doesn't count as rest. After three of them in a row, phantoms come for you, as if you'd stayed up. One good night's sleep starts the count again. It works with `restlessNights` on or off, and a sleep mask keeps the light out.
- ⚙️ New options to tune your nights. Their defaults keep everything as it was:
  - `wellRestedLightLevel` and `wellRestedSeconds`: how dark a night has to be to leave you well rested, and how long the Regeneration lasts.
  - `restlessNightsLightLevel` and `restlessNightsSeconds`: from which light level a night is restless, and how long the Slowness lasts.
  - `fullMoonLightLevel`: how bright the full moon is with `moonPhasesMatter` on. The other phases of the moon follow it.

## 21.1.7

- 😵 New option `restlessNights`, off by default: sleep through the night in a bed that's only just dark enough, at light level 4 or higher, and you wake up with Slowness for 30 seconds. That includes a bed under the open sky on a usual night. A sleep mask keeps the light out.
- 🌕 With `moonPhasesMatter` on, the Jade and WTHIT bed tooltip tells you when it's the moon that makes a bed too bright, like *Too bright under a full moon (10/7)*.
- 🏆 New advancement, **Under the Stars**: fall asleep under the open sky at a new moon.
- 🐛 At sunset, the bed tooltip no longer calls a bed too bright that will be dark enough once the sun is down. It shows the light the bed will have at night, like it does by day.

## 21.1.6

- 🌕 New option `moonPhasesMatter`, off by default: the phase of the moon changes how bright the night is. Under the open sky, a bed is at light level 10 at a full moon and 0 at a new moon, instead of always 4. With the default limit of 7, a full moon keeps you awake outdoors and right by a window. Rain hides the moon.
- 💚 New option `wellRested`, off by default: sleep through the night in complete darkness, at light level 0, and you wake up with Regeneration for 30 seconds.

## 21.1.5

- 💡 New option `lightWakesYouUp`, off by default: when a torch, lamp or other block light brightens your bed past the limits while you sleep, you wake up. Sunlight and moonlight don't wake you.
- 🎃 Sleep masks: with a carved pumpkin on your head you can sleep in any light. Data packs can change which items count through the new `sleep_in_darkness:sleep_masks` item tag.
- 🏆 New advancement, **Beauty Sleep**: fall asleep in bright light with a sleep mask on.
- 🔢 New option `showLightLevelInMessage`, off by default: the message that says it's too bright also shows the light level at your bed and the limit, like *It's too bright to fall asleep here (11/7)*.
- 🔍 By day, the Jade and WTHIT bed tooltip shows whether the bed will be dark enough at night, like *Dark enough at night (4/7)*, instead of calling every bed near a window too bright.
- 🐛 On Forge, trying to sleep in a bed that's too bright now sets your respawn point, like on Fabric and NeoForge. By day, you get the usual message that you can only sleep at night.

## 21.1.4

- 🖥️ Only the server needs the mod. Players without it can join a server that has it: the server does the light check, and they get the messages and the Lights Out advancement in English. Players who install it as well get the Jade and WTHIT bed tooltip and the messages in their own language. Tested with an unmodded game joining Fabric, Forge and NeoForge servers.
- 🏷️ On Forge, the server list no longer marks a server as incompatible because a player doesn't have Sleep in Darkness.

## 21.1.3

- 🔍 Jade and WTHIT show on a bed whether it's dark enough to sleep in, like *Dark enough to sleep (4/7)* or *Too bright (11/7)*. The server sends its light limits to every player, so the tooltip uses the server's config.
- 🔍 On NeoForge, The One Probe shows it too. On Forge, Balm doesn't connect to Jade, so Jade doesn't show the line there.
- ⬆️ Needs Balm 21.0.39 or newer.
- 🔦 New option `heldLightKeepsYouAwake`, off by default: a torch, lantern or other light in either hand counts toward the light at your bed. Meant for packs with a dynamic lights mod, or players whose shaders light up a held torch.
- 🌍 New `sleep_in_darkness:ignores_light` dimension type tag: beds in the dimensions it lists skip the light check. It's empty by default; data packs can add vanilla or modded dimensions.
- 🧛 Vampirism coffins skip the light check (NeoForge), so vampires can sleep in them by day.
- 🌐 Translations for German, Spanish, French, Italian, Japanese, Korean, Dutch, Polish, Brazilian Portuguese, Russian, Turkish, Ukrainian and Chinese (Simplified and Traditional). Native speakers haven't checked them yet, so corrections are welcome.
- 💬 The messages and the advancement carry their English text as a fallback, so a player whose game doesn't have the mod's translations reads English instead of a translation key.
- ⚙️ The config screen has names and descriptions for every option.

## 21.1.2

- 🌗 Block light and sky light can have their own limits: `maxBlockLightLevel` and `maxSkyLightLevel` in the config. For example, allow moonlight but not torches, or the other way round. Both default to 15, which turns them off, so nothing changes unless you set them.
- ⚙️ Light limits outside 0 to 15 now count as the nearest end. A negative `maxLightLevel` used to make sleeping impossible everywhere; now it needs complete darkness, like 0.
- 🏆 New advancement, **Lights Out**: fall asleep in complete darkness, at light level 0.
- 🔗 Removed the Discord link from Mod Menu, which led nowhere.
- 🧪 The light rules are now covered by automated GameTests on every loader.

## 21.1.1

- ⬆️ Ported the multi-loader version to Minecraft 1.21.1, for Fabric, Forge and NeoForge.
- ➕ Added Balm as a required dependency.
- 🛏️ Hammocks from Comforts and Sleep Tight skip the light check, so you can nap in them during the day. Data packs can change which beds skip it through the `sleep_in_darkness:ignores_light` block tag.
- 🐛 Other mods' reasons for refusing sleep are no longer overridden on NeoForge and Forge.
- ⚙️ The light limit is now the `maxLightLevel` option (default 7) in `config/sleep_in_darkness-common.toml`. The old `highestAllowedLightLevel` server option is not carried over.

## 21.5.0

- ⬆️ Updated to Minecraft 1.21.5.
- ➕ Added Balm as a required dependency.
- 🌐 Added multi-loader support for Fabric, Forge, and NeoForge.

