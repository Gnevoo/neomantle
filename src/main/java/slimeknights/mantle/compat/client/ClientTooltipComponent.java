package slimeknights.mantle.compat.client;

//? if <1.17 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;

// Line of a tooltip, as the class that the game has since 1.17
public record ClientTooltipComponent(FormattedCharSequence text) {
  public static ClientTooltipComponent create(FormattedCharSequence text) {
    return new ClientTooltipComponent(text);
  }

  public int getWidth(Font font) {
    return font.width(this.text);
  }

  public int getHeight() {
    return 10;
  }
}
*///?}
