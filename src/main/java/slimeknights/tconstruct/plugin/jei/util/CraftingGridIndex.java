package slimeknights.tconstruct.plugin.jei.util;

/** PORT (DJ3 1.21.1): copia do {@code MantleJEIConstants#getCraftingIndex} do Mantle 1.20, removido no 1.21 */
public final class CraftingGridIndex {
  private CraftingGridIndex() {}

  /** Maps a recipe ingredient index to the index in the 3x3 crafting grid */
  public static int getCraftingIndex(int i, int width, int height) {
    int index;
    if (width == 1) {
      if (height == 3) {
        index = (i * 3) + 1;
      } else if (height == 2) {
        index = (i * 3) + 1;
      } else {
        index = 4;
      }
    } else if (height == 1) {
      index = i + 3;
    } else if (width == 2) {
      index = i;
      if (i > 1) {
        index++;
        if (i > 3) {
          index++;
        }
      }
    } else if (height == 2) {
      index = i + 3;
    } else {
      index = i;
    }
    return index;
  }
}
