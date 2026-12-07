# Development checklist — Minecraft 1.21.11

- [x] Inspect the workspace and local Java/Gradle environment.
- [x] Establish the Fabric project with official Mojang mappings.
- [x] Inspect the 1.21.11 framebuffer, GUI, and shader pipeline before choosing render hooks.
- [x] Implement overall/world brightness, open-screen brightness, contrast, saturation, adaptive highlight softening, persistence, and reset.
- [x] Add the YACL settings screen through Mod Menu; do not add a Minecraft Options button or config keybind.
- [x] Add the smooth night-vision expiration fade and unit tests for its math.
- [x] Build and launch the 1.21.11 client.
- [x] Manually verify brightness controls and the settings flow in a local world and menus.
- [x] Restore neutral defaults and save them after playtesting.
- [ ] Verify resource reloads, window resize/fullscreen behavior, and non-vanilla renderer compatibility.
- [ ] Verify the sensory toggle in live gameplay and profile performance.
- [ ] Add an independent interface pass for the HUD during normal gameplay.
- [ ] Port to additional versions only after the 1.21.11 reference is reviewed and stable.

## Verification record

- `gradlew build --no-daemon`: passed after the final shader change; the build ran all three JUnit tests for the night-vision fade math.
- `gradlew runClient --no-daemon`: launched Minecraft 1.21.11 with Fabric, YACL 3.8.2, and Mod Menu 17.0.1. The client reached the title screen, opened the Mod Menu YACL screen, entered a local world, saved it, and shut down normally. The logs had no TooBright post-chain or shader compile errors. The first run warned that the mod icon was missing; a 64×64 icon was added to the metadata and verified in the final jar build.
- Neutral settings showed a normal title screen. Overall brightness visibly dimmed the composed image; world brightness dimmed the world while leaving HUD hearts bright; interface brightness changed an open menu and its visible background.
- Saturation near zero rendered the title/menu in grayscale. Contrast moved from 1.00× to about 0.52×, and highlight softening was raised to about 99%; the rendered client remained responsive. These were visual smoke checks, not measured pixel comparisons against a fixed test image.
- A follow-up controlled render check found that the user's global +0.93-stop and world -0.92-stop values nearly canceled on the world image. The old YACL-screen exception also skipped overall and interface brightness on the settings page. That exception was removed; the YACL preview now applies both values, with a 0.25 minimum combined multiplier to keep the controls visible. With other settings neutral, world +1 stop and -0.95 stop produced clearly brighter and darker sandstone in the same saved scene.
- The adaptive curve begins at linear luminance 0.42, blends through 0.72, and uses stronger luminance compression at full strength. In a matched noon capture with world brightness at +1 stop, the brightest sand sample changed from RGB 218/202/153 (linear luminance 0.594) at 0% to 212/195/151 (0.553) at 100%; a darker wall sample stayed at RGB 98/93/74 (0.109). The earlier 0.55 onset changed the bright sample by less than one shade and was replaced.
- Reset all settings restored the neutral values during the earlier config check. The final development profile was restored to the user's original values after the controlled brightness tests.
- The night-vision toggle's easing function has three passing automated tests. The live effect was not checked in-game.

## Architecture and known limits

- Minecraft 1.21.11 draws the world before the GUI. A post pass at `GameRenderer.renderLevel` return isolates world brightness. A final pass at `GameRenderer.render` tail processes the composed frame for overall brightness, contrast, saturation, and highlight softening.
- Interface brightness is applied to the composed frame only while a screen is open, so it changes the screen and its visible background together. It does not independently adjust the HUD during normal gameplay. World brightness leaves the HUD unchanged.
- Overall and interface brightness preview live on the TooBright YACL screen. Their combined preview is clamped to a 0.25 multiplier so the controls remain visible; the exact selected adjustment applies after leaving that screen.
- The adaptive pass decodes display sRGB to linear light, adjusts luminance/chroma, applies a smooth highlight compression from 0.42 to 0.72 linear luminance, then encodes for display. No CPU framebuffer readback is used.
- The sole sensory control is a ten-second smooth fade near night-vision expiration. Lightning, explosion, transition, animated-texture, and sound changes were excluded because no narrow, verified implementation was added and several have vanilla controls or gameplay tradeoffs.
- Sodium, Iris/shader packs, Default Dark Mode, other resource packs, resource reloads, resize/fullscreen transitions, multiplayer, and performance have not been verified. Do not claim compatibility for these combinations.
- The YACL config UI is reached through Mod Menu. Mod Menu is optional for running the mod but required for in-game configuration; there is no Options-screen button or config keybind.

## Manual follow-up checklist

1. Compare neutral output against a clean vanilla client on a fixed scene.
2. Measure the adaptive highlight response on matched bright and dark test surfaces.
3. Verify night-vision fade behavior with a controlled short-duration effect.
4. Reload resource packs, resize the window, and toggle fullscreen while settings are active.
5. Check Default Dark Mode, Sodium, Iris without shaders, and representative Iris shader packs.
6. Check multiplayer and compare frame time with all adjustments neutral and active.
