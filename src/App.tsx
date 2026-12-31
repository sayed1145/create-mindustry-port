import { useState } from "react";

const blockGroups = [
  {
    title: "传动",
    items: [
      ["shaft", "传动杆", "直线传递旋转"],
      ["cogwheel", "齿轮", "相邻反向，四面供能"],
      ["large-cogwheel", "大齿轮", "对角啮合，2 倍变速"],
      ["gearbox", "齿轮箱", "转弯与分流"],
      ["clutch", "离合器", "点击脱开或接合"],
      ["gearshift", "反转齿轮箱", "点击切换方向"],
      ["speed-controller", "转速控制器", "设定输出转速"],
      ["stressometer", "应力表", "指针显示负载"],
    ],
  },
  {
    title: "动力源与电力",
    items: [
      ["hand-crank", "手摇曲柄", "32 转 · 256 应力 · 30 秒"],
      ["water-wheel", "水车", "16 转 · 512 应力"],
      ["windmill", "风车", "最高 16 转 · 2048 应力"],
      ["steam-engine", "蒸汽引擎", "64 转 · 8192 应力 · 煤+水"],
      ["electric-motor", "电动马达", "耗电驱动，转速可调"],
      ["alternator", "交流发电机", "旋转变电力"],
    ],
  },
  {
    title: "机械与防御",
    items: [
      ["millstone", "石磨", "废料→沙，煤→石墨"],
      ["mechanical-mixer", "机械搅拌器", "安山合金、黄铜、硅"],
      ["mechanical-press", "机械压力机", "铜板、钛板"],
      ["crushing-wheel", "粉碎轮", "粉碎矿物"],
      ["encased-fan", "鼓风机", "清洗：矿物翻倍、洗沙得锌"],
      ["deployer", "序列装配台", "电子管、精密构件"],
      ["harvester", "动力收割机", "接水种土豆"],
      ["mechanical-drill", "机械钻头", "可开采钛"],
      ["mechanical-arm", "机械臂", "抓取并搬运物品"],
      ["potato-cannon", "土豆加农炮", "发射土豆的炮塔"],
    ],
  },
];

const materials = [
  ["andesite-alloy", "安山合金", "搅拌器：铅×1 + 沙×2 → ×2"],
  ["crushed-copper", "粉碎铜矿", "粉碎轮：铜；清洗后得铜×2"],
  ["crushed-lead", "粉碎铅矿", "粉碎轮：铅；清洗后得铅×2"],
  ["crushed-titanium", "粉碎钛矿", "粉碎轮：钛；清洗后得钛×2"],
  ["zinc", "锌锭", "鼓风机：沙×3"],
  ["copper-sheet", "铜板", "压力机：铜"],
  ["titanium-sheet", "钛板", "压力机：钛"],
  ["brass", "黄铜锭", "搅拌器：铜板 + 锌 → ×2"],
  ["electron-tube", "电子管", "装配台：硅 + 铜板"],
  ["precision-mechanism", "精密构件", "装配台：钛板 + 安山合金×2 + 黄铜"],
  ["potato", "土豆", "收割机 + 水"],
];

const sources = [
  { name: "手摇曲柄", cap: 8, rpm: 32 },
  { name: "水车", cap: 32, rpm: 16 },
  { name: "风车（开阔地）", cap: 128, rpm: 16 },
  { name: "蒸汽引擎", cap: 128, rpm: 64 },
];
const machines = [
  ["石磨", 4], ["搅拌器", 4], ["压力机", 8], ["粉碎轮", 8], ["鼓风机", 2], ["装配台", 8], ["收割机", 4], ["钻头", 4], ["机械臂", 2], ["发电机", 16],
] as const;

function Stepper({ value, onChange, label }: { value: number; onChange: (v: number) => void; label: string }) {
  const btn = "h-9 w-9 rounded border border-stone-600 text-lg hover:bg-stone-700 focus-visible:outline focus-visible:outline-amber-400";
  return (
    <div className="flex items-center justify-between gap-3 py-1">
      <span>{label}</span>
      <span className="flex items-center gap-2">
        <button className={btn} aria-label={`减少${label}`} onClick={() => onChange(Math.max(0, value - 1))}>−</button>
        <span className="w-6 text-center font-mono">{value}</span>
        <button className={btn} aria-label={`增加${label}`} onClick={() => onChange(Math.min(99, value + 1))}>+</button>
      </span>
    </div>
  );
}

