package slimeknights.mantle.client.screen.book.element;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button.OnPress;
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
*///?}
import slimeknights.mantle.client.screen.book.ArrowButton;

public class ArrowElement extends ButtonElement {

  protected final ArrowButton button;

  public ArrowElement(int x, int y, ArrowButton.ArrowType arrowType, int arrowColor, int arrowColorHover, OnPress iPressable) {
    super(x, y, arrowType.w, arrowType.h);
    // pass in book data during draw
    this.button = new ArrowButton(null, x, y, arrowType, arrowColor, arrowColorHover, iPressable);
  }

  @Override
  public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, Font fontRenderer) {
    this.button.renderButton(graphics, mouseX, mouseY, partialTicks, parent.book);
  }

  @Override
  public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
    if (this.button != null && this.isHovered(mouseX, mouseY)) {
      //? if >=1.21.9 {
      /*this.button.onPress(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(mouseButton, 0)));
      *///?} else {
      this.button.onPress();
      //?}
    }
  }

}
