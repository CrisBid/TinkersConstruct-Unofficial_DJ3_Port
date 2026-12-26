package slimeknights.tconstruct.library.utils;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 1.21.1): fluid stacks no longer have NBT, they have data components.
 * This helper stores the component patch as a compound so code that kept a "fluid tag" next to the fluid still works.
 */
public final class FluidTagHelper {
  private FluidTagHelper() {}

  /** Gets the component patch of the fluid as a tag, or null if it has no components */
  @Nullable
  public static CompoundTag getTag(FluidStack fluid) {
    DataComponentPatch patch = fluid.getComponentsPatch();
    if (patch.isEmpty()) {
      return null;
    }
    Tag tag = DataComponentPatch.CODEC.encodeStart(RegistryAccessHelper.get().createSerializationContext(NbtOps.INSTANCE), patch).result().orElse(null);
    return tag instanceof CompoundTag compound ? compound : null;
  }

  /** Parses a component patch from a tag, empty patch if null or invalid */
  public static DataComponentPatch getPatch(@Nullable CompoundTag tag) {
    if (tag == null || tag.isEmpty()) {
      return DataComponentPatch.EMPTY;
    }
    return DataComponentPatch.CODEC.parse(RegistryAccessHelper.get().createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(DataComponentPatch.EMPTY);
  }

  /** Creates a fluid stack from a fluid, amount, and component tag */
  @SuppressWarnings("deprecation")
  public static FluidStack create(Fluid fluid, int amount, @Nullable CompoundTag tag) {
    if (fluid == null || amount <= 0) {
      return FluidStack.EMPTY;
    }
    return new FluidStack(fluid.builtInRegistryHolder(), amount, getPatch(tag));
  }
}
