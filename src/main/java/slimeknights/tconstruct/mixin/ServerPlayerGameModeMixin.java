package slimeknights.tconstruct.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.IBlockStartBreakItem;

/** PORT (DJ3 1.21.1): restores the item block start break hook, see {@link IBlockStartBreakItem} */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
  @Shadow
  @Final
  protected ServerPlayer player;

  /** Runs right after the break event passed, before the block entity is fetched */
  @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;", ordinal = 0), cancellable = true)
  private void tconstruct$onBlockStartBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    ItemStack stack = this.player.getMainHandItem();
    if (!stack.isEmpty() && stack.getItem() instanceof IBlockStartBreakItem item && item.onBlockStartBreak(stack, pos, this.player)) {
      cir.setReturnValue(false);
    }
  }
}
