package slimeknights.tconstruct.mixin;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;

/** PORT (DJ3 1.21.1): publishes the recipe ID while decoding synced recipes on the client, see {@link TinkerRecipeId} */
@Mixin(RecipeHolder.class)
public abstract class RecipeHolderMixin {
  @Shadow @Final @Mutable
  public static StreamCodec<RegistryFriendlyByteBuf,RecipeHolder<?>> STREAM_CODEC;

  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void tconstruct$wrapCodec(CallbackInfo ci) {
    StreamCodec<RegistryFriendlyByteBuf,RecipeHolder<?>> original = STREAM_CODEC;
    STREAM_CODEC = new StreamCodec<>() {
      @Override
      public RecipeHolder<?> decode(RegistryFriendlyByteBuf buffer) {
        ResourceLocation id = ResourceLocation.STREAM_CODEC.decode(buffer);
        Recipe<?> recipe = TinkerRecipeId.withId(id, () -> Recipe.STREAM_CODEC.decode(buffer));
        return new RecipeHolder<>(id, recipe);
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, RecipeHolder<?> holder) {
        original.encode(buffer, holder);
      }
    };
  }
}
