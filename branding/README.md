<img src="logo.gif" alt="Sleep in Darkness" width="520">

# Branding

The logo, banners, section headers and badges for Sleep in Darkness. They are all
drawn in code, from the HTML pages in [`src/`](src), and rendered to GIF and PNG
with Chromium, so they stay crisp and can be re-rendered when something changes.

## Assets

| File | Size | Used for |
| --- | --- | --- |
| [`icon.gif`](icon.gif) | 512 × 512 | Project avatar on CurseForge |
| [`logo.gif`](logo.gif) | 1253 × 300 | Icon and wordmark, transparent background |
| [`banner.gif`](banner.gif) | 1600 × 512 | Hero banner at the top of the README and the CurseForge page |
| [`light-levels.gif`](light-levels.gif) | 1600 × 400 | "How it works" diagram |
| [`footer.gif`](footer.gif) | 1600 × 208 | Closing banner |
| [`headers/`](headers) | 1600 × 160 | Section headers |
| [`badges/`](badges) | 80 px high | Download, loader and dependency badges. Show them at `height="40"` |
| [`../common/src/main/resources/sleep_in_darkness.png`](../common/src/main/resources/sleep_in_darkness.png) | 256 × 256 | The in-game mod icon (mod list, Mod Menu) |

Every GIF has a PNG of the same name next to it: its first frame, for places that
don't show GIFs. Don't delete those, because older versions of the CurseForge
page load them.

The full-width images share the same width, so they line up when shown at 100%.
The badges are rendered at twice their display size so they stay sharp on
high-density screens.

## Where they're used

- [`README.md`](../README.md) uses relative paths.
- [`curseforge.html`](../curseforge.html) (pasted into CurseForge's description
  editor in source mode) loads the images from
  `https://raw.githubusercontent.com/ISenseHostility/SleepInDarkness/latest/branding/…`,
  so they only show up once this folder is on the `latest` branch.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render              # everything
npm run render -- headers/  # only outputs whose path contains "headers/"
npm run render -- .gif      # only what moves
```

[`render.js`](render.js) lists every output: to add a section header, add a line
to its `headers` list and run the render again.

| Source | What it draws |
| --- | --- |
| [`src/lib/pixel.js`](src/lib/pixel.js) | Palette, sprites (bed, moon, snores, torch, icons) and helpers for dithered gradients, glows and frames. The 32 × 32 mod icon is `PX.icon()` |
| [`src/lib/base.css`](src/lib/base.css) | Fonts, the wordmark style and chips |
| [`src/icon.html`](src/icon.html) | The mod icon, `?scale=` sets the size |
| [`src/logo.html`](src/logo.html) | Icon and wordmark |
| [`src/banner.html`](src/banner.html) | The hero banner (200 × 64 pixel scene at 8×) |
| [`src/header.html`](src/header.html) | Section headers, `?title=…&icon=…` |
| [`src/light-levels.html`](src/light-levels.html) | The light level diagram |
| [`src/badge.html`](src/badge.html) | Badges, `?kind=platform\|loader\|requires` |
| [`src/footer.html`](src/footer.html) | The footer |

## Movement

A page that moves hands its drawing to `show` in [`src/lib/pixel.js`](src/lib/pixel.js),
which draws one frame at a time. `clock` holds the current frame, and everything
that moves reads it, mostly through `sway`, `loop`, `part` and `flicker`. A frame
takes 80 ms.

- The first frame has to be the picture without any movement, because it's also
  the PNG.
- Use a multiple of 24 frames, so that everything is back in its place at the end
  of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

## Palette

| Name | Hex | Use |
| --- | --- | --- |
| Ink | `#0b0a1c` | Outlines, the darkest night |
| Night | `#1a1642` | Panels, badge labels |
| Dusk | `#382f7d` | Horizon glow, highlights |
| Lilac | `#8f80ff` | Accent colour |
| Mist | `#ece8ff` | Text |
| Moon | `#f8e5a0` | The moon, highlights in text |
| Blanket | `#bf3943` | The bed |
| Torchlight | `#ffb547` | Anything too bright to sleep in |

## Credits

- Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10),
  [Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
  [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans), under the
  SIL Open Font License 1.1 (see [`src/fonts/OFL.txt`](src/fonts/OFL.txt)).
- CurseForge and GitHub glyphs: [Simple Icons](https://simpleicons.org/) (CC0).
  The names and logos belong to their owners.
- Everything else (pixel art, layouts) is part of Sleep in Darkness.
