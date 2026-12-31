package slimeknights.mantle.client;

//? if >=1.21.6 {
/*import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;

/^* Position and scale of a screen with the methods it had before Minecraft 1.21.6. There is no depth, what is drawn last goes on top ^/
public final class GuiPose {
  private final Matrix3x2fStack stack;

  private GuiPose(Matrix3x2fStack stack) {
    this.stack = stack;
  }

  public static GuiPose of(GuiGraphics graphics) {
    return new GuiPose(graphics.pose());
  }

  public void pushPose() {
    stack.pushMatrix();
  }

  public void popPose() {
    stack.popMatrix();
  }

  public void translate(double x, double y, double z) {
    stack.translate((float)x, (float)y);
  }

  public void scale(float x, float y, float z) {
    stack.scale(x, y);
  }
}
*///?}
