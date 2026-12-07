# TooBright

TooBright is a client-side Fabric accessibility mod by @ic3dwtf. It provides display adjustments intended to make Minecraft's image more comfortable while keeping vanilla lighting and gameplay intact. It makes no medical claims.

## Features

- Overall and world brightness controls, plus independent interface brightness for menus and HUD. Brightness ranges down to six stops below neutral.
- Contrast and saturation controls.
- Linear-light adaptive sensitivity that brings most block brightness levels closer together; 0% leaves the image unchanged and 100% affects nearly every non-shadow tone.
- A compact flash-reduction control for firework and large-explosion flares, plus the first-person fire overlay.
- An optional smooth fade near night-vision expiration.
- A single master switch and reset option.
- Settings are stored in the Minecraft config folder.

Settings use neutral defaults. Open the YACL configuration screen through Mod Menu or bind TooBright's initially unbound key in Controls. TooBright does not add a button to Minecraft's Options screen. Brightness controls preview live in the config screen. Their combined preview has a minimum brightness so the controls remain visible; the full selected adjustment applies after leaving the screen.

## Supported versions

The reference implementation targets Minecraft 1.21.11 on Fabric with official Mojang mappings. No other Minecraft version is supported yet.

## Installation

Install Fabric Loader for Minecraft 1.21.11 and place TooBright, Fabric API, and YACL 3.8.2 (or newer for 1.21.11) in the `mods` folder. Mod Menu is optional for running TooBright; without it, use the Controls keybind to open the configuration screen.

## Build

Use Java 21 or newer and run `gradlew build`. The output jar is in `build/libs`.

## Branch structure

The `1.21.11` branch is the reference implementation and the only supported branch so far. Additional version branches should be added only after the reference has been reviewed and verified.

## Compatibility and limitations

The color controls operate on rendered pixels and do not change gamma, light levels, or gameplay. World brightness is applied before the HUD is drawn. Interface brightness uses the pixel difference from the world frame to identify HUD and screen elements, while filtering proportional dimming overlays in both display-encoded and linear color. Pixels close in color to their background may still be missed. Renderer and shader-pack combinations can change framebuffer behavior; Sodium and Iris need in-game verification. Default Dark Mode and other resource packs also need visual review.
