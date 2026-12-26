package slimeknights.tconstruct.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;

/** PORT (DJ3 1.21.1): publishes the ID of the recipe being parsed, see {@link TinkerRecipeId} */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
  @ModifyVariable(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("STORE"), ordinal = 0)
  private ResourceLocation tconstruct$captureId(ResourceLocation id) {
    TinkerRecipeId.set(id);
    return id;
  }

  @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("RETURN"))
  private void tconstruct$clearId(CallbackInfo ci) {
    TinkerRecipeId.set(null);
  }

  @Inject(method = "fromJson", at = @At("HEAD"))
  private static void tconstruct$fromJsonStart(ResourceLocation id, com.google.gson.JsonObject json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfoReturnable<?> cir) {
    TinkerRecipeId.set(id);
  }

  @Inject(method = "fromJson", at = @At("RETURN"))
  private static void tconstruct$fromJsonEnd(ResourceLocation id, com.google.gson.JsonObject json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfoReturnable<?> cir) {
    TinkerRecipeId.set(null);
  }
}
