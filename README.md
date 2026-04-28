# Helium

Helium is a premium-feeling client-side Fabric optimization mod for **Minecraft 1.21.11**.

It focuses on practical FPS gains, chunk/render smoothing, engine-side client budgeting, and a polished in-game experience with a branded HUD, animated control center, onboarding flow, benchmark mode, and live diagnostics.

## What Helium Is

Helium is built for players who want:

- Better frame pacing, not just bigger FPS numbers on paper
- Smarter chunk and render scheduling during stressful scenes
- Configurable performance tradeoffs instead of one hardcoded preset
- A polished client-side UX that feels closer to a premium client than a raw utility mod

Helium is **client-only**. It does **not** require a server mod to run.

## Supported Version

- **Minecraft:** `1.21.11`
- **Loader:** Fabric
- **Mappings:** Yarn `1.21.11+build.4`
- **Java:** `21`

## Current Features

### Performance Systems

- Adaptive particle throttling
- Particle frustum-aware rendering and distance culling
- Block entity render distance culling
- Aggressive entity culling in higher-impact profiles
- Smart random display tick reduction under stress
- Chunk render schedule deduping
- Chunk rebuild deferral for distant work
- Chunk task prioritization for closer and more valuable work
- Chunk upload backpressure to avoid queue saturation
- Terrain update throttling
- Light burst smoothing heuristics
- Client-side entity tick budgeting
- Client-side block entity tick budgeting
- Client-side collision/cramming query budgeting
- Client-side distant world/block event budgeting
- Adaptive render scaling for clouds, weather, and entity distance

### HUD

- Branded **Helium** HUD with gradient styling
- `Compact` and `Expanded` HUD modes
- FPS, TPS, MSPT, server IP, active profile, and renderer diagnostics
- Draggable HUD editor
- Premium card-based styling with cleaner spacing and better scanability

### Control Center

- Animated in-game control center
- Separate sections for home, render, engine, HUD, and about
- Live stat cards showing what Helium is doing right now
- Profile recommendation guidance
- About/changelog/compatibility panel

### Experience Layer

- Startup splash / branded loading touch
- First-run onboarding
- Toast notifications for profile and stress events
- Lightweight in-game benchmark mode with recommendation output

## Profiles

Helium currently ships with three profile states:

### Balanced

Balanced is the recommended default for most systems.

It keeps visuals in a healthier place while smoothing common spikes and reducing waste in chunk-heavy or effect-heavy scenes.

### Extreme

Extreme is for users who care more about raw performance than visual fidelity.

It pushes much harder on culling, particles, chunk pacing, and other aggressive tradeoffs.

### Custom

Custom is activated automatically when you manually tune Helium settings.

## MSPT, TPS, and Server Info

Helium tries to be honest about timing information.

- In **singleplayer / integrated server**, Helium can show exact MSPT.
- On **remote multiplayer servers**, true MSPT is not normally available to a vanilla client.
- In that case, Helium shows estimated timing only when it has a real signal to estimate from, instead of faking a constant value.

## Commands

Helium currently supports:

```mcfunction
/helium
/helium hud
/helium optimize
/helium config
/helium reload
/helium save
/helium benchmark
/helium onboarding
/helium profile balanced
/helium profile extreme
```

## Default Keybinds

- `F8` - Toggle HUD
- `F9` - Toggle optimizations
- `F10` - Open Helium control center

You can rebind them in Minecraft controls.

## Installation

1. Install **Fabric Loader** for Minecraft `1.21.11`
2. Install **Fabric API**
3. Drop the Helium jar into your `mods` folder
4. Launch the game

## Build From Source

```powershell
gradle build
```

Built jars will be placed in:

```text
build/libs/
```

## Project Structure

Main areas of the mod:

- `src/main/java/dev/wamens/client`
  Runtime systems, HUD, control center, onboarding, benchmark, notifications
- `src/main/java/dev/wamens/config`
  Config model, persistence, and profile defaults
- `src/main/java/dev/wamens/mixin`
  Render, chunk, world, and engine-side mixins
- `src/main/resources`
  Fabric metadata, mixin config, and assets

## Design Goals

Helium is trying to do three things well at the same time:

1. Improve real gameplay smoothness
2. Give users meaningful control over performance tradeoffs
3. Feel polished enough to stand beside premium-style clients

That means Helium is not just a loose collection of FPS toggles. It is meant to be a configurable performance layer with a stronger UX.

## Honest Notes

- Helium can improve performance meaningfully, but no optimization mod can promise a guaranteed `2x` or `4x` FPS gain on every system, world, and modpack.
- The biggest gains usually show up in chunk-heavy scenes, particle-heavy scenes, distant visual clutter, and CPU-stressed client situations.
- Some optimizations are heuristic-based and intentionally trade a little immediacy in far-away visual updates for smoother frame pacing.

## Roadmap Ideas

Potential future directions:

- deeper chunk scheduling work
- smarter block entity render categorization
- more advanced diagnostics and tuning guidance
- more polished assets and visual branding
- broader compatibility validation across larger client stacks

## License

This project is licensed under the terms included in [LICENSE.txt](LICENSE.txt).

## Credits

Helium includes original optimization work inspired by the broader Minecraft optimization space, including lessons from mods like Sodium and Lithium, while being rewritten for this project’s own `1.21.11` Fabric architecture and goals.
