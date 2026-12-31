package slimeknights.tconstruct.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.recipe.TinkerRecipeId;

/**
 * PORT (DJ3 1.21.1): o KubeJS decodifica as receitas originais por conta própria (KubeRecipe.getOriginalRecipe) para
 * testar os filtros dos event.remove/replace; sem o ID publicado, toda receita do Tinkers falhava ali com "Unable to
 * determine recipe ID" (milhares de avisos no log) e os filtros nunca achavam receitas do Tinkers. Ver {@link TinkerRecipeId}.
 * Pseudo: só se aplica quando o KubeJS está instalado.
 */
@Pseudo
@Mixin(targets = "dev.latvian.mods.kubejs.recipe.KubeRecipe", remap = false)
public abstract class KubeRecipeMixin {
  @Shadow(remap = false)
  public ResourceLocation id;

  @Inject(method = "getOriginalRecipe", at = @At("HEAD"), remap = false, require = 0)
  private void tconstruct$originalStart(CallbackInfoReturnable<?> cir) {
    TinkerRecipeId.set(id);
  }

  @Inject(method = "getOriginalRecipe", at = @At("RETURN"), remap = false, require = 0)
  private void tconstruct$originalEnd(CallbackInfoReturnable<?> cir) {
    TinkerRecipeId.set(null);
  }
}
