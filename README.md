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
