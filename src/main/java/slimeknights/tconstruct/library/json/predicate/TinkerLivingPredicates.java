package slimeknights.tconstruct.library.json.predicate;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.data.predicate.entity.EntityPredicate;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;

/**
 * PORT (DJ3 1.21.1): no Mantle 1.21 os singletons simples (fogo, chão, água...) saíram do {@link LivingEntityPredicate} e foram para o {@link EntityPredicate}.
 * Aqui ficam as versões para entidades vivas, via {@link LivingEntityPredicate#fallback(IJsonPredicate)}, com os mesmos nomes que o Tinkers 1.20 usava.
 */
public final class TinkerLivingPredicates {
  private TinkerLivingPredicates() {}

  public static final IJsonPredicate<LivingEntity> FIRE_IMMUNE = LivingEntityPredicate.fallback(EntityPredicate.FIRE_IMMUNE);
  public static final IJsonPredicate<LivingEntity> ON_FIRE = LivingEntityPredicate.fallback(EntityPredicate.ON_FIRE);
  public static final IJsonPredicate<LivingEntity> CAN_FREEZE = LivingEntityPredicate.fallback(EntityPredicate.CAN_FREEZE);
  public static final IJsonPredicate<LivingEntity> IS_FREEZING = LivingEntityPredicate.fallback(EntityPredicate.IS_FREEZING);
  public static final IJsonPredicate<LivingEntity> IS_IN_POWDERED_SNOW = LivingEntityPredicate.fallback(EntityPredicate.IS_IN_POWDERED_SNOW);
  public static final IJsonPredicate<LivingEntity> ON_GROUND = LivingEntityPredicate.fallback(EntityPredicate.ON_GROUND);
  public static final IJsonPredicate<LivingEntity> CROUCHING = LivingEntityPredicate.fallback(EntityPredicate.CROUCHING);
  public static final IJsonPredicate<LivingEntity> SPRINTING = LivingEntityPredicate.fallback(EntityPredicate.SPRINTING);
  public static final IJsonPredicate<LivingEntity> EYES_IN_WATER = LivingEntityPredicate.fallback(EntityPredicate.EYES_IN_WATER);
  public static final IJsonPredicate<LivingEntity> FEET_IN_WATER = LivingEntityPredicate.fallback(EntityPredicate.FEET_IN_WATER);
  public static final IJsonPredicate<LivingEntity> UNDERWATER = LivingEntityPredicate.fallback(EntityPredicate.UNDERWATER);
  public static final IJsonPredicate<LivingEntity> RAINING = LivingEntityPredicate.fallback(EntityPredicate.RAINING);
}