function Calculator() {
  const [src, setSrc] = useState([0, 1, 0, 0]);
  const [mac, setMac] = useState<number[]>([1, 1, 1, 0, 0, 0, 0, 0, 0, 0]);
  const [gear, setGear] = useState(1);
  const base = Math.max(0, ...sources.map((s, i) => (src[i] ? s.rpm : 0)));
  const rpm = base * gear;
  const capacity = sources.reduce((a, s, i) => a + src[i] * s.cap * s.rpm, 0);
  const stress = machines.reduce((a, m, i) => a + mac[i] * m[1] * rpm, 0);
  const tooFast = rpm > 256;
  const over = stress > capacity;
  const status = base === 0 ? "还没有动力源" : tooFast ? "超速：超过 256 转会停机" : over ? "过载：整个网络停机" : `运转中：机器效率 ${Math.round(Math.min(rpm / 32, 4) * 100)}%`;
  const bad = base === 0 || tooFast || over;

  return (
    <div className="grid gap-8 md:grid-cols-2">
      <div>
        <h3 className="mb-2 font-bold text-amber-300">动力源</h3>
        {sources.map((s, i) => (
          <Stepper key={s.name} label={s.name} value={src[i]} onChange={(v) => setSrc(src.map((x, k) => (k === i ? v : x)))} />
        ))}
        <h3 className="mb-2 mt-5 font-bold text-amber-300">齿轮变速</h3>
        <div className="flex flex-wrap gap-2">
          {[0.5, 1, 2, 4, 8].map((g) => (
            <button key={g} onClick={() => setGear(g)} aria-pressed={gear === g}
              className={`rounded px-4 py-2 ${gear === g ? "bg-amber-400 text-stone-900" : "border border-stone-600"}`}>×{g}</button>
          ))}
        </div>
        <div className="mt-6 rounded-lg bg-stone-950 p-4" aria-live="polite">
          <div className="flex justify-between font-mono text-sm">
            <span>{rpm} RPM</span><span>应力 {stress} / {capacity}</span>
          </div>
          <div className="my-2 h-3 overflow-hidden rounded bg-stone-800">
            <div className={`h-full ${bad ? "bg-red-500" : "bg-emerald-400"}`} style={{ width: `${capacity ? Math.min(100, (stress / capacity) * 100) : 0}%` }} />
          </div>
          <p className={bad ? "text-red-400" : "text-emerald-300"}>{status}</p>
        </div>
      </div>
      <div>
        <h3 className="mb-2 font-bold text-amber-300">机器</h3>
        {machines.map((m, i) => (
          <Stepper key={m[0]} label={`${m[0]}（系数 ${m[1]}）`} value={mac[i]} onChange={(v) => setMac(mac.map((x, k) => (k === i ? v : x)))} />
        ))}
      </div>
    </div>
  );
}

const Section = ({ id, title, children }: { id: string; title: string; children: React.ReactNode }) => (
  <section id={id} className="mx-auto max-w-5xl scroll-mt-16 px-5 py-14">
    <h2 className="mb-6 border-l-4 border-amber-400 pl-3 text-2xl font-black">{title}</h2>
    {children}
  </section>
);

