package slimeknights.tconstruct.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.IDynamicRarity;

/** PORT (DJ3 1.21.1): restores stack sensitive rarity, see {@link IDynamicRarity} */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
  @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
  private void tconstruct$dynamicRarity(CallbackInfoReturnable<Rarity> cir) {
    ItemStack self = (ItemStack)(Object)this;
    if (self.getItem() instanceof IDynamicRarity dynamic) {
      cir.setReturnValue(dynamic.getRarity(self));
    }
  }
}
