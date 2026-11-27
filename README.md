# CS Knives for Nursultan

CS:GO style knife viewmodels, animations and sounds for the Nursultan client, written as a single Kotlin script against the v10 scripting API.

This is a port. The knife models, animations, textures and sounds come from the [Temple client](https://temple.nz), which was recently open sourced. All credit for the original assets and the knife module design goes to the Temple developers. This repository only re-implements the rendering and logic as a standalone Nursultan script.

## Features

- 10 knife models with multiple skins (Karambit, Butterfly, M9 Bayonet, Bayonet, Talon, Stiletto and more)
- Draw, idle, three attack swings and inspect animations
- First person viewmodel with arms rendered from your own skin
- Third person replacement that redraws your player model and armor with the knife in hand
- Attack animations play on real attacks and on mouse 1 swings
- Separate sound volume and hit volume, with different hit sounds for normal and critical hits
- Per item skin overrides through the `.skin` command
- Custom knives through a simple drop-in folder format
- Inspect hotkey and reset hotkey

## Requirements

- Nursultan client with scripting API v10
- No external dependencies

## Installation

1. Copy `csgo_knives.kts` into `%APPDATA%\Nursultan\scripts`
2. Copy the `assets` folder into `%APPDATA%\Nursultan\scripts\assets` so the result is `scripts\assets\knives\...`
3. Reload scripts in the client and enable **CS Knives**

Resulting layout:

```
scripts/
  csgo_knives.kts
  assets/
    knives/
      models/
      animations/
      textures/
      sounds/
      custom/
```

## Settings

| Setting | Default | Description |
| --- | --- | --- |
| Sword | Butterfly | Knife used for all swords. `None` keeps the vanilla item |
| Axe | None | Knife used for all axes. `None` keeps the vanilla item |
| Sounds | On | Master toggle for knife sounds |
| Volume | 25 | Draw, inspect and swing volume |
| Hit volume | 10 | Hit and critical hit volume, steps of 5 |
| Third person sounds | On | Also play sounds while in third person |
| Horizontal | 0 | Viewmodel offset left and right |
| Height | 0 | Viewmodel offset up and down |
| Distance | 0 | Viewmodel offset toward the camera, up to 1.0 |
| Arm length | 100 | Length of the first person arms |
| Arm width | Wide | Wide or Slim arms |
| Brightness | 100 | Viewmodel brightness |
| Third person | Replace sword | Redraw the player with the knife, or leave third person untouched |

The Third person option defaults to Off on first load if EntityESP has Shader enabled for yourself, because hiding the player model removes client shader effects from the body.

Hotkeys: **Inspect key** (default Y) and **Reset key** (unbound by default, snaps the animation back to idle).

## Skin command

Override the knife per item. An override always wins over the Sword and Axe defaults. Use the Sword and Axe settings to change every item of that type at once.

```
.skin add <item> <skin>
.skin remove <item|all>
.skin list [skins]
```

Items are `wooden`, `stone`, `copper`, `iron`, `golden`, `diamond` and `netherite` combined with `sword` or `axe` (for example `diamond_sword`, `netherite_axe`), plus `mace`. Skin names are lowercase ids of the knife names, for example `butterfly_emerald` or `m9_bayonet_sapphire`. Use `.skin list skins` to print every available id. Tab completion is supported.

Setting a skin to `none` renders that item normally.

## Custom knives

Create a folder under `assets/knives/custom/<name>/` containing:

- `model.json` (Bedrock geometry)
- `texture.png`
- `animation.json` (Bedrock animation with draw, idle, melee_1 to melee_3 and inspect)

The folder name appears in the Sword and Axe options and in the `.skin` command after a reload.

## How it works

Nursultan scripts run in a sandbox, and custom vertex shaders do not link on current clients. The script therefore uses a fragment only shader on the built in vertex stage and projects the geometry on the CPU. Bedrock geometry and animation files are parsed in Kotlin, and viewmodel vertices are built per frame relative to the camera.

## Credits

- [Temple](https://temple.nz) for the original knife models, animations, textures and sounds
- Nursultan scripting API documentation at https://docs.nursultan.fun

## License and disclaimer

The bundled models, animations, textures and sounds originate from Temple and remain subject to the license of that project. Check the upstream repository before redistributing. This project is not affiliated with Temple or Nursultan.
