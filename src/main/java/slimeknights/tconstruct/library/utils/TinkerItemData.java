package slimeknights.tconstruct.library.utils;

import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.registration.deferred.DataComponentTypeDeferredRegister;
import slimeknights.mantle.registration.holder.DeferredDataComponent;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;

/**
 * PORT (DJ3 unofficial 1.21.1 port): replacement for the removed {@code ItemStack#getTag()} family.
 * <p>
 * Tinkers' data model shares one mutable {@link CompoundTag} between an {@link ItemStack} and its {@code ToolStack},
 * so edits to the tool are mirrored on the stack. In 1.21 stacks only hold data components, and copying a stack shares
 * component values between both copies. To keep the old semantics safely:
 * <ul>
 *   <li>all Tinkers stack NBT lives in one data component, {@link #TAG} ({@code tconstruct:data});</li>
 *   <li>{@code PatchedDataComponentMapMixin} calls {@link #isolate(PatchedDataComponentMap)} whenever a component map
 *       receives values from another map (copy, patch, setAll), so every stack owns its own tag instance.</li>
 * </ul>
 * With that guarantee the tag returned here may be mutated in place, exactly like the 1.20 stack tag.
 */
public final class TinkerItemData {
  private TinkerItemData() {}

  /** Register for the Tinkers item data component, registered in {@code TinkerModule#initRegisters} */
  public static final DataComponentTypeDeferredRegister REGISTER = new DataComponentTypeDeferredRegister(Registries.DATA_COMPONENT_TYPE, TConstruct.MOD_ID);
  /** Component holding all Tinkers stack NBT, the 1.21 equivalent of the old stack tag */
  public static final DeferredDataComponent<CompoundTag> TAG = REGISTER.registerPersistent("data", CompoundTag.CODEC, ByteBufCodecs.COMPOUND_TAG);

  /** Gets the tag on the stack, or null if it has none. Equivalent to the old {@code ItemStack#getTag()} */
  @Nullable
  public static CompoundTag getTag(ItemStack stack) {
    return stack.get(TAG);
  }

  /** Checks if the stack has a tinkers tag. Equivalent to the old {@code ItemStack#hasTag()} */
  public static boolean hasTag(ItemStack stack) {
    return stack.has(TAG);
  }

  /** Gets the tag on the stack, creating it if missing. Equivalent to the old {@code ItemStack#getOrCreateTag()} */
  public static CompoundTag getOrCreateTag(ItemStack stack) {
    CompoundTag tag = stack.get(TAG);
    if (tag == null) {
      tag = new CompoundTag();
      if (!stack.isEmpty()) {
        stack.set(TAG, tag);
      }
    }
    return tag;
  }

  /** Gets the tag on the stack, or an empty detached tag if missing. Changes to the empty tag are not saved. */
  public static CompoundTag getTagOrEmpty(ItemStack stack) {
    CompoundTag tag = stack.get(TAG);
    return tag == null ? new CompoundTag() : tag;
  }

  /** Sets the tag on the stack, removing it if null or empty. Equivalent to the old {@code ItemStack#setTag(CompoundTag)} */
  public static void setTag(ItemStack stack, @Nullable CompoundTag tag) {
    if (tag == null || tag.isEmpty()) {
      stack.remove(TAG);
    } else if (!stack.isEmpty()) {
      stack.set(TAG, tag);
    }
  }

  /**
   * Attaches the given tag instance to the stack even if empty, so later edits to the tag are mirrored on the stack.
   * Replacement for the old raw {@code stack.tag = nbt} field access used by {@code ToolStack}.
   */
  public static void attach(ItemStack stack, CompoundTag tag) {
    if (!stack.isEmpty()) {
      stack.set(TAG, tag);
    }
  }

  /** Gets the given sub tag, creating it if missing. Equivalent to the old {@code ItemStack#getOrCreateTagElement(String)} */
  public static CompoundTag getOrCreateTagElement(ItemStack stack, String key) {
    CompoundTag tag = getOrCreateTag(stack);
    if (tag.contains(key, CompoundTag.TAG_COMPOUND)) {
      return tag.getCompound(key);
    }
    CompoundTag element = new CompoundTag();
    tag.put(key, element);
    return element;
  }

  /**
   * Gives the map its own instance of the tinkers tag. Called by the mixin after a map takes values from another one,
   * so that two stacks never share a mutable tag.
   */
  public static void isolate(PatchedDataComponentMap map) {
    // TAG may not be bound yet if a stack is copied during early registry setup
    if (TAG.isBound()) {
      CompoundTag tag = map.get(TAG.get());
      if (tag != null) {
        map.set(TAG.get(), tag.copy());
      }
    }
  }
}