export default function App() {
  return (
    <div className="min-h-screen bg-stone-900 text-stone-200">
      <nav className="sticky top-0 z-10 border-b border-stone-700 bg-stone-900/95">
        <div className="mx-auto flex max-w-5xl flex-wrap items-center gap-x-5 gap-y-1 px-5 py-3 text-sm">
          <a href="#top" className="mr-auto flex items-center gap-2 font-bold">
            <img src="./img/icon.png" alt="" className="h-7 w-7 [image-rendering:pixelated]" />机械动力
          </a>
          {[["video", "视频"], ["install", "安装"], ["blocks", "图鉴"], ["calc", "应力计算器"], ["notes", "说明"]].map(([h, t]) => (
            <a key={h} href={`#${h}`} className="hover:text-amber-300">{t}</a>
          ))}
        </div>
      </nav>

      <header id="top" className="mx-auto max-w-5xl px-5 pb-4 pt-14">
        <h1 className="text-4xl font-black leading-tight text-amber-300 sm:text-6xl">机械动力</h1>
        <p className="mt-3 max-w-2xl text-lg">把 Minecraft 模组 Create 的旋转动力玩法带进像素工厂（Mindustry v160.5）。非官方移植，游戏内全中文，电脑和安卓手机用同一个 jar。</p>
        <p className="mt-2 max-w-2xl text-sm text-stone-400">移植的是核心玩法：24 种机器与传动方块、11 种材料。列车、活动结构、流体管道等尚未移植。</p>
        <div className="mt-7 flex flex-wrap gap-3">
          <a href="./create-mindustry-port.zip" download className="rounded-lg bg-amber-400 px-6 py-3 font-bold text-stone-900 hover:bg-amber-300">
            下载完整 ZIP（源码 + jar + 视频，约 8.5 MB）
          </a>
          <a href="./create-mindustry.jar" download className="rounded-lg border border-amber-400 px-6 py-3 font-bold text-amber-300 hover:bg-stone-800">
            只下载模组 jar（127 KB）
          </a>
        </div>
      </header>

      <Section id="video" title="一分钟介绍视频">
        <video className="w-full rounded-xl border border-stone-700 bg-black" controls playsInline preload="metadata" poster="./poster.jpg" src="./trailer.mp4" />
        <p className="mt-3 text-sm text-stone-400">游戏画面录自 v160.5 桌面客户端（用插件搭好的演示场景），字幕与配乐为后期添加。</p>
      </Section>

      <Section id="install" title="安装与上手">
        <div className="grid gap-4 md:grid-cols-3">
          {[
            ["电脑", "下载 jar → 游戏主菜单「模组」→「导入模组」→「从文件导入」→ 重启游戏。"],
            ["安卓手机", "把 jar 下载到手机，同样在「模组 → 导入模组 → 从文件导入」中选择，然后重启。iOS 版不支持 Java 模组。"],
            ["跨端联机", "房主和所有玩家安装同一版本的 jar，游戏版本保持一致，电脑和手机即可进同一房间。"],
          ].map(([t, d]) => (
            <div key={t} className="rounded-lg bg-stone-800 p-5">
              <h3 className="mb-2 font-bold text-amber-300">{t}</h3><p className="text-sm leading-7">{d}</p>
            </div>
          ))}
        </div>
        <ol className="mt-6 list-decimal space-y-2 pl-6">
          <li>手摇曲柄 → 传动杆 → 石磨，点击曲柄摇动。</li>
          <li>在水边造水车，用齿轮链紧贴机器供能。</li>
          <li>搅拌器用铅和沙做出安山合金，解锁更多机器。</li>
          <li>搭建「粉碎轮 → 鼓风机清洗」让矿物翻倍，再做黄铜与精密构件。</li>
        </ol>
      </Section>

      <Section id="blocks" title="方块与材料图鉴">
        {blockGroups.map((g) => (
          <div key={g.title} className="mb-8">
            <h3 className="mb-3 font-bold text-amber-300">{g.title}</h3>
            <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
              {g.items.map(([id, name, desc]) => (
                <li key={id} className="flex items-center gap-3 rounded-lg bg-stone-800 p-3">
                  <img src={`./img/${id}.png`} alt="" className="h-12 w-12 shrink-0 object-contain [image-rendering:pixelated]" />
                  <span><b className="block text-sm">{name}</b><span className="text-xs text-stone-400">{desc}</span></span>
                </li>
              ))}
            </ul>
          </div>
        ))}
        <h3 className="mb-3 font-bold text-amber-300">材料与配方</h3>
        <ul className="grid gap-x-8 sm:grid-cols-2">
          {materials.map(([id, name, how]) => (
            <li key={id} className="flex items-center gap-3 border-b border-stone-800 py-2 text-sm">
              <img src={`./img/items/${id}.png`} alt="" className="h-8 w-8 [image-rendering:pixelated]" />
              <b className="w-20 shrink-0">{name}</b><span className="text-stone-400">{how}</span>
            </li>
          ))}
        </ul>
      </Section>

      <Section id="calc" title="应力计算器">
        <p className="mb-5 text-sm leading-7 text-stone-400">
          应力 = 机器系数 × 转速，超过容量整个网络停机。相邻齿轮反向；大齿轮与对角线上的小齿轮啮合，大带小转速翻倍。这里假设所有机器处于同一转速。
        </p>
        <Calculator />
      </Section>

      <Section id="notes" title="测试范围与版权">
        <ul className="list-disc space-y-2 pl-6 leading-7">
          <li>官方无头服务端：23 项功能断言通过（传动、过载、冲突、各类机器、存档读档）。</li>
          <li>服务端 + 桌面客户端联机：抽查的动力网络状态两端一致。</li>
          <li><b className="text-amber-300">尚未在真实安卓手机上测试</b>；jar 内已包含安卓所需的 classes.dex。</li>
          <li>战役科技树进度和数值平衡没有完整游玩验证，欢迎试玩后反馈。</li>
          <li>Create 代码为 MIT 协议，但其美术、模型、音效保留所有权利：本模组用 Java 重新实现玩法，贴图全部原创。</li>
          <li>与 <a className="underline" href="https://github.com/Creators-of-Create/Create">Create</a> 团队及 <a className="underline" href="https://github.com/Anuken/Mindustry">Mindustry</a> 作者无隶属关系。</li>
        </ul>
      </Section>
    </div>
  );
}
