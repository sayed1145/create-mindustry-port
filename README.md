# Create: Mindustry Port (机械动力 · 像素工厂移植版)

> **Language / 语言**: **English** (default) | [简体中文](README_zh_CN.md)

An unofficial port of the core gameplay of [Create](https://github.com/Creators-of-Create/Create) into [Mindustry](https://github.com/Anuken/Mindustry) **v160.5**. Rotational power, shafts, gears, stress networks, and contraptions — written from scratch in Java, with **one single JAR that works on both Desktop (Windows/macOS/Linux) and Android**.

**Mod author:** `sayed1145`  
**Target game version:** Mindustry v160.5 (`minGameVersion: "160"`, `java: true`)

---

## Quick start

| Platform | Steps |
| --- | --- |
| **Desktop** | Download [`packaged/create-mindustry.jar`](packaged/create-mindustry.jar) → Main menu → **Mods** → **Import Mod** → **Import from file** → select the JAR → restart the game. |
| **Android** | Download the same JAR on your phone → **Mods** → **Import Mod** → **Import from file** → select the JAR → restart. |
| **Multiplayer** | Host and all players must install the exact same JAR and the same Mindustry version. Desktop and Android can play together. |
| **iOS** | Not supported: the iOS build of Mindustry does not load Java mods. |

### First five minutes (sandbox or any map)
1. Place a **Hand Crank** → **Shaft** → **Millstone**. Click the crank to start it.
2. Build a **Water Wheel** next to water and distribute power through a gear chain.
3. **Mechanical Mixer**: Lead + Sand → **Andesite Alloy**.
4. **Mechanical Press** makes Copper/Titanium Sheets; **Encased Fan** (with water) washes sand for Zinc; Mixer smelts Brass.
5. **Deployer** crafts Electron Tubes and Precision Mechanisms, unlocking the **Steam Engine** and **Speed Controller**.

---

## What's inside

- **24 blocks & machines**, **11 items** — see the in-game encyclopedia or the project website `index.html` (also available as a fully self-contained single file at [`packaged/index.html`](packaged/index.html)).
- **Transmission**: Shaft, Cogwheel, Large Cogwheel, Gearbox, Clutch, Gearshift, Speed Controller, Stressometer.
- **Power sources & electricity**: Hand Crank, Water Wheel, Windmill, Steam Engine, Alternator, Electric Motor.
- **Machines**: Millstone, Mechanical Mixer, Mechanical Press, Crushing Wheel, Encased Fan, Deployer, Harvester, Mechanical Drill, Mechanical Arm, Potato Cannon.
- **Interactive stress calculator** and image gallery in `index.html`.

### Power rules
- 32 RPM = 100% machine speed, up to 400% (128 RPM).
- Stress = machine coefficient × RPM. If stress exceeds network capacity, the **whole network stalls** (red frame).
- Adjacent cogwheels spin in opposite directions; a Large Cogwheel meshes **diagonally** with a Small Cogwheel (large→small ×2, small→large ÷2).
- Shafts connect front/back only; cogwheels and gearboxes connect on all four sides.
- Working machines are network endpoints — lay shafts/cogwheels directly against them.
- Conflicting speed demands or speeds above 256 RPM stall the network (yellow frame).

---

## Repository layout

```
.
├── index.html                  # Vite dev entry (source)
├── src/                        # React + TypeScript web app source
├── public/                     # Web images, poster, trailer video
├── mod/                        # Mindustry Java mod source & assets
│   ├── src/create/*.java       # Java sources
│   ├── assets/                 # Sprites, bundles (en / zh_CN / zh_TW)
│   ├── mod.hjson               # Mod metadata (author: sayed1145)
│   ├── build.sh                # Desktop + Android dual-target build script
│   ├── tools/                  # Sprite generator / video helper
│   └── test/                   # Headless smoke test & network test
├── packaged/                   # Ready-to-use build outputs
│   ├── index.html              # Fully self-contained single-file website
│   └── create-mindustry.jar    # Desktop + Android universal mod JAR
├── README.md                   # English (default)
├── README_zh_CN.md             # 简体中文
├── LICENSE                     # MIT license for this port
└── CREATE_LICENSE.md           # Upstream Create license (verbatim)
```

---

## Building from source

Requirements: **JDK 17+**, the official **Mindustry v160.5** `Mindustry.jar`, Android **build-tools `d8`** (`r8.jar`), and `android.jar`.

```bash
cd mod
MINDUSTRY_JAR=Mindustry.jar R8_JAR=r8.jar ANDROID_JAR=android.jar bash build.sh
```

`build.sh` compiles Java 8 bytecode (`.class`, for desktop) with `javac --release 8` and produces `classes.dex` via `d8 --min-api 14` (for Android), then packs **both** plus `mod.hjson`, sprites, and bundles into a single `create-mindustry.jar`.

To build the self-contained web page:

```bash
npm install
npm run build
```

---

## Testing status

- Official v160.5 headless server: **23/23 assertions passed** (`mod/test/SmokeTest.java`), including save/load.
- Official v160.5 server + desktop client multiplayer: power network state consistent.
- Desktop client live run recorded (`public/trailer.mp4`).
- **Not yet tested on a physical Android device** (`classes.dex` is generated by `d8`). Campaign tech-tree progression and balance are not fully playtested.

---

## License & attribution (important)

This project respects the upstream [Create license](CREATE_LICENSE.md) (copied verbatim from [Creators-of-Create/Create](https://github.com/Creators-of-Create/Create/blob/dev/LICENSE.md)):

- **Create's source code** is licensed under the **MIT License** — Copyright (c) The Create Team / The Creators of Create. The full MIT notice is included in [`CREATE_LICENSE.md`](CREATE_LICENSE.md) and [`mod/LICENSE`](mod/LICENSE).
- **Create's assets** (textures, models, sounds under `src/main/resources/assets/`) are **All Rights Reserved**. **This port uses none of them.** All sprites, UI icons, and audio-free content here are newly generated original works for this project (see `mod/tools/gen-sprites.mjs`).
- This project's own code is released under the [MIT License](LICENSE), Copyright (c) 2026 sayed1145, with attribution to The Create Team / The Creators of Create.
- The Alternator / Electric Motor mechanics are inspired by the *Create Crafts & Additions* addon concept.
- This is an unofficial fan port; it is **not affiliated with or endorsed by** the Create team or Anuken (Mindustry).
- Mindustry itself is developed by [Anuken](https://github.com/Anuken/Mindustry).

[简体中文版 README](README_zh_CN.md) · [Create 开源协议 / Upstream license](CREATE_LICENSE.md)
