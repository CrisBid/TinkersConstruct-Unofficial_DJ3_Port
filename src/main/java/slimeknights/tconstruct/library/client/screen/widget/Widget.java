package slimeknights.tconstruct.library.client.screen.widget;

import slimeknights.tconstruct.library.client.screen.ElementScreen;
import slimeknights.tconstruct.library.client.screen.ScalableElementScreen;

import net.minecraft.client.gui.GuiGraphics;

/** PORT (DJ3 1.21.1): copied from Mantle 1.20, Mantle 1.21 reworked it around ScreenElement */
public abstract class Widget {

  public int xPos;
  public int yPos;
  public int height;
  public int width;

  public abstract void draw(GuiGraphics graphics);

  /**
   * Where the part will be drawn. Upper left corner.
   */
  public void setPosition(int x, int y) {
    this.xPos = x;
    this.yPos = y;
  }

  public void setSize(int width, int height) {
    this.width = width;
    this.height = height;
  }

  public void handleMouseClicked(int mouseX, int mouseY, int mouseButton) {

  }

  public void handleMouseReleased() {

  }
}

