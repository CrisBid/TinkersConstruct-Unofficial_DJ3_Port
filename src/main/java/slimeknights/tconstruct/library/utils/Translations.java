package slimeknights.tconstruct.library.utils;

import net.neoforged.fml.i18n.FMLTranslations;

/** PORT (DJ3 1.21.1): replaces the removed {@code ForgeI18n} */
public final class Translations {
  private Translations() {}

  /** Gets the raw translation pattern for the key, or the key if missing. Same behavior as {@code ForgeI18n.getPattern} */
  public static String getPattern(String key) {
    return FMLTranslations.getPattern(key, () -> key);
  }
}
