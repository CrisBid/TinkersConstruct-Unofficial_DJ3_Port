package slimeknights.tconstruct.library.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * PORT (DJ3 1.21.1): o LootContext perdeu {@code getLootingModifier()}; o looting agora é um encantamento de datapack.
 * Lê o nível de Looting do atacante, que inclui o looting dado por modificadores (via hook de nível de encantamento da NeoForge).
 */
public final class LootingHelper {
  private LootingHelper() {}

  /** Gets the looting level for the given loot context */
  public static int getLooting(LootContext context) {
    if (context.getParamOrNull(LootContextParams.ATTACKING_ENTITY) instanceof LivingEntity living) {
      return context.getLevel().registryAccess().lookup(Registries.ENCHANTMENT)
        .flatMap(lookup -> lookup.get(Enchantments.LOOTING))
        .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, living))
        .orElse(0);
    }
    return 0;
  }

  /** PORT (DJ3 1.21.1): nivel de um encantamento (chave de datapack) num item */
  public static int getEnchantmentLevel(net.minecraft.world.level.Level level, net.minecraft.world.item.ItemStack stack, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key) {
    return level.registryAccess().lookup(Registries.ENCHANTMENT)
      .flatMap(lookup -> lookup.get(key))
      .map(stack::getEnchantmentLevel)
      .orElse(0);
  }

  /** PORT (DJ3 1.21.1): nivel de looting de quem causou o dano */
  public static int getLooting(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source) {
    if (source.getEntity() instanceof LivingEntity living) {
      return level.registryAccess().lookup(Registries.ENCHANTMENT)
        .flatMap(lookup -> lookup.get(Enchantments.LOOTING))
        .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, living))
        .orElse(0);
    }
    return 0;
  }
}
