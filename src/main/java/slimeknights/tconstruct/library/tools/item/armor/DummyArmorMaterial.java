package slimeknights.tconstruct.library.tools.item.armor;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;

/**
 * Armor material that returns 0 except for name, since we bypass all the usages.
 * PORT (DJ3 1.21.1): {@link ArmorMaterial} is a registered record in 1.21, so this is now a factory for the record.
 * Register the result, see {@link slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial#REGISTER}.
 */
public final class DummyArmorMaterial {
  private DummyArmorMaterial() {}

  /**
   * Creates an armor material with no stats, armor values come from the tool stats instead.
   * @param id          Material name, also the texture layer name
   * @param equipSound  Sound to play when equipping
   */
  public static ArmorMaterial create(ResourceLocation id, Holder<SoundEvent> equipSound) {
    EnumMap<Type,Integer> defense = new EnumMap<>(Type.class);
    for (Type type : Type.values()) {
      defense.put(type, 0);
    }
    return new ArmorMaterial(defense, 0, equipSound, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(id)), 0, 0);
  }
}
