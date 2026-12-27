package slimeknights.tconstruct.library.recipe;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import slimeknights.tconstruct.TConstruct;

/**
 * PORT (DJ3 1.21.1): placeholder game test so {@code runGameTestServer} can start a headless server.
 * The real check is {@link RecipeSyncValidator}, which runs on server start. Only registered when the
 * {@code neoforge.enabledGameTestNamespaces} system property includes tconstruct, so it never runs in a normal game.
 */
@GameTestHolder(TConstruct.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecipeSyncGameTest {
  @GameTest(template = "dj3_empty")
  public static void serverStarts(GameTestHelper helper) {
    helper.succeed();
  }
}
