# Visual Client 1.5.0 — recovery/inspection kit

## Important: this is NOT a fixed 1.6.0 client

The supplied JAR contains compiled `.class` files and Fabric metadata, but no Java source files, Gradle project, or Gradle wrapper. This kit preserves the original JAR and includes bytecode listings to help recover/rebuild the project.

I have **not** changed Wing/Halo positioning, animation, click-GUI keybinds, or FPS settings. Repackaging the original classes as a new JAR would not implement those fixes.

## What was verified from the JAR

- Fabric mod id: `visualclient`
- Version: `1.5.0`
- Minecraft dependency: `~1.21.11`
- Java dependency: `>=21`
- Fabric Loader dependency: `>=0.18.4`
- Existing entrypoint: `dev.visual.client.VisualClient`
- Existing mixin config: `visualclient.mixins.json`
- Existing relevant classes include `Fx`, `FxRender`, `Models`, `Config`, and `ClickGuiScreen`.

## GitHub

You can upload this ZIP to a private GitHub repository for safekeeping and inspection. It is not yet a source project that GitHub Actions can compile into a modified client. To build a genuinely modified JAR, the Java source project (or a recoverable decompilation plus the matching Minecraft/Fabric build setup) is still required.

## Next required input

Best option: provide the original project ZIP containing `src/`, `build.gradle` or `build.gradle.kts`, `gradle.properties`, and `settings.gradle` (if present). If source is unavailable, say so and the next step is source recovery/decompilation; recovered output must be checked and rebuilt against the exact Minecraft/Fabric versions before testing in-game.
