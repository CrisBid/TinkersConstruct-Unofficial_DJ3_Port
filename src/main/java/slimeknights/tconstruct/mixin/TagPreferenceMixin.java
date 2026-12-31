package slimeknights.tconstruct.mixin;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * PORT DJ3: a preferência de tags do Mantle lê um config de servidor (tagPreferences), que só carrega quando o servidor
 * inicia, depois das receitas. O KubeJS, ao aplicar event.remove({ output }), chama getResultItem das fundições do
 * Tinkers com saída por tag ainda durante o carregamento das receitas, e o Mantle lançava "Cannot get config value
 * before config is loaded" (164 erros no log, e a receita não era testada pelo filtro).
 * Enquanto o config não carregou, usa o valor padrão. O cache de preferências do Mantle é limpo no TagsUpdatedEvent,
 * logo depois do carregamento, então o valor configurado continua valendo no jogo.
 */
@Mixin(targets = "slimeknights.mantle.recipe.helper.TagPreference$RegistryComparator", remap = false)
public abstract class TagPreferenceMixin {
  @Redirect(method = "compare", remap = false, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$ConfigValue;get()Ljava/lang/Object;"))
  private Object tconstruct$preferenceOrDefault(ModConfigSpec.ConfigValue<?> value) {
    try {
      return value.get();
    } catch (IllegalStateException e) {
      return value.getDefault();
    }
  }
}
