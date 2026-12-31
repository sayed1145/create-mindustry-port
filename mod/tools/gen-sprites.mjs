// 原创像素贴图生成器。运行：node tools/gen-sprites.mjs（需要 pngjs）
import { PNG } from 'pngjs';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const OUT = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'assets', 'sprites');
fs.mkdirSync(path.join(OUT, 'blocks'), { recursive: true });
fs.mkdirSync(path.join(OUT, 'items'), { recursive: true });

const hex = (h) => [parseInt(h.slice(0, 2), 16), parseInt(h.slice(2, 4), 16), parseInt(h.slice(4, 6), 16), 255];
const shade = (c, f) => [0, 1, 2].map((i) => Math.max(0, Math.min(255, Math.round(c[i] * f)))).concat(255);

const C = {
  out: hex('2b2b33'), dark: hex('45454f'), stone: hex('8b9087'), stoneL: hex('b4baae'),
  wood: hex('9a6b3f'), woodL: hex('c08e55'), woodD: hex('6b4528'),
  andesite: hex('9aa093'), brass: hex('d9a848'), copper: hex('d68a62'), iron: hex('aab0bc'),
  water: hex('5a86d8'), red: hex('d9534f'), green: hex('7fd68a'), white: hex('eef0ea'), leaf: hex('6fae4f'),
};

class Img {
  constructor(w, h = w) { this.w = w; this.h = h; this.p = new Array(w * h).fill(null); }
  set(x, y, c) { if (x >= 0 && y >= 0 && x < this.w && y < this.h) this.p[y * this.w + x] = c; }
  get(x, y) { return x >= 0 && y >= 0 && x < this.w && y < this.h ? this.p[y * this.w + x] : null; }
  each(fn) { for (let y = 0; y < this.h; y++) for (let x = 0; x < this.w; x++) { const c = fn(x + 0.5, y + 0.5); if (c) this.set(x, y, c); } return this; }
  rect(x, y, w, h, c) { return this.each((px, py) => px > x && px < x + w && py > y && py < y + h && c); }
  bevel(x, y, w, h, c) {
    this.rect(x, y, w, h, c);
    this.rect(x, y, w, 2, shade(c, 1.22)); this.rect(x, y, 2, h, shade(c, 1.12));
    this.rect(x, y + h - 2, w, 2, shade(c, 0.72)); this.rect(x + w - 2, y, 2, h, shade(c, 0.82));
    return this;
  }
  circle(cx, cy, r, c) { return this.each((x, y) => Math.hypot(x - cx, y - cy) <= r && c); }
  ball(cx, cy, r, c) {
    return this.each((x, y) => {
      const d = Math.hypot(x - cx, y - cy);
      if (d > r) return null;
      const l = ((cx - x) + (cy - y)) / r;
      return shade(c, l > 0.45 ? 1.22 : l < -0.5 ? 0.76 : 1);
    });
  }
  line(x1, y1, x2, y2, t, c) {
    const dx = x2 - x1, dy = y2 - y1, L = dx * dx + dy * dy;
    return this.each((x, y) => {
      const k = Math.max(0, Math.min(1, ((x - x1) * dx + (y - y1) * dy) / L));
      return Math.hypot(x - x1 - k * dx, y - y1 - k * dy) <= t / 2 && c;
    });
  }
  outline(c = C.out) {
    const src = this.p.slice();
    for (let y = 0; y < this.h; y++) for (let x = 0; x < this.w; x++) {
      if (src[y * this.w + x]) continue;
      const n = [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && x + a < this.w && y + b >= 0 && y + b < this.h && src[(y + b) * this.w + x + a]);
      if (n) this.set(x, y, c);
    }
    return this;
  }
  save(file) {
    const png = new PNG({ width: this.w, height: this.h });
    this.p.forEach((c, i) => { (c || [0, 0, 0, 0]).forEach((v, k) => (png.data[i * 4 + k] = v)); });
    fs.writeFileSync(path.join(OUT, file), PNG.sync.write(png));
  }
}

