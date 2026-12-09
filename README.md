# PremiumVanish-Folia

Folia/Canvas 26.1.2 patch layer for PremiumVanish 2.10.3 (proprietary base
jar vendored at `libs/premiumvanish/PremiumVanish-2.10.3.jar`).

PremiumVanish ships without `folia-supported` and schedules vanish-related
work through the Bukkit scheduler, so it cannot run on Canvas (Folia). This
repo keeps the original jar as the immutable base (Layer 1) and overlays
small, reviewable source patches (Layer 2) plus resource overrides
(Layer 3: `plugin.yml` gains `folia-supported: true`), producing a single
patched jar.

## How it works

```
libs/premiumvanish/PremiumVanish-2.10.3.jar   (proprietary base, never edited)
        │  decompile_src.sh (Vineflower, shaded libraries excluded)
        ▼
work/decompiled/  →  edit only in work/patched/  →  generate_patches.sh
        ▼
patches/*.patch   (generated outputs; headers from patches/meta.toml)
        ▼
./gradlew clean build  →  build/libs/PremiumVanish-2.10.3-folia-patched.jar
```

- Requires JDK 25.
- `canvas-api` is resolved dynamically (`26.1.2.build.+` in
  `gradle/libs.versions.toml`); patched sources compile against Canvas API
  plus the original jar.
- Shaded tree `de/myzelyam/libraries/**` is never decompiled or edited; it
  stays in the final jar via Layer 1.
- ProtocolLib is not used: the server runs without it, hook classes stay as
  dormant Layer-1 bytecode, and vanish toggling uses the Bukkit visibility
  API scheduled on the target player's region/entity thread.

See `AGENTS.md` for the hard rules agents must not break.

## PacketEvents features (no ProtocolLib)

ProtocolLib is not used — it was removed from the server by design. The
packet-level features that remain are implemented on PacketEvents 2.14.0
(softdepend `packetevents`; vendored compile-only jar in
`libs/packetevents/`, matching the server runtime):

- **HiddenCoordinates** via `WrapperPlayServerEntityStatus`
- **Silent-chest lid suppression** via a `WrapperPlayServerBlockAction`
  listener (AxVanish pattern)

Server-list ping reduction and advancement hiding use their existing Paper
event paths (ungated). The ProtocolLib packet hiders (Interception/Hybrid),
the PlayerInfo packet adapter, TargetGlows and VanishIndication stay
dormant: the hiders by design choice (the Prevention hider via the Bukkit
visibility API is the supported path), the latter two because PremiumVanish
itself disables them on 1.19.3+.

Tab-complete filtering also covers Paper's async completion events
(`AsyncTabCompleteEvent`, Brigadier suggestions), so vanished names no
longer leak through async suggestions. Push/collision disabling no longer
registers a scoreboard team named "Vanished" (which broadcast the vanished
roster in team packets); it uses `Player.setCollidable` instead, following
AxVanish's approach.
