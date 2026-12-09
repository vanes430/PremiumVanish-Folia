# AGENTS.md — premiumvanish-folia

Patch layer Folia/Canvas 26.1.2 untuk PremiumVanish (proprietary, base jar
`libs/premiumvanish/PremiumVanish-2.10.3.jar` — persis satu jar di folder itu).

## Hard rules

- Edit hanya `work/patched/`. Jangan pernah edit `work/decompiled/`
  (read-only) atau `patches/*.patch` langsung — regenerate dengan
  `tools/scripts/generate_patches.sh`.
- Folia schedulers langsung di call site: `Bukkit.getGlobalRegionScheduler()`,
  `getRegionScheduler()`, entity `getScheduler()`. Dilarang
  `Bukkit.getScheduler()` / `BukkitRunnable` / FoliaLib / wrapper buatan.
  Delay awal task minimum 1 tick (0 ditolak Folia).
- Baris yang disentuh patch wajib bersih dari nama obfuscated
  (`var1`, `var2x`, `nullxx`, …) — rename variabelnya di scope method terkait.
  Strip leftover Lombok `@Generated` saat menyentuh file.
- Header patch hidup di `patches/meta.toml` (target path → subject/body).
  File `.patch` adalah output generate murni — jangan edit manual.
- Shaded tree `de/myzelyam/libraries/**` tidak pernah di-decompile/di-edit;
  dia tetap di jar via Layer 1.
- ProtocolLib sudah dicabut total dari server — jangan tambahkan lagi dalam
  bentuk apa pun (compile-only pun tidak). Kelas hook ProtocolLib dibiarkan
  sebagai bytecode Layer 1 apa adanya; jalur vanish tanpa ProtocolLib memakai
  Bukkit visibility API yang di-patch thread-safe.
- Command privat, tidak boleh nabrak plugin lain. Jangan tambah command/alias
  baru tanpa cek label jar lain di server.
- Java 25 toolchain; `canvas-api` di version catalog selalu dinamis
  `26.1.2.build.+` — jangan hardcode nomor build.

## Commands

```bash
bash tools/scripts/decompile_src.sh      # libs/premiumvanish/*.jar -> work/decompiled/
bash tools/scripts/apply_patches.sh      # work/decompiled -> work/patched + apply patches
bash tools/scripts/generate_patches.sh   # regenerate patches/ (headers dari meta.toml)
./gradlew clean build                    # -> build/libs/PremiumVanish-<VER>-folia-patched.jar
```

`work/decompiled/`, `work/patched/`, `build/` gitignored dan bisa
diregenerate — jangan pernah commit ketiganya.