const block = (name, img) => img.save(`blocks/${name}.png`);
/** 机壳底座 */
function casing(size, c = C.andesite) {
  const s = size * 32, m = new Img(s);
  m.bevel(0, 0, s, s, C.dark);
  m.bevel(3, 3, s - 6, s - 6, c);
  for (const [x, y] of [[7, 7], [s - 7, 7], [7, s - 7], [s - 7, s - 7]]) { m.circle(x, y, 2.2, shade(c, 0.6)); m.circle(x - 0.5, y - 0.5, 1, shade(c, 1.3)); }
  return m;
}
function gear(s, r, teeth, body, depth) {
  const m = new Img(s), c = s / 2;
  m.each((x, y) => {
    const d = Math.hypot(x - c, y - c), a = Math.atan2(y - c, x - c);
    const tooth = Math.cos(a * teeth) > -0.1;
    if (d > (tooth ? r : r - depth)) return null;
    return shade(body, d > r - depth - 2 ? 0.86 : (c - x + c - y) / r > 0.3 ? 1.14 : 1);
  });
  for (let i = 0; i < 4; i++) {
    const a = (i * Math.PI) / 2;
    m.line(c, c, c + Math.cos(a) * r * 0.55, c + Math.sin(a) * r * 0.55, Math.max(3, r * 0.2), shade(body, 0.68));
  }
  m.ball(c, c, Math.max(4, r * 0.25), C.iron);
  m.rect(c - 2, c - 2, 4, 4, C.out);
  return m.outline();
}

// ---------- 传动 ----------
{
  const rod = new Img(32);
  rod.rect(0, 11, 32, 10, C.out);
  rod.rect(0, 12, 32, 2, shade(C.iron, 1.2)); rod.rect(0, 14, 32, 4, C.iron); rod.rect(0, 18, 32, 2, shade(C.iron, 0.7));
  const base = new Img(32);
  rod.p.forEach((c, i) => c && (base.p[i] = c));
  block('create-shaft'.slice(7), base);
  for (let f = 0; f < 4; f++) {
    const m = new Img(32);
    for (let x = f * 2; x < 32; x += 8) m.rect(x, 12, 2, 8, shade(C.iron, 0.55));
    block(`shaft-frame${f}`, m);
  }
}
const plate = (r, c) => { const m = new Img(32); m.ball(16, 16, r, c); return m.outline(); };
block('cogwheel', plate(5, C.woodD));
block('cogwheel-spin', gear(36, 17, 8, C.woodL, 5));
block('large-cogwheel', plate(6, C.woodD));
block('large-cogwheel-spin', gear(64, 31, 16, C.wood, 6));
block('gearbox', casing(1, C.woodL));
block('gearbox-spin', gear(32, 10, 6, C.iron, 3));

function arrowBox(body, mark) {
  const m = casing(1, body);
  m.rect(2, 12, 28, 8, C.out); m.rect(2, 13, 28, 6, C.iron);
  m.rect(9, 7, 14, 18, C.out); m.bevel(10, 8, 12, 16, mark);
  m.line(22, 16, 29, 16, 3, C.white); m.line(25, 11, 30, 16, 3, C.white); m.line(25, 21, 30, 16, 3, C.white);
  return m;
}
block('clutch', arrowBox(C.andesite, C.green));
block('clutch-on', arrowBox(C.andesite, C.red));
block('gearshift', arrowBox(C.woodL, C.andesite));
block('gearshift-on', arrowBox(C.woodL, C.water));
block('speed-controller', arrowBox(C.brass, C.dark));
{
  const m = casing(1, C.andesite);
  m.circle(16, 16, 11, C.out); m.circle(16, 16, 10, C.white);
  m.each((x, y) => { const d = Math.hypot(x - 16, y - 16); return d < 10 && d > 7 && y < 16 && (x > 21 ? C.red : x < 11 ? C.green : null); });
  block('stressometer', m);
  const n = new Img(32); n.line(16, 16, 25, 16, 2.4, C.red); n.circle(16, 16, 2.5, C.out);
  block('stressometer-spin', n);
}

