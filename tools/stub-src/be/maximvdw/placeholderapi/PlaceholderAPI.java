package be.maximvdw.placeholderapi;

import org.bukkit.OfflinePlayer;

/**
 * Compile-only stub for the MVdW PlaceholderAPI surface used by
 * PlaceholderMgr (replacePlaceholders). The real plugin is a soft
 * dependency: at runtime PV only calls this when MVdWPlaceholderAPI is
 * installed, and the stub jar is never packaged into the patched jar.
 */
public final class PlaceholderAPI {
   private PlaceholderAPI() {
   }

   public static String replacePlaceholders(OfflinePlayer player, String text) {
      return text;
   }
}
