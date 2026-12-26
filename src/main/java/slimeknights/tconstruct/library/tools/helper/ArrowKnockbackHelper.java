package slimeknights.tconstruct.library.tools.helper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import slimeknights.tconstruct.TConstruct;

/**
 * PORT (DJ3 1.21.1): na 1.21 o {@link AbstractArrow} perdeu {@code setKnockback}/{@code getKnockback}; o knockback vanilla vem dos encantamentos da arma.
 * O knockback extra dos modificadores (punch) fica guardado nos persistent data da flecha e é aplicado quando ela causa dano, com a mesma fórmula da 1.20.
 */
@EventBusSubscriber(modid = TConstruct.MOD_ID, bus = Bus.GAME)
public final class ArrowKnockbackHelper {
  private static final String KEY = TConstruct.MOD_ID + ":knockback";

  private ArrowKnockbackHelper() {}

  /** Gets the extra knockback on the arrow */
  public static float getKnockback(AbstractArrow arrow) {
    return arrow.getPersistentData().getFloat(KEY);
  }

  /** Adds extra knockback to the arrow */
  public static void addKnockback(AbstractArrow arrow, float amount) {
    CompoundTag data = arrow.getPersistentData();
    data.putFloat(KEY, data.getFloat(KEY) + amount);
  }

  @SubscribeEvent
  static void onLivingDamage(LivingDamageEvent.Post event) {
    if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
      float knockback = getKnockback(arrow);
      if (knockback > 0) {
        LivingEntity target = event.getEntity();
        double resistance = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 vec = arrow.getDeltaMovement().multiply(1, 0, 1).normalize().scale(knockback * 0.6 * resistance);
        if (vec.lengthSqr() > 0) {
          target.push(vec.x, 0.1, vec.z);
        }
      }
    }
  }
}
