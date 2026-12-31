package slimeknights.mantle.compat.client;

//? if <1.17 {
/*import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

// Drawing without shaders, as the game did before 1.17
public final class OldRender {
  private OldRender() {}

  // Uses the texture from now on
  public static void bind(ResourceLocation texture) {
    Minecraft.getInstance().getTextureManager().bind(texture);
  }

  public static void mul(PoseStack pose, Matrix4f matrix) {
    pose.last().pose().multiply(matrix);
  }

  // Draws an item in front of or behind the others
  public static void renderItem(ItemStack stack, int x, int y, int z) {
    ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
    float offset = renderer.blitOffset;
    renderer.blitOffset = offset + z;
    try {
      renderer.renderAndDecorateItem(stack, x, y);
    } finally {
      renderer.blitOffset = offset;
    }
  }

  // Uses the distances of the fog if they are closer than the current ones
  public static void closerFog(float start, float end) {
    if (GL11.glGetInteger(GL11.GL_FOG_MODE) == GL11.GL_LINEAR) {
      start = Math.min(start, GL11.glGetFloat(GL11.GL_FOG_START));
      end = Math.min(end, GL11.glGetFloat(GL11.GL_FOG_END));
    }
    RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
    RenderSystem.fogStart(start);
    RenderSystem.fogEnd(end);
  }

  // Draws something that takes no pose in the given one
  public static void withPose(PoseStack pose, Runnable action) {
    RenderSystem.pushMatrix();
    RenderSystem.multMatrix(pose.last().pose());
    try {
      action.run();
    } finally {
      RenderSystem.popMatrix();
    }
  }
}
*///?}
