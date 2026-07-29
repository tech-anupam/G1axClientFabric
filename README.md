<div align="center">

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9689ac3941bdc49019b153ec9b7fa17b8284ad2c_350.webp" width="120" alt="G1ax Client logo" />

# G1ax Client

A client-side Minecraft client for Fabric 1.21.11 featuring a desktop-inspired interface, configurable modules, performance improvements, and a customizable HUD editor.

<br/>

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.19.3+-DBB78A?style=for-the-badge)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21+-E76F51?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Version](https://img.shields.io/badge/Version-0.1.0-6C63FF?style=for-the-badge)](https://github.com/tech-anupam/G1axClientFabric)
[![Environment](https://img.shields.io/badge/Environment-Client--Side-4CC9F0?style=for-the-badge)](#installation)

[![Modrinth](https://img.shields.io/badge/Modrinth-tech.anupam-1BD96A?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/user/tech.anupam)
[![Website](https://img.shields.io/badge/Website-anupambuilds.store-FF6B6B?style=for-the-badge&logo=googlechrome&logoColor=white)](https://anupambuilds.store)
[![GitHub](https://img.shields.io/badge/GitHub-tech--anupam-181717?style=for-the-badge&logo=github)](https://github.com/tech-anupam/G1axClientFabric)
[![License](https://img.shields.io/badge/License-All_Rights_Reserved-B5179E?style=for-the-badge)](LICENSE)

<br/>

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9148984de7f01dcdab6216ef7ae8f628a9702a66.png" width="85%" alt="G1ax Client interface" />

<br/><br/>

**[Overview](#overview) • [Modules](#modules) • [HUD Widgets](#hud-widgets) • [Screenshots](#screenshots) • [Installation](#installation) • [Building](#building-from-source) • [License](#license)**

</div>

---

## Overview

G1ax Client is a client-side Fabric mod for Minecraft 1.21.11. It provides a desktop-inspired interface with configurable gameplay modules, performance settings, and a HUD editor for positioning and resizing on-screen widgets.

The client runs as a standard Fabric mod and does not require a separate launcher.

### Features

- Desktop-inspired interface
- Client-side Fabric mod
- 22 built-in modules
- 24 HUD widgets
- Draggable and resizable HUD editor
- Profile-based configuration
- Performance settings
- Open source

---

# Modules

Open the client menu using the configured keybind (default: **Delete**).

<details open>
<summary><b>Combat (3)</b></summary>

- Auto Respawn
- Hitboxes
- Low Fire

</details>

<details open>
<summary><b>Render (9)</b></summary>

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
<summary><b>Movement (2)</b></summary>

- Toggle Sprint
- Toggle Sneak

</details>

<details>
<summary><b>Utility & Performance (4)</b></summary>

- Performance
- Dynamic FPS
- Entity Culling
- Particle Limit

</details>

<details>
<summary><b>Client (2)</b></summary>

- Appearance
- Interface

</details>

---

# HUD Widgets

The HUD editor allows widgets to be moved and resized directly in-game.

<details open>
<summary><b>Available Widgets (24)</b></summary>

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

## Keybinds

| Action | Default |
|---------|---------|
| Open G1ax Client | `Delete` |

Module keybinds can be configured from **Options → Controls → Key Binds**.

---

## Screenshots

<div align="center">

### Main Menu

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/2cdb96d2ee06a35b5b08ac42b55da6b8911a5456.png" width="80%" alt="G1ax Client Main Menu" />

### Client Interface

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/9148984de7f01dcdab6216ef7ae8f628a9702a66.png" width="80%" alt="G1ax Client Interface" />

### HUD Editor

<img src="https://cdn.modrinth.com/data/Zq68rafb/images/3d93708bb87fc60ca4c6ee1caae2fcd1b9d4f2bd.png" width="80%" alt="G1ax Client HUD Editor" />

</div>

---

## Installation

1. Install **Fabric Loader** for Minecraft **1.21.11**.
2. Install **Fabric API**.
3. Download the latest release from **Modrinth** or **GitHub Releases**.
4. Place the JAR file in the `.minecraft/mods` folder.
5. Launch Minecraft and press **Delete** to open the client.

---

## Building from Source

```bash
git clone https://github.com/tech-anupam/G1axClientFabric.git
cd G1axClientFabric
./gradlew build
```

The compiled JAR is generated in:

```text
build/libs/g1ax-client-0.1.0.jar
```

---

## License

All Rights Reserved © 2026 tech-anupam.
````