// ---------- 动力源 ----------
{
  block('hand-crank', casing(1, C.woodL));
  const m = new Img(32); m.line(16, 16, 27, 8, 5, C.woodD); m.ball(27, 8, 4, C.brass); m.ball(16, 16, 5, C.iron);
  block('hand-crank-spin', m.outline());
}
{
  const base = casing(2, C.stone); base.circle(32, 32, 26, C.out); base.circle(32, 32, 24, shade(C.water, 0.55));
  block('water-wheel', base);
  const w = new Img(64);
  for (let i = 0; i < 8; i++) {
    const a = (i * Math.PI) / 4, cs = Math.cos(a), sn = Math.sin(a);
    w.line(32, 32, 32 + cs * 27, 32 + sn * 27, 4, C.woodD);
    w.line(32 + cs * 27 - sn * 1, 32 + sn * 27 + cs * 1, 32 + cs * 25 - sn * 8, 32 + sn * 25 + cs * 8, 5, C.woodL);
  }
  w.each((x, y) => { const d = Math.hypot(x - 32, y - 32); return d > 18 && d < 22 && C.wood; });
  w.ball(32, 32, 7, C.iron); w.rect(30, 30, 4, 4, C.out);
  block('water-wheel-spin', w.outline());
}
{
  const base = casing(3, C.woodL); base.circle(48, 48, 22, C.out); base.circle(48, 48, 20, C.woodD);
  block('windmill', base);
  const w = new Img(96);
  for (let i = 0; i < 4; i++) {
    const a = (i * Math.PI) / 2 + 0.01, cs = Math.cos(a), sn = Math.sin(a);
    w.each((x, y) => {
      const u = (x - 48) * cs + (y - 48) * sn, v = -(x - 48) * sn + (y - 48) * cs;
      if (u < 12 || u > 46 || v < 0 || v > 15) return null;
      return Math.floor(u) % 9 < 2 || v > 13 ? C.wood : C.white;
    });
    w.line(48, 48, 48 + cs * 47, 48 + sn * 47, 4, C.woodD);
  }
  w.ball(48, 48, 9, C.brass); w.rect(45, 45, 6, 6, C.out);
  block('windmill-spin', w.outline());
}
{
  const m = casing(2, C.copper);
  m.bevel(10, 8, 20, 48, C.brass); m.bevel(36, 10, 18, 18, C.dark);
  m.circle(45, 19, 5, hex('ffb347')); m.circle(45, 20, 3, hex('ffe08a'));
  m.circle(20, 18, 5, C.out); m.circle(20, 18, 3, C.white);
  for (let y = 30; y < 52; y += 6) m.rect(12, y, 16, 2, shade(C.brass, 0.65));
  block('steam-engine', m);
  const s = gear(64, 12, 8, C.iron, 3), o = new Img(64);
  s.p.forEach((c, i) => { const x = (i % 64), y = Math.floor(i / 64); if (c) o.set(x, y, c); });
  block('steam-engine-spin', o);
}
{
  const m = casing(1, C.brass); m.circle(16, 16, 11, C.out); m.circle(16, 16, 10, C.copper);
  for (let i = 0; i < 8; i++) m.line(16, 16, 16 + Math.cos(i * 0.785) * 10, 16 + Math.sin(i * 0.785) * 10, 1.5, shade(C.copper, 0.65));
  block('electric-motor', m);
  block('electric-motor-spin', gear(32, 8, 6, C.iron, 3));
}
{
  const m = casing(2, C.andesite); m.circle(32, 32, 24, C.out); m.circle(32, 32, 22, C.copper); m.circle(32, 32, 16, C.dark);
  for (const x of [8, 56]) for (const y of [8, 56]) m.ball(x, y, 4, C.brass);
  block('alternator', m);
  const r = new Img(64);
  for (let i = 0; i < 3; i++) { const a = (i * Math.PI * 2) / 3; r.line(32, 32, 32 + Math.cos(a) * 13, 32 + Math.sin(a) * 13, 7, C.iron); }
  r.ball(32, 32, 6, C.brass);
  block('alternator-spin', r.outline());
}

