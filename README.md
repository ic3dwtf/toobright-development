# TooBright

TooBright is a client-side Fabric accessibility mod by @ic3dwtf. It provides display adjustments intended to make Minecraft's image more comfortable while keeping vanilla lighting and gameplay intact. It makes no medical claims.

## Features

- Overall and world brightness controls, plus an interface brightness adjustment while a screen is open.
- Contrast and saturation controls.
- Linear-light, luminance-aware highlight softening.
- A single master switch and reset option.
- Settings are stored in the Minecraft config folder.

Settings use neutral defaults. The YACL configuration screen is available through Mod Menu; TooBright does not add a button to Minecraft's Options screen. Mod Menu is needed to open the in-game config screen. Brightness controls preview live in the config screen. Their combined preview has a minimum brightness so the controls remain visible; the full selected adjustment applies after leaving the screen.

## Supported versions

The reference implementation targets Minecraft 1.21.11 on Fabric with official Mojang mappings. No other Minecraft version is supported yet.

## Installation

Install Fabric Loader for Minecraft 1.21.11 and place TooBright, Fabric API, and YACL 3.8.2 (or newer for 1.21.11) in the `mods` folder. Mod Menu is optional for running TooBright, but required to open its configuration screen.

## Build

Use Java 21 or newer and run `gradlew build`. The output jar is in `build/libs`.

## Branch structure

The `1.21.11` branch is the reference implementation and the only supported branch so far. Additional version branches should be added only after the reference has been reviewed and verified.

## Compatibility and limitations

The color controls operate on rendered pixels and do not change gamma, light levels, or gameplay. World brightness is applied before the HUD is drawn. Interface brightness applies to an open screen and its composited background; the HUD is not independently adjustable during normal gameplay yet. Renderer and shader-pack combinations can change framebuffer behavior; Sodium and Iris need in-game verification. Default Dark Mode and other resource packs also need visual review.
