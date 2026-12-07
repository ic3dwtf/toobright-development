# Development checklist — Minecraft 1.21.11

- [x] Inspect the workspace and local Java/Gradle environment.
- [x] Establish the Fabric project with official Mojang mappings.
- [x] Inspect the 1.21.11 framebuffer, GUI, and shader pipeline before choosing render hooks.
- [x] Implement overall/world brightness, independent menu/HUD brightness, contrast, saturation, adaptive highlight softening, persistence, and reset.
- [x] Add the YACL settings screen through Mod Menu and a configurable, initially unbound Controls key; do not add a Minecraft Options button.
- [x] Add the smooth night-vision expiration fade and unit tests for its math.
- [x] Build and launch the 1.21.11 client.
- [x] Manually verify the brightness controls and settings flow in a local world.
- [x] Compare adaptive highlight softening on a daylight sand scene with matched time and camera position.
- [x] Restore the user's original development profile after playtesting.
- [x] Verify resource reload and fullscreen/maximized rendering in the Fabric 1.21.11 client.
- [ ] Verify arbitrary window resizing and non-vanilla renderer compatibility.
- [ ] Verify the sensory toggle in live gameplay and profile performance.
- [x] Add an independent interface pass for the HUD during normal gameplay.
- [ ] Additional version branches are deferred; current scope is Minecraft 1.21.11 only.

## Verification record

- `gradlew build --no-daemon`: passed after restoring the separate interface pass; Gradle ran the existing JUnit tests for night-vision fade math.
- `gradlew runClient --no-daemon`: launched Minecraft 1.21.11 with Fabric, YACL 3.8.2, and Mod Menu 17.0.1. The client opened the test world and shut down normally. The log had no TooBright post-chain or shader errors; unrelated YACL refmap and offline account/Realms warnings appeared.
- In the latest Fabric 1.21.11 session, `F3+T` reported a successful resource reload. `F11` fullscreen/windowed transitions and maximizing the window kept the world and HUD rendered at 1920×1080. A manual drag-resize was not completed.
- Pressing the configured `K` key opened the YACL screen from the world. The key is unbound by default and can be set in Controls; Mod Menu also opens the same screen.
- In a matched, dim world view with other controls neutral, overall brightness at +0.99 changed the center-region mean from RGB 23.8/21.8/30.8 to 36.6/34.3/45.6. World brightness at -0.95 visibly darkened the terrain while the HUD remained bright. Interface brightness at about -0.94 versus +0.97 visibly changed the HUD and YACL controls while the world stayed steady.
- At overall brightness +0.99, highlight softening at 99% reduced the bright held-item region from RGB 152.6/154.2/132.7 to 140.0/140.8/116.9; a dark world region changed by less than one RGB level.
- In a same-view daylight sand test, `/time set day` was run immediately before each capture. Adaptive at 99% versus 0% lowered the bright-left crop's mean 8-bit grayscale from 178.74 to 173.19 and the right-wall crop from 148.59 to 142.04. A darker crease changed from 149.23 to 147.93, while the central sand crop stayed at 123.17. Captures are `run/screenshots/2026-12-06_18.55.53.png` (0%) and `run/screenshots/2026-12-06_18.56.45.png` (99%).
- Earlier smoke checks confirmed saturation near zero rendered the title/menu in grayscale, and contrast moved from 1.00× to about 0.52×. These were visual checks, not measurements against a fixed test image.
- The user's original development profile was restored byte-for-byte after the latest session. No intentional block edits were made.
- The night-vision easing function has three passing automated tests. Inspection of the generated Mojang-mapped 1.21.11 sources confirms `LightTexture.updateLightTexture` uses `GameRenderer.getNightVisionScale`; the latter stays at full strength above 200 ticks. Minecraft's `/effect` duration is in seconds and converts to ticks, so the earlier 15-second capture was taken near expiration. A same-camera comparison of `run/screenshots/2026-12-06_19.15.17.png` and `run/screenshots/2026-12-06_19.15.57.png` visibly confirms that a 300-second Night Vision effect brightened the cave. However, that run's temporary config was malformed: `latest.log` reports a JSON parse failure and that TooBright fell back to defaults. This verifies Minecraft's effect, not TooBright's fade override. The subsequent `/tick step` attempt did not yield a controlled fade sample. Keep the sensory toggle live check unresolved until a valid temporary config and matched timing are used.

## Architecture and known limits

- Minecraft 1.21.11 draws the world before the GUI. A post pass at `GameRenderer.renderLevel` return isolates world brightness. Before `GuiRenderer.render`, TooBright copies the composed world to a GPU target; a separate interface pass at `GameRenderer.render` tail compares the final image against that copy and adjusts changed pixels, covering HUD and screens. The overall color pass runs last on the composed frame.
- Interface detection uses a smooth image-difference mask so unchanged world pixels remain untouched. This can miss interface pixels whose color is very close to the world behind them, and should be reviewed with Default Dark Mode and other GUI/resource-pack changes.
- Overall and interface brightness preview live on the TooBright YACL screen. Their combined preview is clamped to a 0.25 multiplier so the controls remain visible; the exact selected adjustment applies after leaving that screen.
- The adaptive pass decodes display sRGB to linear light, adjusts luminance/chroma, applies a smooth highlight compression from 0.42 to 0.72 linear luminance, then encodes for display. No CPU framebuffer readback is used.
- The sole sensory control is a ten-second smooth fade near night-vision expiration. Lightning, explosion, transition, animated-texture, and sound changes were excluded because no narrow, verified implementation was added and several have vanilla controls or gameplay tradeoffs.
- Sodium, Iris/shader packs, Default Dark Mode, other resource packs, arbitrary resize, multiplayer behavior beyond opening the temporary local LAN world, and frame-time performance have not been verified. Do not claim compatibility for these combinations.
- The YACL config UI is available through Mod Menu and a configurable Controls key that starts unbound. There is no custom Options-screen button.

## Manual follow-up checklist

1. Compare neutral output against a clean vanilla client on a fixed daytime scene.
2. Verify night-vision fade behavior with a controlled short-duration effect and matched captures.
3. Drag-resize the window while settings are active.
4. Check Default Dark Mode, Sodium, Iris without shaders, and representative Iris shader packs.
5. Check multiplayer and compare frame time with all adjustments neutral and active.
