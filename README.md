# CS Knives for Nursultan

CS:GO style knife viewmodels, animations and sounds for the Nursultan client, written as a single Kotlin script against the v10 scripting API.

![Skin Changer](screenshots/skin_changer.png)

This is a port. The knife models, animations, textures and sounds come from the [Temple client](https://temple.nz), which was recently open sourced. All credit for the original assets and the knife module design goes to the Temple developers. This repository only re-implements the rendering and logic as a standalone Nursultan script.

## Features

- 10 knife models with multiple skins (Karambit, Butterfly, M9 Bayonet, Bayonet, Talon, Stiletto and more)
- Draw, idle, three attack swings and inspect animations
- First person viewmodel with arms rendered from your own skin
- Third person replacement that redraws your player model and armor with the knife in hand
- Attack animations play on real attacks and on mouse 1 swings
- Separate sound volume and hit volume, with different hit sounds for normal and critical hits
- Off hand knives and dual wielding, mirrored to the left side
- Automatic left handed support that flips the viewmodel
- Polished knife finish, animated chams and a glowing hand shader with motion trails, rendered with a custom shader on the viewmodel
- In-game liquid glass menu in the style of Temple's click GUI, with Skin Changer, Misc, Configs and Settings tabs
- Live knife previews rendered with the real finish and chams
- Per knife skins, custom names, item assignments, chams, finish and brightness
- Shareable one line config codes (`Skin-<base64>`) with import and export through the clipboard
- Menu colours and size that follow the client theme, or your own colours and scale
- Custom knives through a simple drop-in folder format
- Inspect and reset binds

## Requirements

- Nursultan client with scripting API v10
- No external dependencies

## Installation

1. Copy `csgo_knives.kts` into `%APPDATA%\Nursultan\scripts`
2. Copy the `assets` folder into `%APPDATA%\Nursultan\scripts\assets` so the result is `scripts\assets\knives\...`
3. Reload scripts in the client and enable **CS Knives**
4. Press the **Menu key** (default `` ` ``) in game to open the menu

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
      shaders/
      gui/
      custom/
```

The `screenshots` folder only holds the pictures for this readme and does not need to be installed.

## Menu

The script's only Nursultan setting is **Menu key** (default `` ` ``). Everything else lives in the in-game menu, which opens over the game and frees the cursor. You can keep moving and playing while it is open. Only mouse clicks and camera look are taken by the menu, scrolling only goes to the menu while the cursor is over it, and keys are only captured while you type in a text box or set a bind. Close it with the same key or Esc. Opening any game screen, such as the inventory or chat, closes it. Changes apply immediately and are saved automatically.

By default the menu follows the client's own look: highlights, switches, sliders and checkboxes use the **Accent** colour from Client settings with white text, and its size follows **Menu scale** from the same page, capped at 125%. Both can be changed in Settings. The window, card and popup borders follow the menu's base colour. Drag the window by its top bar to move it. Colour, rename and right click menus open as small windows that can also be dragged by their title. Clicking outside them closes them.

### Skin Changer

![Skin editor](screenshots/editor.png)

Each card is one knife skin, shown with a still render of the knife with its finish and chams, its name (for example `Karambit | Obsidian`, or your own name if you renamed it) and the items it replaces. The first card adds a new skin. Click a card to edit it, or right click it to rename or delete it. While editing, the preview at the top shows the knife animated with your current settings.

| Option | Description |
| --- | --- |
| Model and Skin | The knife and its finish. `Default` is the plain version |
| Replaces | A list of swords (netherite down to wooden), then axes in the same order, then the mace. Tick any number. An item can only belong to one skin, so picking it here takes it from the other skin, which is shown next to the item |
| Knife chams | One of 19 animated looks ported from Temple's Hand Chams, with colour, opacity and speed. Set per knife. Click the colour to open the picker |
| Match sword material | Turns the blade into the material of the held sword or axe |
| Brightness | Knife brightness, per knife |
| Rare draw only | Skeleton knife only: always use the rare spinning pull out |

![Replaces list](screenshots/replaces.png)

The pencil icon at the top right renames the skin you are editing and the trash icon deletes it. Names only show in the menu. Leave the name empty, or press Reset, to go back to the knife name.

![Colour picker](screenshots/color_picker.png)

Colours open Temple's colour picker: a saturation and brightness square, a hue bar, an opacity bar, quick swatches and a hex box. Click the hex box to type a colour (`RRGGBB`, `RGB` or `RRGGBBAA`). Ctrl+V pastes and Ctrl+C copies the current value. Opacity multiplies the chams opacity slider.

### Misc

![Misc tab](screenshots/misc.png)

| Group | Options |
| --- | --- |
| Hand chams | On or off, style, colour, opacity and speed for the first person arms |
| Hand shader | On or off, colour, glow, outline and trail length. A soft glow, a fixed width outline and a trail of the exact viewmodel shape drawn behind the arms and knives |
| Offsets | Horizontal, height and distance of the viewmodel |
| Arms | Show or hide the first person arms, arm length, wide or slim |
| Sounds | On or off, volume, hit volume, third person sounds |

### Configs

![Configs tab](screenshots/configs.png)

The left side lists your saved configs and the panel on the right works on the selected one:

| Action | Description |
| --- | --- |
| Name | Name for a new config, or the new name when renaming. Press Enter to create (or rename the selected config) |
| Create | Saves your current settings as a new config |
| Save | Overwrites the selected config with your current settings |
| Load | Applies the selected config |
| Rename | Renames the selected config to the name in the box |
| Import | Adds a config from a code on your clipboard |
| Export | Copies the selected config's code to your clipboard, or your current settings if nothing is selected |

Right click a config to rename or delete it. A config code is one line in the form `Skin-<base64>` and holds every setting: skins with their names, items, chams and finish, Misc options, binds, general options and the menu colours and size.

### Settings

![Settings tab](screenshots/settings.png)

| Group | Options |
| --- | --- |
| Binds | Inspect (default Y) and Reset animation (unbound). Click a bind and press a key, Esc clears it, right click unbinds |
| General | Performance mode (plain texture instead of the Polished finish) and Draw in third person |
| Menu | Colours: Nursultan (client accent, white text) or Custom with your own base and text colour. Icons follow base colour tints the menu icons. Size: Nursultan (100% or 125%) or Custom with a 125%, 100%, 90% or 80% scale |

With custom colours and icons following the base colour:

![Custom menu colours](screenshots/custom_theme.png)

Off hand knives and viewmodel sway are always on. Draw in third person hides your real player model while redrawing it, so client shader effects on yourself (such as EntityESP Shader on self) will not show on the body. Turn it off if you use those.

Left handed players are detected automatically from the main arm the game renders, and the whole viewmodel is flipped like the left hand option in Counter-Strike. Each viewmodel's free hand only shows when the other hand is empty, and Minecraft's own bare arm is hidden while an off hand knife is shown with an empty main hand. Punching with an empty main hand swings the off hand knife. With two knives only the main hand swings. Offsets are mirrored for the left side so both knives sit the same distance from the screen edge.

The Karambit and Talon shift slightly in the hand while inspecting so the handle does not clip through the fist. Their idle position is unchanged.

If you used an older version with the `.skin` command, your item overrides are imported into the Skin Changer the first time the new version loads.

## Custom knives

Create a folder under `assets/knives/custom/<name>/` containing:

- `model.json` (Bedrock geometry)
- `texture.png`
- `animation.json` (Bedrock animation with draw, idle, melee_1 to melee_3 and inspect)

The folder name appears in the Skin Changer's Model list after a reload.

## How it works

Nursultan scripts run in a sandbox, and custom vertex shaders do not link on current clients. The script therefore uses fragment only shaders on the built in vertex stage and projects the geometry on the CPU. The finish and chams shader lives in `assets/knives/shaders/knife_fx.fsh`. Per pixel normals are packed into the vertex colour, and the view ray is rebuilt from the screen position so effects stay fixed to the screen. Scripts cannot render to offscreen buffers, so the hand shader uses the depth buffer as its mask. The viewmodel is drawn first, so the glow can never cover it. Each visible cube, split along its texture cutouts using the small `.mask` files next to the knife textures, is projected to its exact screen silhouette. A first pass writes the distance to that silhouette into depth, which keeps only the nearest edge at every pixel. A second pass shades only that winner, giving one seamless glow and a 1.5 pixel outline around the combined shape. The trail is drawn in its own pass behind the viewmodel: for every frame step, each visible part of the knife and arms fills the exact outline it swept between the two frames, so the trail is a shadow of the real model shape. Each pixel is drawn once with the most recent time it was covered, so it fades evenly with age, and a thin anti-aliased edge keeps it smooth. Edges hidden inside neighbouring cubes are skipped to keep the work small. If a shader fails to compile on your GPU, the script prints the error in chat and draws without that effect. The menu is drawn with Nursultan's 2D renderer: a blurred backdrop, Temple's glass palette and a small rim-light shader (`gui_glass.fsh`) for the liquid glass edge. Knife previews are real renders through the same knife shader, drawn during the world render into gaps left in the menu's 2D layers, so they show the actual finish and chams. Card previews are built once per knife and kept as a still, and only the editor preview animates. Screen space chams effects are scaled to the preview box so they look the same size on the knife as they do in game. Pre-rendered images in `assets/knives/gui/thumbs` are used only if the shader is unavailable. Bedrock geometry and animation files are parsed in Kotlin, and viewmodel vertices are built per frame relative to the camera.

## Credits

- [Temple](https://temple.nz) for the original knife models, animations, textures and sounds
- Temple's Modern click GUI for the menu style, and Lucide icons (ISC license, see `assets/knives/gui/ICONS_LICENSE.txt`)
- Nursultan scripting API documentation at https://docs.nursultan.fun

## License and disclaimer

The bundled models, animations, textures and sounds originate from Temple and remain subject to the license of that project. Check the upstream repository before redistributing. This project is not affiliated with Temple or Nursultan.
