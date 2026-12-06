# Visual Client 1.6.0 — Rebuild Notes (NOT A FIXED MOD)

This package is a reproducible inspection/recovery handoff based on the uploaded `visualclient-1.5.0.jar`.

**Important:** It does not contain a completed 1.6.0 source project or a fixed JAR. The uploaded JAR contains compiled `.class` files only; no `.java`, Gradle build files, Gradle wrapper, or dependency lockfiles were present. Renaming the JAR or editing `fabric.mod.json` alone would not implement the requested fixes.

## Confirmed metadata from the original JAR

- Mod ID: `visualclient` (keep this stable)
- Display name: `Visual Client`
- Version: `1.5.0`
- Minecraft dependency: `~1.21.11`
- Fabric Loader: `>=0.18.4`
- Java: `>=21`
- Client entrypoint: `dev.visual.client.VisualClient`
- Click GUI default key: Right Shift (as stated in mod description)

## Findings from bytecode inspection

1. `FxRender.camera(...)` obtains a tick-delta interpolated player position via `PlayerEntity.getLerpedPos(tickDelta)` (intermediary method `method_30950`) and stores it in `Cam.feetX/Y/Z`.
2. `Models.wings(...)` and `Models.halo(...)` build their model geometry from those `Cam.feet*` coordinates. The model renderer is therefore already anchored to the interpolated local-player position in this code path; the reported crosshair-following symptom cannot be proven from this method alone.
3. The particle-style Wing/Halo paths in `Fx.tick(...)` call `spawn(...)`, which forwards fixed world coordinates to the particle manager. Those are independent world particles after spawning, not attached render objects. This explains why trails/particles can appear to drift or remain behind instead of behaving like a rigid player-attached model.
4. `FxRender` updates custom particles once per tick (`update()` increments position by velocity and damps velocity by `0.94`). The draw path must interpolate previous/current particle positions to avoid visible stepping; this should be checked in the next source-level implementation.
5. The existing module/setting framework and config persistence exist (`ModuleManager`, `Setting`, `Config`). A new Settings tab/keybind capture/performance controls need source-level integration; they are not safely implementable by changing the mod metadata.

## Recommended implementation plan for 1.6.0

- Separate attached geometry (Wing/Halo model) from free world particles (trails/sparkles). Do not use spawned world particles as the anchor for a persistent model.
- Use one interpolated player anchor for every attached visual in the render callback. Use the same tick delta for player position, body yaw, and animation phase.
- Store previous/current particle positions and interpolate during rendering; keep world particles explicitly marked as detached.
- Add a Settings category/page to Click GUI with keybind capture, animation quality, particle cap, visual distance, and reduced-effects mode.
- Persist settings through the existing `Config` mechanism and provide defaults for old config files.
- Preserve mod ID `visualclient`; set metadata version and output filename to `1.6.0` only after a successful build.

## Build status

No 1.6.0 build was attempted: there is no recoverable Java source or Gradle project in the uploaded archive, and this environment has no Fabric/Minecraft build dependencies cached. A trustworthy runnable JAR cannot be produced from the current evidence without reconstructing the source and validating against the exact Minecraft/Fabric mappings.

## Contents

- `original/visualclient-1.5.0.jar` — untouched original
- `analysis/fabric.mod.json` — original mod metadata
- `analysis/visualclient.mixins.json` — original mixin config
- `analysis/javap-all.txt` — bytecode disassembly collected from the original
- `scripts/inspect.sh` — repeatable local inspection commands
