# Development checklist — Minecraft 1.21.11

- [x] Inspect the workspace and local Java/Gradle environment.
- [x] Establish the Fabric project with official Mojang mappings.
- [x] Inspect the 1.21.11 framebuffer, GUI, and shader pipeline before choosing render hooks.
- [x] Implement overall/world brightness, independent menu/HUD brightness, contrast, saturation, adaptive luminance equalization, persistence, and reset.
- [x] Extend overall, world, and interface dimming to six stops below neutral.
- [x] Add a flash-reduction slider for firework and large-explosion flares and the first-person fire overlay, without duplicating vanilla Hide Sky Flashes.
- [x] Add the YACL settings screen through Mod Menu and a configurable, initially unbound Controls key; do not add a Minecraft Options button.
- [x] Add the smooth night-vision expiration fade and unit tests for its math.
- [ ] Verify flash reduction at 0%, 50%, and 100% on the affected visual effects.
- [x] Build and launch the 1.21.11 client.
- [x] Manually verify the brightness controls and settings flow in a local world.
- [ ] Verify the adaptive sensitivity range at 0% and 100% against a matched block scene.
- [ ] Recheck combined high contrast and adaptive sensitivity against the reported color glitch.
- [ ] Verify interface brightness in Minecraft Options/settings menus with dimmed backdrops.
- [x] Restore the user's original development profile after playtesting.
- [x] Verify resource reload and fullscreen/maximized rendering in the Fabric 1.21.11 client.
- [ ] Verify arbitrary window resizing and non-vanilla renderer compatibility.
- [x] Verify the night-vision fade toggle in live gameplay with a valid test config.
- [ ] Compare frame-time performance with adjustments neutral and active.
- [x] Add an independent interface pass for the HUD during normal gameplay.
- [x] Keep current scope to Minecraft 1.21.11; defer additional version branches.

## Verification record

- `gradlew build --no-daemon`: passed after restoring the separate interface pass; Gradle ran the existing JUnit tests for night-vision fade math.
- `gradlew remapJar --no-daemon`: passed on JDK 21 after the dim-range, sensitivity, and interface-mask changes. The earlier interface test profile and neutral profile both showed a blank white window; a further launch with interface brightness at -3 stops did the same. All client processes shut down normally, and the logs contained no TooBright shader compilation error. The latest menu behavior remains unverified.
- `gradlew runClient --no-daemon`: launched Minecraft 1.21.11 with Fabric, YACL 3.8.2, and Mod Menu 17.0.1. The client opened the test world and shut down normally. The log had no TooBright post-chain or shader errors; unrelated YACL refmap and offline account/Realms warnings appeared.
- In a Fabric 1.21.11 session, `F3+T` reported a successful resource reload. `F11` fullscreen/windowed transitions and maximizing the window kept the world and HUD rendered at 1920×1080. An arbitrary edge drag-resize remains unverified: the computer-use input is constrained to the current window and cannot drag past its edge.
- Pressing the configured `K` key opened the YACL screen from the world. The key is unbound by default and can be set in Controls; Mod Menu also opens the same screen.
- In a matched, dim world view with other controls neutral, overall brightness at +0.99 changed the center-region mean from RGB 23.8/21.8/30.8 to 36.6/34.3/45.6. World brightness at -0.95 visibly darkened the terrain while the HUD remained bright. Interface brightness at about -0.94 versus +0.97 visibly changed the HUD and YACL controls while the world stayed steady.
- Earlier highlight-softening measurements predate the adaptive sensitivity rewrite and do not verify the new mapping.
- Earlier smoke checks confirmed saturation near zero rendered the title/menu in grayscale, and contrast moved from 1.00× to about 0.52×. These were visual checks, not measurements against a fixed test image.
- The user's original development profile was restored byte-for-byte after the latest session. No intentional block edits were made.
- The night-vision fade toggle was checked live with a valid temporary config (`suppressNightVisionFlicker=true`). In the same cave view, the scene was bright with 286 ticks left and dim near the no-effect view at 50 ticks; `/data get entity @s active_effects` confirmed both durations during a frozen tick-step sequence. This matches the custom smooth fade from full strength above 200 ticks toward zero at expiration. The three unit tests cover values above and at the threshold, the 100-tick midpoint, expiration, and monotonicity. The live samples were inspected in-session and were not saved as dedicated screenshots.

## Architecture and known limits

- Minecraft 1.21.11 draws the world before the GUI. A post pass at `GameRenderer.renderLevel` return isolates world brightness. Before `GuiRenderer.render`, TooBright copies the composed world to a GPU target; a separate interface pass at `GameRenderer.render` tail compares the final image against that copy and adjusts changed pixels, covering HUD and screens. The overall color pass runs last on the composed frame.
- Interface detection uses a smooth image-difference mask so unchanged world pixels remain untouched. The backdrop filter recognizes proportional dim overlays in both display-encoded sRGB and linear color. It can still miss interface pixels whose color is very close to the world behind them, and should be reviewed with Default Dark Mode and other GUI/resource-pack changes.
- Overall and interface brightness preview live on the TooBright YACL screen. Their combined preview is clamped to a 0.25 multiplier so the controls remain visible; the exact selected adjustment applies after leaving that screen.
- The adaptive pass decodes display sRGB to linear light and compresses luminance toward 0.32 while preserving each pixel's channel ratios. Sensitivity 0% leaves the image unchanged; 100% lowers the affected range toward 0.01–0.28 linear luminance and retains 8% of its original range, bringing most non-shadow tones closer together. It runs after contrast and before the final brightness multiplier, so adaptive processing does not cancel the user's selected dimming. No CPU framebuffer readback is used.
- Contrast output is clamped to nonnegative linear RGB before adaptive luminance scaling. This prevents negative contrast-adjusted luminance from producing a sign-flipped division and bright color artifacts.
- The interface mask ignores changes that are a uniform proportional dimming of the captured background in either display-encoded sRGB or linear color, so a dark overlay behind Minecraft menus is less likely to be treated as interface content. Similar-colored UI pixels may still be missed, and modded or blurred backgrounds need review.
- Other candidate effects such as environment transitions, animated textures, and sound changes remain excluded because no narrow, verified implementation was added and several have vanilla controls or gameplay tradeoffs.
- The flash-reduction slider adjusts only the four-tick firework overlay, large explosion particle color, and first-person burning overlay. It leaves firework sparks, explosion block particles, sounds, and gameplay intact. Vanilla's Hide Sky Flashes remains the control for lightning and environmental sky flashes.
- Sodium, Iris/shader packs, Default Dark Mode, other resource packs, arbitrary resize, multiplayer behavior beyond opening the temporary local LAN world, and frame-time performance have not been verified. Do not claim compatibility for these combinations.
- The YACL config UI is available through Mod Menu and a configurable Controls key that starts unbound. There is no custom Options-screen button.

## Manual follow-up checklist

1. Verify the adaptive sensitivity at 0%, 50%, and 100% on matched block colors, then combine it with contrast.
2. Check interface brightness in the pause menu, Minecraft Options/settings, and YACL.
3. Verify flash reduction at 0%, 50%, and 100% for fireworks, large explosions, and the first-person fire overlay.
4. Verify the six-stop lower brightness range and that YACL remains readable at its minimum preview.
5. Drag-resize the window while settings are active.
6. Check Default Dark Mode, Sodium, Iris without shaders, and representative Iris shader packs.
7. Check multiplayer and compare frame time with all adjustments neutral and active.