// ---------- 机械 ----------
{
  const m = casing(1, C.andesite); m.circle(16, 16, 13, C.out); m.circle(16, 16, 12, C.dark);
  block('millstone', m);
  const t = new Img(32); t.ball(16, 16, 10, C.stoneL);
  for (let i = 0; i < 3; i++) t.line(16, 16, 16 + Math.cos(i * 2.09) * 9, 16 + Math.sin(i * 2.09) * 9, 2, C.stone);
  t.ball(16, 16, 3.5, C.woodL);
  block('millstone-top', t);
}
{
  const m = casing(2, C.andesite); m.circle(32, 32, 24, C.out); m.circle(32, 32, 22, C.stone); m.circle(32, 32, 19, C.dark);
  block('mechanical-mixer', m);
  const t = new Img(64);
  for (let i = 0; i < 4; i++) { const a = i * 1.5708; t.line(32, 32, 32 + Math.cos(a) * 15, 32 + Math.sin(a) * 15, 4, C.iron); t.line(32 + Math.cos(a) * 15, 32 + Math.sin(a) * 15, 32 + Math.cos(a + 0.45) * 16, 32 + Math.sin(a + 0.45) * 16, 4, C.iron); }
  t.ball(32, 32, 6, C.brass);
  block('mechanical-mixer-top', t.outline());
}
{
  const m = casing(2, C.andesite); m.rect(12, 12, 40, 40, C.out); m.rect(14, 14, 36, 36, C.dark);
  for (const x of [4, 52]) m.bevel(x, 16, 8, 32, C.woodL);
  block('mechanical-press', m);
  const t = new Img(64); t.bevel(17, 17, 30, 30, C.iron); t.bevel(23, 23, 18, 18, shade(C.iron, 0.85)); t.ball(32, 32, 5, C.brass);
  block('mechanical-press-top', t.outline());
}
{
  const m = casing(2, C.andesite); m.rect(6, 12, 52, 40, C.out); m.rect(8, 14, 48, 36, C.dark);
  block('crushing-wheel', m);
  const t = new Img(64);
  for (const cx of [20, 44]) {
    const g = gear(30, 13, 8, C.stoneL, 4);
    g.p.forEach((c, i) => c && t.set((i % 30) + cx - 15, Math.floor(i / 30) + 17, c));
  }
  // 静止时两个轮齿叠成一组；转动时整体抖动表现碾压
  block('crushing-wheel-top', t);
}
{
  const m = casing(1, C.andesite); m.circle(16, 16, 13, C.out); m.circle(16, 16, 12, C.dark);
  block('encased-fan', m);
  const t = new Img(32);
  for (let i = 0; i < 4; i++) { const a = i * 1.5708; t.line(16, 16, 16 + Math.cos(a) * 9, 16 + Math.sin(a) * 9, 3, C.iron); t.circle(16 + Math.cos(a + 0.35) * 7.5, 16 + Math.sin(a + 0.35) * 7.5, 3.3, C.stoneL); }
  t.ball(16, 16, 3, C.brass);
  block('encased-fan-top', t);
}
{
  const m = casing(2, C.brass); m.rect(8, 22, 48, 20, C.out); m.rect(10, 24, 44, 16, C.dark);
  for (let x = 12; x < 52; x += 8) m.rect(x, 24, 2, 16, C.stone);
  block('deployer', m);
  const t = new Img(64);
  t.line(12, 12, 29, 29, 6, C.iron); t.line(52, 52, 35, 35, 6, C.iron);
  t.ball(12, 12, 6, C.woodL); t.ball(52, 52, 6, C.woodL); t.ball(29, 29, 4, C.copper); t.ball(35, 35, 4, C.copper);
  block('deployer-top', t.outline());
}
{
  const m = casing(2, C.woodL); m.rect(8, 8, 48, 48, C.woodD);
  for (let y = 12; y < 54; y += 10) m.rect(10, y, 44, 4, shade(C.woodD, 0.75));
  block('harvester', m);
  const t = new Img(64);
  for (const x of [18, 32, 46]) for (const y of [18, 32, 46]) { t.circle(x - 2, y - 1, 3.5, C.leaf); t.circle(x + 2, y + 1, 3.5, shade(C.leaf, 0.82)); }
  block('harvester-top', t.outline());
}
{
  const m = casing(2, C.andesite); m.circle(32, 32, 20, C.out); m.circle(32, 32, 18, C.dark);
  block('mechanical-drill', m);
  const r = new Img(64);
  for (let i = 0; i < 4; i++) { const a = i * 1.5708; r.line(32, 32, 32 + Math.cos(a) * 16, 32 + Math.sin(a) * 16, 7, C.iron); r.line(32 + Math.cos(a) * 16, 32 + Math.sin(a) * 16, 32 + Math.cos(a + 0.5) * 17, 32 + Math.sin(a + 0.5) * 17, 4, C.iron); }
  block('mechanical-drill-rotator', r.outline());
  const t = new Img(64); t.ball(32, 32, 9, C.brass);
  block('mechanical-drill-top', t.outline());
  const it = new Img(64); it.circle(32, 32, 5, C.white);
  block('mechanical-drill-item', it);
}
{
  const m = casing(1, C.andesite); m.ball(16, 16, 9, C.brass);
  m.line(22, 16, 30, 16, 2, C.white); m.line(26, 12, 30, 16, 2, C.white); m.line(26, 20, 30, 16, 2, C.white);
  block('mechanical-arm', m);
  const a = new Img(64);
  a.line(32, 32, 46, 36, 5, C.woodL); a.line(46, 36, 54, 32, 4, C.brass);
  a.line(54, 32, 59, 28, 2.5, C.iron); a.line(54, 32, 59, 36, 2.5, C.iron); a.ball(46, 36, 3, C.iron); a.ball(32, 32, 5, C.iron);
  block('mechanical-arm-arm', a.outline());
}
{
  // 炮塔朝上绘制
  const t = new Img(64);
  t.bevel(18, 30, 28, 24, C.woodL); t.bevel(24, 8, 16, 30, C.copper); t.rect(22, 8, 20, 6, C.brass);
  t.rect(27, 8, 10, 4, C.out); t.ball(32, 42, 8, C.andesite); t.bevel(12, 36, 8, 14, C.dark); t.bevel(44, 36, 8, 14, C.dark);
  block('potato-cannon', t.outline());
}
// 锌矿（3 个变体）
for (let v = 1; v <= 3; v++) {
  const m = new Img(32);
  const spots = [[[8, 9, 5], [22, 15, 6], [12, 24, 4]], [[20, 8, 5], [9, 18, 6], [23, 24, 4]], [[10, 10, 4], [21, 21, 6], [24, 7, 3]]][v - 1];
  for (const [x, y, r] of spots) m.ball(x, y, r, hex('b9d6c4'));
  block(`ore-zinc${v}`, m.outline(hex('4d665a')));
}

