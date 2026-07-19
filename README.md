<div align="center">

<img src=".github/assets/logo.png" width="120" alt="G1ax Client logo" />

# G1ax Client

**A premium, fully-original Minecraft client for Fabric 1.21.11 — modern desktop-style UI, buttery-smooth animations, powerful FPS-boosting modules, and a fully draggable HUD editor.**

*Zero pixelation. Zero bloat. Zero skidded code.*

<br/>

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.19.3+-DBB78A?style=for-the-badge)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21+-E76F51?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Version](https://img.shields.io/badge/Version-0.1.0-6C63FF?style=for-the-badge)](https://github.com/tech-anupam)
[![Client Side](https://img.shields.io/badge/Environment-Client--Side-4CC9F0?style=for-the-badge)](#-installation)

[![Modrinth](https://img.shields.io/badge/Modrinth-tech.anupam-1BD96A?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/user/tech.anupam)
[![Website](https://img.shields.io/badge/Website-anupambuilds.store-FF6B6B?style=for-the-badge&logo=googlechrome&logoColor=white)](https://anupambuilds.store)
[![GitHub](https://img.shields.io/badge/GitHub-tech--anupam-181717?style=for-the-badge&logo=github)](https://github.com/tech-anupam)
[![License](https://img.shields.io/badge/License-All_Rights_Reserved-B5179E?style=for-the-badge)](LICENSE)

<br/>

<img src=".github/assets/mod-menu.png" width="85%" alt="G1ax Client mod menu — modern floating window with module cards, category rail and live search" />

<br/><br/>

**[Features](#-why-g1ax-client) • [Modules](#-modules) • [HUD Widgets](#-hud-widgets) • [Screenshots](#-screenshots) • [Installation](#-installation) • [Building](#%EF%B8%8F-building-from-source) • [Roadmap](#%EF%B8%8F-roadmap) • [FAQ](#-faq)**

</div>

---

## ✨ Why G1ax Client?

Most Minecraft clients fall into two camps: heavy closed launchers, or open mods with dated, pixelated GUIs. **G1ax Client** takes a third path — a **100% original, hand-built client framework** with the visual polish of Lunar or Feather, running as a single lightweight Fabric mod on the latest Minecraft.

| | G1ax Client | Typical "big" clients | Typical open clients |
|---|:---:|:---:|:---:|
| Modern desktop-style UI (no pixel fonts) | ✅ | ✅ | ❌ |
| Runs on **latest** Minecraft (1.21.11) | ✅ | ⚠️ often delayed | ⚠️ varies |
| Source published on GitHub | ✅ | ❌ | ✅ |
| No account / login required | ✅ | ❌ | ✅ |
| No telemetry, no ads, no launcher | ✅ | ❌ | ✅ |
| Single Fabric `.jar` — works with your mods | ✅ | ❌ | ✅ |
| 100% original code (no skidded bases) | ✅ | — | ⚠️ varies |

### 🏆 Highlights

- 🖥️ **True desktop-grade UI** — a custom render engine draws rounded panels, soft shadows and glows from runtime-generated SDF textures. No stretched vanilla nine-slices, no blurry scaling.
- 🔤 **Crisp TTF typography everywhere** — the [Inter](https://rsms.me/inter/) typeface is baked at your real framebuffer resolution, so text is pixel-perfect at *any* GUI scale. Even **vanilla menus** are restyled with Inter.
- 🚀 **Performance first** — Dynamic FPS, Entity Culling, Particle Limit, telemetry removal and weather-render control, all toggleable in two clicks.
- 🎛️ **Floating mod menu** — press <kbd>`</kbd> (grave) in-game for a compact, blurred, animated window with live search, category rail and per-module settings.
- 🧩 **14 modules + 14 HUD widgets** — everything from Zoom and Freelook to Keystrokes, CPS and Armor Status.
- 🖱️ **Drag-anywhere HUD editor** — free-form canvas; place every widget exactly where you want it.
- 💾 **Profile-based config** — atomic JSON writes to `.minecraft/g1ax/profiles/`, corrupt files auto-quarantined. Your setup never silently breaks.
- 🛡️ **Crash-guarded service kernel** — every subsystem boots through a supervised service registry; if one service fails, the game keeps running.

---

## 🧩 Modules

Every module has its own settings pane and an assignable **toggle keybind**.

### 🎨 Render

| Module | Purpose |
|---|---|
| **Fullbright** | See clearly in the dark — full gamma without shaders or potions |
| **Zoom** | Hold a key to smoothly zoom your view (OptiFine-style) |
| **Crosshair** | Custom crosshair styles replacing the vanilla one |
| **Freelook** | Hold a key for third-person front view without turning your character |
| **No Hurt Cam** | Remove the screen shake when taking damage |
| **Time Changer** | Lock the visual time of day — permanent sunset, noon, or night |

### 🏃 Movement

| Module | Purpose |
|---|---|
| **Toggle Sprint** | Sprint without holding the key |
| **Toggle Sneak** | Sneak without holding the key |

### ⚡ Utility & Performance

| Module | Purpose |
|---|---|
| **Performance** | Core optimization switches — disables telemetry, tutorial overhead and optional weather rendering *(on by default)* |
| **Dynamic FPS** | Save GPU and battery when the game is in the background |
| **Entity Culling** | Skip rendering far-away entities for a serious FPS boost |
| **Particle Limit** | Cap particle spawns to protect your framerate in fights |

### 🖥️ Client

| Module | Purpose |
|---|---|
| **Appearance** | Theme and visual preferences for the G1ax UI |
| **Interface** | Control how much of the vanilla game UI G1ax restyles (loading screens, backdrops, fonts) |

---

## 📊 HUD Widgets

All widgets are toggleable from the **Widgets** tab and freely draggable in the **HUD Editor**.

| Widget | Shows | Widget | Shows |
|---|---|---|---|
| **FPS** | Current framerate | **Clock** | Real-world time |
| **Coordinates** | Your X / Y / Z position | **Server IP** | Address of the current server |
| **Ping** | Latency to the server | **Reach Display** | Distance of your last hit |
| **Keystrokes** | Live WASD + mouse buttons | **Arrow Count** | Arrows left in your inventory |
| **CPS** | Clicks per second (L/R) | **Pot Count** | Splash potions remaining |
| **Speed** | Movement speed (blocks/s) | **Totem Count** | Totems of Undying remaining |
| **Potion Status** | Active effects + timers | **Armor Status** | Armor durability at a glance |

---

## 📸 Screenshots

<div align="center">

### Main Menu — clean, centered, ambient particles
<img src=".github/assets/main-menu.png" width="80%" alt="G1ax Client custom main menu with centered wordmark and flat modern buttons" />

### Mod Menu — floating window over the blurred game
<img src=".github/assets/mod-menu.png" width="80%" alt="G1ax Client mod menu with category rail, live search and module cards with switches" />

### Widgets Tab — one grid for every HUD element
<img src=".github/assets/widgets-tab.png" width="80%" alt="G1ax Client widgets tab with toggle cards and Edit Layout button" />

### HUD Editor — drag anything, anywhere
<img src=".github/assets/hud-editor.png" width="80%" alt="G1ax Client HUD editor with free drag-and-drop widget canvas" />

### Restyled loading & transition screens
<img src=".github/assets/loading-terrain.png" width="49%" alt="G1ax Client custom Loading Terrain screen with crisp TTF text" /> <img src=".github/assets/quit-screen.png" width="49%" alt="G1ax Client custom quit confirmation screen" />

</div>

---

## 📥 Installation

> **Requirements:** Minecraft **1.21.11** • [Fabric Loader](https://fabricmc.net/use/installer/) **0.19+** • [Fabric API](https://modrinth.com/mod/fabric-api) • **Java 21+**

1. Install **Fabric Loader** for Minecraft 1.21.11 using the [Fabric installer](https://fabricmc.net/use/installer/).
2. Download **Fabric API** and drop it into your `mods` folder.
3. Download the latest **G1ax Client** `.jar` from [Releases](../../releases) and drop it into `mods` too.
4. Launch the game — you'll be greeted by the G1ax main menu.
5. In a world, press <kbd>`</kbd> **(grave / tilde key)** to open the mod menu.

> 💡 G1ax Client is **fully client-side** — it works in singleplayer and on any server, and plays nicely alongside your other Fabric mods (Sodium, etc.).

---

## 🛠️ Building from Source

```bash
git clone https://github.com/tech-anupam/G1axClientSideMod.git
cd G1axClientSideMod
./gradlew build        # Windows: gradlew.bat build
```

The built jar lands in `build/libs/`.

| Toolchain | Version |
|---|---|
| Java | 21 |
| Gradle | 9.6.1 (wrapper included) |
| Fabric Loom | 1.17.x |
| Mappings | Yarn `1.21.11+build.6` |

---

## 🏗️ Architecture

G1ax Client is built as a **service kernel**, not a pile of static managers:

```
G1axClient (entrypoint)
 └─ G1ax.boot() ──────────────── crash-guarded ServiceRegistry
     ├─ EventBus                 annotation-based, prioritized events
     ├─ ConfigManager            atomic JSON profiles + corruption quarantine
     ├─ ThemeManager             color system & theming
     ├─ AnimationEngine          eased, time-based animation values
     ├─ Renderer                 SDF rounded rects, shadows, glows, true pills
     ├─ FontManager              Inter TTF baked at framebuffer resolution
     ├─ ModuleManager            modules, settings, keybinds
     ├─ HudManager               widget registry + positions
     ├─ GuiService               ClickGui / HUD editor lifecycle
     └─ FabricBridge             the only seam into Fabric/Mixin land
```

- **Custom render engine** — rounded/shadow/glow shapes are 9-sliced from runtime-generated SDF alpha masks and tinted at draw time. No shipped textures, no scaling artifacts.
- **Framebuffer-resolution text** — fonts are rasterized at `logical px × GUI scale` and drawn under an inverse-scale matrix. This is why the UI looks like a web app, not a Minecraft screen.
- **Minimal mixin surface** — game hooks go through a single `GameHooks` seam, keeping mixins thin and update-friendly.

---

## 🗺️ Roadmap

- [ ] 🔔 Toast notification system
- [ ] ⌨️ Command system (`.commands` in chat)
- [ ] 🏷️ Nametags module
- [ ] 🎯 Hit Color module
- [ ] 🎞️ Motion Blur module
- [ ] 📐 Per-widget settings (scale, color)
- [ ] 🧭 More HUD widgets & themes

Have an idea? [Open a feature request](../../issues/new?template=feature_request.yml)!

---

## ❓ FAQ

<details>
<summary><b>Is G1ax Client allowed on servers?</b></summary>
<br/>
G1ax Client contains no cheats — every module is a quality-of-life, cosmetic or performance feature comparable to Lunar/Feather/Badlion. As always, check your server's specific rules (e.g. some servers restrict Freelook in competitive modes).
</details>

<details>
<summary><b>Does it work with Sodium / Iris / other performance mods?</b></summary>
<br/>
Yes — G1ax Client is a standard Fabric mod and is designed to coexist with the usual performance stack.
</details>

<details>
<summary><b>Which Minecraft versions are supported?</b></summary>
<br/>
Currently <b>1.21.11</b> (latest). The project tracks new Minecraft releases closely.
</details>

<details>
<summary><b>Is this a hacked client?</b></summary>
<br/>
No. G1ax Client is a legit-play client in the spirit of Lunar and Feather: FPS boosts, HUD widgets and UI polish only.
</details>

<details>
<summary><b>Where is my config stored?</b></summary>
<br/>
<code>.minecraft/g1ax/profiles/&lt;name&gt;.json</code> — written atomically; corrupted files are quarantined to <code>.broken</code> instead of being overwritten.
</details>

---

## 🤝 Contributing

Bug reports, feature ideas and feedback are very welcome — please use the [issue templates](../../issues/new/choose).

> ⚠️ **Note on code:** G1ax Client is written 100% from scratch. Contributions must be original work — code copied from other clients will not be accepted.

---

## 📜 License

Copyright © 2026 [akatriggered](https://anupambuilds.store). **All rights reserved** — see [LICENSE](LICENSE).
The source is published for transparency and learning; redistribution or reuse in other projects requires written permission.

**Font:** [Inter](https://rsms.me/inter/) by Rasmus Andersson, used under the [SIL Open Font License](https://openfontlicense.org/).

---

<div align="center">

### 🌟 If you like G1ax Client, star the repo — it genuinely helps!

**[⬆ Back to top](#g1ax-client)**

<sub>

**G1ax Client** — Minecraft client • Fabric mod 1.21.11 • FPS boost • Lunar Client alternative • Feather Client alternative • Minecraft PvP client • HUD mod • Keystrokes mod • CPS counter • free open Minecraft client • custom Minecraft UI

</sub>

</div>
