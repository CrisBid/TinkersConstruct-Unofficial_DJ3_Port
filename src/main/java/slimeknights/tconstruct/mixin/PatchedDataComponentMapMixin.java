package slimeknights.tconstruct.mixin;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.TinkerItemData;

/**
 * PORT (DJ3 unofficial 1.21.1 port): component maps share values when copied or patched from another map.
 * Tinkers mutates its item tag in place, so give every map its own copy of the tag.
 * @see TinkerItemData
 */
@Mixin(PatchedDataComponentMap.class)
public abstract class PatchedDataComponentMapMixin {
  @Inject(method = "copy", at = @At("RETURN"))
  private void tconstruct$isolateCopy(CallbackInfoReturnable<PatchedDataComponentMap> cir) {
    TinkerItemData.isolate(cir.getReturnValue());
  }

  @Inject(method = "fromPatch", at = @At("RETURN"))
  private static void tconstruct$isolateFromPatch(DataComponentMap prototype, DataComponentPatch patch, CallbackInfoReturnable<PatchedDataComponentMap> cir) {
    TinkerItemData.isolate(cir.getReturnValue());
  }

  @Inject(method = "applyPatch", at = @At("TAIL"))
  private void tconstruct$isolateApplyPatch(DataComponentPatch patch, CallbackInfo ci) {
    TinkerItemData.isolate((PatchedDataComponentMap) (Object) this);
  }

  @Inject(method = "restorePatch", at = @At("TAIL"))
  private void tconstruct$isolateRestorePatch(DataComponentPatch patch, CallbackInfo ci) {
    TinkerItemData.isolate((PatchedDataComponentMap) (Object) this);
  }

  @Inject(method = "setAll", at = @At("TAIL"))
  private void tconstruct$isolateSetAll(DataComponentMap map, CallbackInfo ci) {
    TinkerItemData.isolate((PatchedDataComponentMap) (Object) this);
  }
}
