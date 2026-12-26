package slimeknights.tconstruct.common.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import slimeknights.tconstruct.common.TinkerEffect;

import java.util.Objects;
import java.util.function.Supplier;

/** Handles creating fake registry entries to datagen entries based on other mods */
public class FakeRegistryEntry {
  /**
   * Creates a dummy registry entry.
   * PORT (DJ3 1.21.1): Forge registries are gone. Unfreeze the vanilla registry, re-enable intrusive holders (needed by blocks, items and entities),
   * register, then freeze again. Only meant for datagen.
   */
  @SuppressWarnings({"deprecation", "unchecked"})
  private static synchronized <T> T getOrCreate(Registry<T> registry, ResourceLocation id, Supplier<T> constructor) {
    if (registry.containsKey(id)) {
      return Objects.requireNonNull(registry.get(id));
    }
    MappedRegistry<T> mapped = (MappedRegistry<T>) registry;
    mapped.unfreeze();
    try {
      Field intrusive = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
      intrusive.setAccessible(true);
      if (intrusive.get(mapped) == null) {
        intrusive.set(mapped, new IdentityHashMap<>());
      }
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Failed to enable intrusive holders for fake registry entry " + id, e);
    }
    T value = constructor.get();
    Registry.register(registry, id, value);
    mapped.freeze();
    return value;
  }

  /** Gets or creates a fake block with the given ID */
  public static Block block(ResourceLocation id) {
    return getOrCreate(BuiltInRegistries.BLOCK, id, () -> new Block(BlockBehaviour.Properties.of()));
  }

  /** Gets or creates a fake item with the given ID */
  public static Item item(ResourceLocation id) {
    return getOrCreate(BuiltInRegistries.ITEM, id, () -> new Item(new Item.Properties()));
  }

  /** Gets or creates a fake mob effect with the given ID */
  public static MobEffect effect(ResourceLocation id) {
    return getOrCreate(BuiltInRegistries.MOB_EFFECT, id, () -> new TinkerEffect(MobEffectCategory.NEUTRAL, false));
  }

  /** Gets or creates a fake entity with the given ID */
  public static <T extends Entity> EntityType<?> entity(ResourceLocation id) {
    return getOrCreate(BuiltInRegistries.ENTITY_TYPE, id, () ->
      EntityType.Builder.of((type, level) -> {
        throw new UnsupportedOperationException("Cannot create instance of fake entity");
      }, MobCategory.MISC).build(id.toString()));
  }
}