// ---------- 物品 ----------
const item = (name, m) => m.outline().save(`items/${name}.png`);
function ingot(c) {
  const m = new Img(32);
  m.each((x, y) => { const top = 9, bot = 23; if (y < top || y > bot) return null; const k = (y - top) / (bot - top); if (x < 8 - k * 4 || x > 24 + k * 4) return null; return shade(c, y < 14 ? 1.25 : x > 22 ? 0.74 : 1); });
  return m;
}
function sheet(c) {
  const m = new Img(32);
  m.each((x, y) => { const u = x + y * 0.5; if (y < 7 || y > 25 || u < 11 || u > 37) return null; return shade(c, y > 22 ? 0.7 : (x + y) % 11 < 3 ? 1.25 : 1); });
  return m;
}
function crushed(c) {
  const m = new Img(32);
  for (const [x, y, r] of [[10, 20, 6], [20, 22, 6], [16, 13, 6], [24, 14, 3.5], [7, 11, 3], [15, 24, 4]]) m.ball(x, y, r, c);
  return m;
}
item('andesite-alloy', ingot(hex('a9b0a3')));
item('zinc', ingot(hex('b9d6c4')));
item('brass', ingot(hex('e8bc58')));
item('copper-sheet', sheet(hex('e59a6f')));
item('titanium-sheet', sheet(hex('9fb1ee')));
item('crushed-copper', crushed(hex('c0785a')));
item('crushed-lead', crushed(hex('8d7fb3')));
item('crushed-titanium', crushed(hex('7486c4')));
{
  const m = new Img(32);
  m.ball(16, 13, 8, hex('ff7d88')); m.rect(8, 13, 16, 7, hex('ff7d88')); m.rect(11, 10, 3, 6, C.white);
  m.bevel(8, 20, 16, 5, C.copper); m.rect(11, 25, 3, 5, C.iron); m.rect(18, 25, 3, 5, C.iron);
  item('electron-tube', m);
}
{
  const g = gear(32, 13, 10, C.brass, 3);
  g.circle(16, 16, 5, C.dark); g.ball(16, 16, 3, C.red);
  g.save('items/precision-mechanism.png');
}
{
  const m = new Img(32);
  m.each((x, y) => { const u = (x - 16) * 0.8 + (y - 16) * 0.6, v = -(x - 16) * 0.6 + (y - 16) * 0.8; return (u * u) / 144 + (v * v) / 64 <= 1 && shade(hex('c9a45c'), x + y < 27 ? 1.18 : x + y > 40 ? 0.8 : 1); });
  for (const [x, y] of [[12, 13], [19, 18], [15, 21], [20, 11]]) m.circle(x, y, 1.3, C.woodD);
  item('potato', m);
}

// 模组图标
{
  const m = new Img(128);
  m.bevel(0, 0, 128, 128, hex('3a3f4b'));
  const a = gear(84, 40, 14, C.brass, 9), b = gear(56, 26, 9, C.andesite, 8);
  a.p.forEach((c, i) => c && m.set((i % 84) + 8, Math.floor(i / 84) + 36, c));
  b.p.forEach((c, i) => c && m.set((i % 56) + 66, Math.floor(i / 56) + 10, c));
  m.save('../icon.png');
}
console.log('sprites ok');
