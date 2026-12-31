# 机械动力 · 像素工厂移植版（Create: Mindustry Port）

> **语言 / Language**: [English（默认）](README.md) | **简体中文**

基于 [Create（机械动力）](https://github.com/Creators-of-Create/Create) 核心玩法、为 [像素工厂 Mindustry](https://github.com/Anuken/Mindustry) **v160.5** 重新用 Java 实现的非官方同人移植。旋转动力、传动杆、齿轮、应力网络与各类机械——**同一个 JAR 同时支持电脑桌面端（Windows/macOS/Linux）与安卓手机端**。

**模组作者：** `sayed1145`  
**适用游戏版本：** Mindustry v160.5（`minGameVersion: "160"`、`java: true`）

---

## 快速开始

| 平台 | 步骤 |
| --- | --- |
| **电脑** | 下载 [`packaged/create-mindustry.jar`](packaged/create-mindustry.jar) → 主菜单「模组」→「导入模组」→「从文件导入」→ 选择 jar → 重启游戏。 |
| **安卓手机** | 把同一个 jar 下载到手机 →「模组」→「导入模组」→「从文件导入」→ 选择 jar → 重启游戏。 |
| **跨端联机** | 房主和所有玩家必须安装**完全相同版本**的 jar 与 Mindustry；电脑与手机可进同一房间。 |
| **iOS** | 不支持：iOS 版 Mindustry 无法加载 Java 模组。 |

### 新手五分钟（沙盒或任意地图）
1. 手摇曲柄 → 传动杆 → 石磨，点击曲柄摇动。
2. 在水边造水车，用齿轮链把动力分给机器。
3. 机械搅拌器：铅 + 沙 → **安山合金**。
4. 机械压力机做铜板/钛板；鼓风机（接水）洗沙得锌；搅拌器熔炼黄铜。
5. 序列装配台做电子管与精密构件，解锁蒸汽引擎、转速控制器。

---

## 内容概览

- **24 种方块与机器、11 种材料**；完整图鉴与应力计算器见项目网页（亦提供完全单文件版 [`packaged/index.html`](packaged/index.html)）。
- **传动**：传动杆、齿轮、大齿轮、齿轮箱、离合器、反转齿轮箱、转速控制器、应力表。
- **动力源与电力**：手摇曲柄、水车、风车、蒸汽引擎、交流发电机、电动马达。
- **机械与防御**：石磨、机械搅拌器、机械压力机、粉碎轮、鼓风机、序列装配台、动力收割机、机械钻头、机械臂、土豆加农炮。

### 动力规则
- 32 转为 100% 机器速度，最高 400%（128 转）。
- 应力 = 机器系数 × 转速；超过网络容量时**整个网络停机**（红框）。
- 相邻齿轮反向；大齿轮与**对角线**上的小齿轮啮合（大带小 ×2，小带大 ÷2）。
- 传动杆只连接前后两端；齿轮与齿轮箱连接四面。
- 工作机械是动力末端，不会继续往下传：请用齿轮链/传动杆紧贴机器铺设。
- 同一部件被要求两种转速或超过 256 转会触发传动冲突停机（黄框）。

---

## 仓库结构

```
.
├── index.html                  # Vite 开发入口（源码）
├── src/                        # React + TypeScript 网页源码
├── public/                     # 图片、封面、介绍视频
├── mod/                        # Mindustry Java 模组源码与资源
│   ├── src/create/*.java       # Java 源码
│   ├── assets/                 # 贴图与语言包（en / zh_CN / zh_TW）
│   ├── mod.hjson               # 模组信息（author: sayed1145）
│   ├── build.sh                # 桌面 + 安卓双端构建脚本
│   ├── tools/                  # 贴图生成、视频辅助脚本
│   └── test/                   # 无头冒烟测试、联机测试
├── packaged/                   # 打包产物
│   ├── index.html              # 完全自包含的单文件网页
│   └── create-mindustry.jar    # 桌面 + 安卓通用模组 jar
├── README.md                   # English（默认）
├── README_zh_CN.md             # 简体中文
├── LICENSE                     # 本移植版 MIT 协议
└── CREATE_LICENSE.md           # Create 上游协议原文
```

---

## 从源码构建

需要 **JDK 17+**、官方 **Mindustry v160.5** 的 `Mindustry.jar`、Android build-tools 的 **d8**（`r8.jar`）以及 `android.jar`：

```bash
cd mod
MINDUSTRY_JAR=Mindustry.jar R8_JAR=r8.jar ANDROID_JAR=android.jar bash build.sh
```

`build.sh` 用 `javac --release 8` 生成桌面端 `.class`，并用 `d8 --min-api 14` 生成安卓端 `classes.dex`，再与 `mod.hjson`、贴图、语言包一起打进**同一个** `create-mindustry.jar`。

构建单文件网页：

```bash
npm install
npm run build
```

---

## 测试情况

- 官方 v160.5 无头服务端：**23/23 项功能断言通过**（`mod/test/SmokeTest.java`，含存档读档）。
- 官方 v160.5 服务端 + 桌面客户端联机：动力网络状态两端一致。
- 桌面客户端实机运行并录制演示视频（`public/trailer.mp4`）。
- **尚未在真实安卓手机上测试**（已用 d8 生成 `classes.dex`）；战役科技树进度与数值平衡也未完整游玩验证。

---

## 开源协议与署名（重要）

本项目完整遵守 [Create 的开源协议](CREATE_LICENSE.md)（原文复制自 [Creators-of-Create/Create/blob/dev/LICENSE.md](https://github.com/Creators-of-Create/Create/blob/dev/LICENSE.md)，仓库中已附上 `CREATE_LICENSE.md`）：

- **Create 的代码**采用 **MIT 协议**，版权归 The Create Team / The Creators of Create 所有；完整 MIT 声明见 [`CREATE_LICENSE.md`](CREATE_LICENSE.md) 与 [`mod/LICENSE`](mod/LICENSE)。
- **Create 的美术/模型/音效资源**（`src/main/resources/assets/`）为 **All Rights Reserved（保留所有权利）**。**本移植版未使用其中任何资源**：所有贴图均为本项目原创生成（见 `mod/tools/gen-sprites.mjs`）。
- 本项目自身代码以 [MIT 协议](LICENSE) 发布，Copyright (c) 2026 sayed1145，并保留对 The Create Team / The Creators of Create 的署名。
- 交流发电机与电动马达借鉴了附属模组 *Create Crafts & Additions* 的思路。
- 本项目为非官方同人移植，与 Create 团队及 Anuken（Mindustry 作者）**均无隶属或背书关系**。
- Mindustry 由 [Anuken](https://github.com/Anuken/Mindustry) 开发。

[English README](README.md) · [Create 上游协议 / Upstream license](CREATE_LICENSE.md)
