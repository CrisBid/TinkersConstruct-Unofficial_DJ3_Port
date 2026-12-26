package slimeknights.tconstruct.library.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;

import java.util.Collection;

/**
 * PORT (DJ3 1.21.1): NeoForge replaced the curative item list of effects with named {@link EffectCure}s.
 * Tinkers cures effects with specific items (the milk bucket, a helmet, a tool), so this maps each item to a cure:
 * milk bucket to {@link EffectCures#MILK}, honey bottle to {@link EffectCures#HONEY}, anything else to a cure named after the item.
 */
public final class EffectCureHelper {
  private EffectCureHelper() {}

  /** Gets the cure for the given item */
  public static EffectCure forItem(Item item) {
    if (item == Items.MILK_BUCKET) {
      return EffectCures.MILK;
    }
    if (item == Items.HONEY_BOTTLE) {
      return EffectCures.HONEY;
    }
    return EffectCure.get("tconstruct:item/" + BuiltInRegistries.ITEM.getKey(item));
  }

  /** Replaces the cures on the effect with the given items, replacing {@code MobEffectInstance#setCurativeItems} */
  public static void setCurativeItems(MobEffectInstance instance, Collection<Item> items) {
    instance.getCures().clear();
    for (Item item : items) {
      instance.getCures().add(forItem(item));
    }
  }

  /** Checks if the given stack cures the effect, replacing {@code MobEffectInstance#isCurativeItem} */
  public static boolean isCurativeItem(MobEffectInstance instance, ItemStack stack) {
    return instance.getCures().contains(forItem(stack.getItem()));
  }

  /** Removes all effects the stack cures, replacing {@code LivingEntity#curePotionEffects(ItemStack)} */
  public static boolean cure(LivingEntity entity, ItemStack stack) {
    return entity.removeEffectsCuredBy(forItem(stack.getItem()));
  }

  /** Checks if the effect can be cured by anything */
  public static boolean isCurable(MobEffectInstance instance) {
    return !instance.getCures().isEmpty();
  }
}
