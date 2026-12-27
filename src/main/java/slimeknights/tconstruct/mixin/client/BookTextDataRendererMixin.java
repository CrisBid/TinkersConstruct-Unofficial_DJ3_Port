package slimeknights.tconstruct.mixin.client;

import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.client.screen.book.TextDataRenderer;

/**
 * PORT (DJ3 1.21.1): Mantle's cropStringBySize returns an empty array when the text is only line breaks
 * ({@code "\r".split("\r")} is empty), then drawText reads {@code split[split.length - 1]} and crashes the game.
 * Return a single empty line instead.
 */
@Mixin(value = TextDataRenderer.class, remap = false)
public class BookTextDataRendererMixin {
  @Inject(method = "cropStringBySize(Ljava/lang/String;Ljava/lang/String;IIILnet/minecraft/client/gui/Font;F)[Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
  private static void tconstruct$neverEmpty(String s, String modifiers, int width, int height, int firstWidth, Font fr, float scale, CallbackInfoReturnable<String[]> cir) {
    if (cir.getReturnValue().length == 0) {
      cir.setReturnValue(new String[] { "" });
    }
  }
}
