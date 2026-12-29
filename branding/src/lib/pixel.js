/*
 * Sleep in Darkness: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#0b0a1c',        // outlines, the deepest night
    n0: '#0d0b23',
    n1: '#131034',
    n2: '#1a1642',
    n3: '#221d53',
    n4: '#2c2567',
    n5: '#382f7d',
    n6: '#463b94',

    lilac: '#8f80ff',
    lilacLight: '#b8adff',
    lilacDark: '#5f51d4',
    mist: '#ece8ff',
    mistDim: '#bcb4e8',
    haze: '#7d76b3',

    moon: '#f8e5a0',
    moonLight: '#fff8d8',
    moonDark: '#cfb25f',

    red: '#bf3943',
    redLight: '#e65a63',
    redDark: '#83223a',

    wood: '#9a6436',
    woodDark: '#653a1f',
    woodDeep: '#3f2414',

    flame: '#ff9636',
    flameHot: '#ffd451',
    flameCore: '#fff4c2',
    amber: '#ffb547',
    amberDark: '#c9761f',

    stone: '#8d8aa6',
    stoneLight: '#c4c1da',
    stoneDark: '#57546e',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Mixes `t` (0..1) of colour `b` into colour `a`. */
  function mix(a, b, t) {
    return '#' + [1, 3, 5].map((i) => Math.round(parseInt(a.slice(i, i + 2), 16) * (1 - t) + parseInt(b.slice(i, i + 2), 16) * t).toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    rows.forEach((r) => [...r].forEach((ch) => {
      if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
    }));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  // The bed: side view, pillow on the left, moonlit blanket. The blanket rises when the sleeper breathes in.
  S.bed = (inhale = false) => sprite([
    inhale ? '.oooooo..oooooo...........' : '.oooooo...................',
    inhale ? 'oxwwwwwooRRRRRRo..........' : 'oxwwwwwo.oooooo...........',
    inhale ? 'owwwwwwoRrrrrrrRooooooooo.' : 'owwwwwwooRRRRRRoooooooooo.',
    'owwwwwvoRrrrrrrRRRRRRRRRRo',
    'ovvvvvvorrrrrrrrrrrrrrrrro',
    'ossssssdrrrrrrrrrrrrrrrrro',
    'ossssssdrrrrrrrrrrrrrrrrro',
    'ovvvvvvddddddddddddddddddo',
    'oWWWWWWWWWWWWWWWWWWWWWWWWo',
    'oBBBBBBBBBBBBBBBBBBBBBBBBo',
    'oLL'+'o'.repeat(20)+'LLo',
    'oLLo..................oLLo',
    'oooo..................oooo',
  ], {
    o: C.ink, x: '#ffffff', w: C.mist, v: C.mistDim, s: '#d7d0f2',
    R: C.redLight, r: C.red, d: C.redDark,
    W: C.wood, B: C.woodDark, L: C.woodDeep,
  });

  // Snore letters, smallest to largest.
  S.z1 = () => mask(['###', '..#', '.#.', '###'], { fill: C.mist, outline: C.ink });
  S.z2 = () => mask(['####', '..#.', '.#..', '####'], { fill: C.mist, outline: C.ink });
  S.z3 = () => mask(['#####', '...#.', '..#..', '.#...', '#####'], { fill: C.mist, outline: C.ink });
  S.z4 = () => mask(['######', '....#.', '...#..', '..#...', '.#....', '######'], { fill: C.mist, outline: C.ink });

  /** Crescent moon of diameter `d`: lit outer rim, shaded inner edge. */
  S.moon = (d = 13, opts = {}) => {
    const r = d / 2;
    const bx = r + r * (opts.cutX ?? 0.44), by = r - r * (opts.cutY ?? 0.42), br = r * (opts.cutR ?? 0.8);
    const inA = (x, y) => { const ax = x + 0.5 - r, ay = y + 0.5 - r; return ax * ax + ay * ay <= r * r; };
    const inB = (x, y) => { const dx = x + 0.5 - bx, dy = y + 0.5 - by; return dx * dx + dy * dy <= br * br; };
    const inside = (x, y) => x >= 0 && y >= 0 && x < d && y < d && inA(x, y) && !inB(x, y);
    const n4 = [[1, 0], [-1, 0], [0, 1], [0, -1]];
    return bevel(d, d, inside, {
      fill: C.moon,
      outline: opts.outline || null,
      paint: (x, y) => {
        if (n4.some(([i, j]) => inA(x + i, y + j) && inB(x + i, y + j))) return C.moonDark;
        if (n4.some(([i, j]) => !inA(x + i, y + j)) && x + 0.5 < r + 1 && y + 0.5 > r * 0.5) return C.moonLight;
        return null;
      },
    });
  };

  // Four-pointed twinkle star.
  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.moon, light: C.moonLight, dark: C.moonDark, outline: C.ink });

  S.sparkle = (color = C.mist, core = '#ffffff') => sprite([
    '..a..',
    '..b..',
    'abcba',
    '..b..',
    '..a..',
  ], { a: C.n6, b: color, c: core });

  // The flame burns low (-1), as always (0) or high (1).
  S.torch = (flame = 0) => sprite([
    ...[
      ['.......', '....a..', '..aba..', '.abcba.', '.bcdcb.', '..bcb..'],
      ['...a...', '..aba..', '.abcba.', '.bcdcb.', '.bcdcb.', '..bcb..'],
      ['..a....', '..aba..', '.abcba.', '.bcdcba', 'abcdcb.', '.abcba.'],
    ][flame + 1],
    '..oeo..',
    '..ofo..',
    '..ofo..',
    '..ogo..',
    '..ogo..',
    '..ogo..',
    '..ooo..',
  ], {
    a: C.flame, b: C.flameHot, c: C.flameCore, d: '#ffffff',
    e: C.woodDeep, f: C.wood, g: C.woodDark, o: C.ink,
  });

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.lilac, light: C.lilacLight, dark: C.lilacDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.moon, light: C.moonLight, dark: C.moonDark, outline: C.ink });

  // A shield with a check mark, for the supported versions.
  S.shield = () => mask([
    '.#########.',
    '###########',
    '#######..##',
    '##..##..###',
    '###....####',
    '####..#####',
    '###########',
    '.#########.',
    '..#######..',
    '...#####...',
    '....###....',
    '.....#.....',
  ], { fill: C.moon, light: C.moonLight, dark: C.moonDark, outline: C.ink });

  S.gear = (d = 13, turned = 0) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8 - turned;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.stone, light: C.stoneLight, dark: C.stoneDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.lilac, light: C.lilacLight, dark: C.lilacDark, outline: C.ink });

  S.bubble = (typed = 3) => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [4, 5], [5, 5], [7, 4], [8, 4], [7, 5], [8, 5], [10, 4], [11, 4], [10, 5], [11, 5]].slice(0, typed * 4);
    return bevel(15, 12, inside, {
      fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.n3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.stone, light: C.stoneLight, dark: C.stoneDark, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: '#c08550', dark: C.woodDark, outline: C.ink });
    const w = head.w, h = head.h + handle.h - 1;
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    const put = (spr, ox, oy) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      if (c && (!data[oy + j][ox + i] || data[oy + j][ox + i] === C.ink)) data[oy + j][ox + i] = c;
    }));
    put(handle, 5, head.h - 1);
    put(head, 0, 0);
    return { w, h, data };
  };

  // ------------------------------------------------------------- movement
  /** Where the loop is: frame `at` of `frames`. `show` sets it and everything that moves reads it. A PNG is frame 0. */
  const clock = { at: 0, frames: 24 };

  /** A sine wave from -1 to 1 that fits `times` whole periods into 24 frames. It is 0 on the first frame. */
  function sway(times = 1) {
    return Math.sin(2 * Math.PI * clock.at * times / 24);
  }

  /** How far (0..1) something is on its way that starts over `times` times per loop. It is `phase` on the first frame. */
  function loop(times = 1, phase = 0) {
    return ((clock.at * times / clock.frames + phase) % 1 + 1) % 1;
  }

  /** How far (0..1) something is that starts at frame `from` and takes `long` frames. */
  function part(from, long) {
    return Math.max(0, Math.min(1, (clock.at - from) / long));
  }

  /** A flame that breathes: -1 low, 0 as on the PNG, 1 high. */
  function flicker() {
    return Math.round(0.9 * sway() + 0.9 * sway(3));
  }

  /** A shine that sweeps over a sprite once per loop, from the top left. `t` is how far it is. */
  function glint(spr, t = loop(), color = '#ffffff', keep = C.ink) {
    const at = Math.round(t * 2.2 * (spr.w + spr.h)) - 3;
    return { w: spr.w, h: spr.h, data: spr.data.map((row, y) => row.map((c, x) => (
      c && c !== keep && at > 0 && x + y >= at && x + y < at + 3 ? mix(c, color, x + y === at + 1 ? 0.6 : 0.3) : c))) };
  }

  /** Paints the art `scale` times as big into `into`, and lets the renderer ask for every other frame of the loop. */
  function show(w, h, scale, paint, frames = 1, into = document.getElementById('art')) {
    const big = canvas(w * scale, h * scale), out = big.getContext('2d');
    out.imageSmoothingEnabled = false;
    into.prepend(big);
    global.FRAMES = frames;
    global.renderFrame = (at) => {
      clock.at = at;
      clock.frames = frames;
      const art = canvas(w, h);
      paint(art.getContext('2d', { willReadFrequently: true }));
      out.clearRect(0, 0, big.width, big.height);
      out.drawImage(art, 0, 0, big.width, big.height);
    };
    global.renderFrame(0);
    ready();
  }

  // ------------------------------------------------------------- scenery
  /** Stars scattered over a region, avoiding `avoid(x, y)`. Each of them goes dim for a moment, once per loop. */
  function starfield(ctx, x0, y0, w, h, count, seed, avoid) {
    const rand = rng(seed), when = rng(seed + 501);
    const colors = [C.n6, C.haze, C.mistDim, C.mist];
    for (let i = 0; i < count; i++) {
      const x = x0 + Math.floor(rand() * w);
      const y = y0 + Math.floor(rand() * h);
      const k = rand(), t = part(Math.floor(when() * (clock.frames - 6)), 7), dim = t > 0 && t < 1;
      if (avoid && avoid(x, y)) continue;
      if (k > 0.94) twinkle(ctx, S.sparkle(), x - 2, y - 2, 2.4 - 2.4 * Math.sin(Math.PI * t));
      else px(ctx, x, y, colors[Math.floor(k * k * colors.length) - (dim ? 1 : 0)]);
    }
  }

  /** Snore `k` of a row that drifts along `path` ([x, y, sprite]). While `t` goes to 1 it takes the place and the size of the next one. */
  function snore(ctx, path, k, t) {
    const [x, y] = [0, 1].map((i) => Math.round(path[k][i] + (path[k + 1][i] - path[k][i]) * t));
    if (path[k + 1][2]) return draw(ctx, path[Math.round(k + t)][2](), x, y);
    // The last one fades into the sky.
    const spr = path[k][2](), step = Math.floor(t * 5), color = [C.mist, C.mistDim, C.haze, C.n6, C.n5][step];
    return draw(ctx, { ...spr, data: spr.data.map((row) => row.map((c) => (c === C.ink ? step < 2 && c : c && color))) }, x, y);
  }

  /** A falling star that goes from (x0, y0) to (x1, y1), from frame `from` on, and takes `long` frames. */
  function fallingStar(ctx, x0, y0, x1, y1, from, long, mask) {
    const t = part(from, long), far = Math.hypot(x1 - x0, y1 - y0), TAIL = 16, colors = ['#ffffff', C.mist, C.mistDim, C.haze, C.n6];
    if (t <= 0 || t >= 1) return;
    for (let i = TAIL - 1; i >= 0; i--) {
      const k = (t * (far + TAIL) - i) / far, x = Math.round(x0 + (x1 - x0) * k), y = Math.round(y0 + (y1 - y0) * k);
      if (k >= 0 && k <= 1 && (!mask || mask(x, y))) px(ctx, x, y, colors[Math.floor(1.2 * Math.sqrt(i))]);
    }
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outline, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outline);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /** The icon moves in icon.gif: this many frames, then it starts over. The first frame is icon.png. */
  const ICON_FRAMES = 24;

  /** Draws a sparkle, but only as far as `reach` pixels from its core. */
  function twinkle(ctx, spr, x, y, reach) {
    const m = (spr.w - 1) / 2;
    for (let j = 0; j < spr.h; j++) for (let i = 0; i < spr.w; i++) {
      if (Math.hypot(i - m, j - m) <= Math.round(reach)) px(ctx, x + i, y + j, spr.data[j][i]);
    }
  }

  /** The 32×32 mod icon: a bed under the moon, far from any light. */
  function icon(f = 0) {
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d');

    // Night sky, brightest behind the moon.
    vGradient(c, 0, 0, W, H, [C.n5, C.n4, C.n3, C.n2, C.n1, C.n0]);
    const inside = frame(c, W, H, 3, C.ink, null);
    glow(c, 22.5, 8.5, 11, [C.n4, C.n5, C.n6], (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1);

    // A few stars, going out for a moment one after the other.
    [[3, 4, C.mistDim], [7, 2, C.haze], [2, 11, C.haze], [16, 15, C.haze], [29, 19, C.mistDim], [21, 17, C.haze]]
      .forEach(([x, y, col], i) => { if (f < 3 + i * 3 || f > 6 + i * 3) px(c, x, y, col); });
    twinkle(c, S.sparkle(), 1, 5, 1 + 1.4 * Math.cos(2 * Math.PI * f / ICON_FRAMES));

    // Moon.
    draw(c, S.moon(13), 16, 1);

    // Floor.
    for (let x = 1; x < W - 1; x++) {
      px(c, x, 29, C.n3);
      px(c, x, 30, (x % 4 === 0) ? C.n1 : C.n2);
    }

    // The bed, with its snores drifting up.
    const path = [[4, 18, S.z1], [5, 12, S.z1], [8, 7, S.z2], [10, 1, S.z3], [13, -7, S.z3]], t = f / ICON_FRAMES;
    snore(c, path, 0, t);
    draw(c, S.bed(f > 3 && f < 14), 3, 17);
    [1, 2, 3].forEach((k) => snore(c, path, k, t));

    frame(c, W, H, 3, C.ink, null);
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, rng, canvas, px, scaled, mix, dither, vGradient, glow, sprite, bevel, mask, draw, spriteCanvas, S, starfield, snore, fallingStar, twinkle, frame, icon,
    clock, sway, loop, part, flicker, glint, show, ready, param,
  };
})(window);
