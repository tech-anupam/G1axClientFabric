<div align="center">

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9689ac3941bdc49019b153ec9b7fa17b8284ad2c_350.webp" width="120" alt="G1ax Client logo" />

# G1ax Client

**A premium, fully-original Minecraft client for Fabric 1.21.11 — modern desktop-style UI, buttery-smooth animations, powerful FPS-boosting modules, and a fully draggable & resizable HUD editor.**

*Zero pixelation. Zero bloat. Zero skidded code.*

<br/>

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.19.3+-DBB78A?style=for-the-badge)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21+-E76F51?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Version](https://img.shields.io/badge/Version-0.1.0-6C63FF?style=for-the-badge)](https://github.com/tech-anupam/G1axClientFabric)
[![Client Side](https://img.shields.io/badge/Environment-Client--Side-4CC9F0?style=for-the-badge)](#-installation)

[![Modrinth](https://img.shields.io/badge/Modrinth-tech.anupam-1BD96A?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/user/tech.anupam)
[![Website](https://img.shields.io/badge/Website-anupambuilds.store-FF6B6B?style=for-the-badge&logo=googlechrome&logoColor=white)](https://anupambuilds.store)
[![GitHub](https://img.shields.io/badge/GitHub-tech--anupam-181717?style=for-the-badge&logo=github)](https://github.com/tech-anupam/G1axClientFabric)
[![License](https://img.shields.io/badge/License-All_Rights_Reserved-B5179E?style=for-the-badge)](LICENSE)

<br/>

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9148984de7f01dcdab6216ef7ae8f628a9702a66.png" width="85%" alt="G1ax Client mod menu — modern floating window with module cards, category rail and live search" />

<br/><br/>

**[Features](#-why-g1ax-client) • [Modules](#-modules) • [HUD Widgets](#-hud-widgets) • [Screenshots](#-screenshots) • [Installation](#-installation) • [Building](#%EF%B8%8F-building-from-source) • [Roadmap](#%EF%B8%8F-roadmap) • [FAQ](#-faq)**

</div>

---

## ✨ Why G1ax Client?

Most Minecraft clients fall into two camps: heavy closed launchers, or open mods with dated, pixelated GUIs. **G1ax Client** takes a third path — a **100% original, hand-built client framework** with the visual polish of Lunar or Feather, running as a single lightweight Fabric mod on the latest Minecraft.

<details open>
<summary><b>✅ Why choose G1ax?</b></summary>

- Modern desktop-style UI
- Latest Minecraft support (1.21.11)
- Open source on GitHub
- No launcher or account required
- No telemetry or ads
- Single Fabric `.jar`
- 100% original codebase

</details>

## 🏆 Highlights

- 🖥️ True desktop-grade UI
- 🔤 Crisp Inter & Resource Pack font support
- 🚀 Performance focused
- 🎛️ Floating animated menu
- 🧩 22 modules
- 📊 24 HUD widgets
- 🖱️ Drag-and-drop & Resizable HUD editor (0.4x - 2.5x)
- 💾 Profile-based configs
- 🛡️ Crash-guarded service kernel

---

# 🧩 Modules

> **Open Menu:** <kbd>`</kbd> *(configurable in Controls → Key Binds)*

<details open>
<summary><b>⚔️ Combat (3)</b></summary>

- Auto Respawn
- Hitboxes
- Low Fire

</details>

<details open>
<summary><b>🎨 Render (9)</b></summary>

- Fullbright
- Zoom
- Crosshair
- Freelook
- No Hurt Cam
- Time Changer
- No Potion Toast
- Nametag Hide
- Block Outline

</details>

<details>
<summary><b>🏃 Movement (2)</b></summary>

- Toggle Sprint
- Toggle Sneak

</details>

<details>
<summary><b>⚡ Utility & Performance (4)</b></summary>

- Performance
- Dynamic FPS
- Entity Culling
- Particle Limit

</details>

<details>
<summary><b>🖥️ Client (2)</b></summary>

- Appearance
- Interface

</details>

---

# 📊 HUD Widgets

> Open the **HUD Editor** to position and scale widgets anywhere (mouse wheel or click to resize 0.4x .. 2.5x).

<details open>
<summary><b>Widgets (24)</b></summary>

- FPS
- Clock
- Coordinates
- Server IP
- Ping
- Reach Display
- Keystrokes
- Arrow Count
- CPS
- Pot Count
- Speed
- Totem Count
- Potion Status
- Armor Status
- Direction Tape (Compass)
- Biome
- Day Count
- Memory
- TPS
- Scoreboard
- Inventory HUD
- Off-hand
- Combo Counter
- Target HUD

</details>

---

## ⌨️ Keybinds

| Action | Default |
|---------|---------|
| Open G1ax Menu | <kbd>DELETE</kbd> |

> Every module supports its own customizable keybind. The main menu key is fully rebindable in Options → Controls → Key Binds under **G1ax Client**.

## 📸 Screenshots

<div align="center">

### Main Menu — clean, centered, ambient particles
<img src="https://cdn.modrinth.com/data/Zq68rafb/images/2cdb96d2ee06a35b5b08ac42b55da6b8911a5456.png" width="80%" alt="G1ax Client custom main menu with centered wordmark and flat modern buttons" />

### Mod Menu — floating window over the blurred game
<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9148984de7f01dcdab6216ef7ae8f628a9702a66.png" width="80%" alt="G1ax Client mod menu with category rail, live search and module cards with switches" />

### HUD Editor — live drag-and-drop & mouse-wheel scaling canvas
<img src="https://cdn.modrinth.com/data/Zq68rafb/images/3d93708bb87fc60ca4c6ee1caae2fcd1b9d4f2bd.png" width="80%" alt="G1ax Client HUD editor canvas showing widgets, guides, and scale indicators" />

</div>

---

## 📦 Installation

1. Install **[Fabric Loader](https://fabricmc.net/)** for **Minecraft 1.21.11**.
2. Download **`g1ax-client-0.1.0.jar`** from [Modrinth](https://modrinth.com/user/tech.anupam) or [Releases](https://github.com/tech-anupam/G1axClientFabric/releases).
3. Drop the `.jar` into your `.minecraft/mods` folder.
4. Launch the game, press <kbd>`</kbd> to open the menu!

---

## 🛠️ Building from Source

```bash
git clone https://github.com/tech-anupam/G1axClientFabric.git
cd G1axClientFabric
./gradlew build
```

The compiled mod JAR will be output to `build/libs/g1ax-client-0.1.0.jar`.

---

## 📄 License

All Rights Reserved © 2026 **tech-anupam**.
