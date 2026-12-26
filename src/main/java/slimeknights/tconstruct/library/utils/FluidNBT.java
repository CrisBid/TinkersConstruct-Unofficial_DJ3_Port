package slimeknights.tconstruct.library.utils;

import java.util.List;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.FluidStack;
import slimeknights.tconstruct.TConstruct;

/**
 * PORT (DJ3 1.21.1): replacement for the removed {@code FluidStack#loadFluidStackFromNBT} and {@code FluidStack#writeToNBT}.
 * The 1.21 methods need a {@link net.minecraft.core.HolderLookup.Provider}, which tool and block NBT helpers do not have,
 * so this uses the fluid stack codec with plain {@link NbtOps}. That covers fluids and built in registry components (such as potions);
 * components referencing datapack registries would fail to save and are logged.
 */
public final class FluidNBT {
  private FluidNBT() {}

  /** Reads a fluid stack from NBT, returning empty if missing or invalid */
  public static FluidStack read(CompoundTag tag) {
    if (tag.isEmpty()) {
      return FluidStack.EMPTY;
    }
    return FluidStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, tag)
      .resultOrPartial(error -> TConstruct.LOG.error("Failed to read fluid from NBT: {}", error))
      .orElse(FluidStack.EMPTY);
  }

  /** Writes a fluid stack to NBT, empty fluids write an empty tag */
  public static CompoundTag write(FluidStack fluid) {
    if (fluid.isEmpty()) {
      return new CompoundTag();
    }
    Tag tag = FluidStack.OPTIONAL_CODEC.encodeStart(NbtOps.INSTANCE, fluid)
      .resultOrPartial(error -> TConstruct.LOG.error("Failed to write fluid {} to NBT: {}", fluid, error))
      .orElse(null);
    return tag instanceof CompoundTag compound ? compound : new CompoundTag();
  }

  /** Writes a fluid stack into the given tag, for parity with the old {@code writeToNBT} */
  public static CompoundTag write(FluidStack fluid, CompoundTag tag) {
    tag.merge(write(fluid));
    return tag;
  }

  /**
   * Encodes the components of the fluid as NBT, replacing the removed {@code FluidStack#getTag()} for NBT predicates.
   * Keys are component IDs, for example {@code minecraft:potion_contents}.
   * @return  Component tag, or null if the fluid has no extra components
   */
  @Nullable
  public static CompoundTag components(FluidStack fluid) {
    DataComponentPatch patch = fluid.getComponentsPatch();
    if (patch.isEmpty()) {
      return null;
    }
    return DataComponentPatch.CODEC.encodeStart(RegistryAccessHelper.get().createSerializationContext(NbtOps.INSTANCE), patch)
      .result().filter(tag -> tag instanceof CompoundTag).map(tag -> (CompoundTag) tag).orElse(null);
  }

  /** Gets all effects of the potion on the fluid, replacing {@code PotionUtils.getPotion(tag).getEffects()} */
  public static List<MobEffectInstance> potionEffects(FluidStack fluid) {
    List<MobEffectInstance> effects = new ArrayList<>();
    fluid.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().forEach(effects::add);
    return effects;
  }
}
