# Chastiefol — Forge 1.20.1

Fan-made mod for Minecraft Forge 1.20.1. Adds the Spirit Spear Chastiefol as a transformable item with eight forms, server-side abilities, a radial form selector, and a custom GeckoLib model/animation set.

## Requirements

- Minecraft 1.20.1
- Minecraft Forge 47.x
- Java 17
- GeckoLib 4 for Forge 1.20.1 (the built mod declares GeckoLib 4.7.2 or newer as a required dependency)

## Install

1. Install Forge 1.20.1 and GeckoLib 4 for Forge 1.20.1.
2. Copy `build/libs/chastiefol-1.0.0.jar` into the instance's `mods` directory.
3. Launch the game with the Forge profile.

## Build from source

From the project directory, on Windows run:

```bat
gradlew.bat build
```

The distributable is written to `build/libs/chastiefol-1.0.0.jar`.

## Controls

- Hold **V** — open the radial wheel; move the mouse to a form and release V to select it. **Escape** cancels.
- **Right-click** — use the active form's ability.
- **Double-tap Space while airborne** — mount Chastiefol for flight; standard WASD and jump controls apply. Double-tap again to descend. The ability turns off if you put the spear away.
- The spear is unbreakable, and abilities do not use energy; brief vanilla item cooldowns prevent spamming.

## Forms and abilities

1. **Chastiefol** — heavy lunge, spear strike, and a short guided flight burst.
2. **Guardian** — defensive aura and a repelling pulse against nearby enemies.
3. **Fossilization** — a targeted strike that heavily slows and briefly roots the victim.
4. **Sunflower** — a long-range magical area blast.
5. **Increase** — a volley of spirit-blade particles and multi-target damage.
6. **Yggdra Cloth** — protective ward for the wielder and nearby allies.
7. **Luminosity** — a piercing line attack with a glowing effect.
8. **Pollen Garden** — a healing and defensive sanctuary for nearby allies.

Abilities run on the server; form changes and flight requests are checked server-side. The custom 3D forms, item texture, animation file, and wheel artwork are original stylized assets rather than extracted anime/game files.

## Attribution and scope

This is a fan-made, non-commercial project and is not affiliated with or endorsed by the creators or rights holders of *The Seven Deadly Sins*. The current build contains client-visible 3D item silhouettes for the eight forms. Flying uses standard player flight controls and particles; it does not yet implement a dedicated seated/riding pose or separate mount entity.
