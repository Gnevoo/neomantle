package slimeknights.mantle.client;

//? if >=1.21.2 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

/^* The methods to draw textures that {@link GuiGraphics} had before Minecraft 1.21.2 ^/
public final class GuiCompat {
  private static int color = -1;

  private GuiCompat() {}

  /^* Sets the color of the textures drawn next from this class ^/
  public static void setColor(GuiGraphics gui, float red, float green, float blue, float alpha) {
    color = ARGB.colorFromFloat(alpha, red, green, blue);
  }

  public static void blit(GuiGraphics gui, ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
    gui.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, width, height, 256, 256, color);
  }

  public static void blit(GuiGraphics gui, ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
    gui.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight, color);
  }

  public static void blit(GuiGraphics gui, ResourceLocation texture, int x, int y, int z, float u, float v, int width, int height, int textureWidth, int textureHeight) {
    gui.pose().pushPose();
    gui.pose().translate(0, 0, z);
    blit(gui, texture, x, y, u, v, width, height, textureWidth, textureHeight);
    gui.pose().popPose();
  }

  public static void blit(GuiGraphics gui, ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
    gui.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
  }

  public static void blit(GuiGraphics gui, int x, int y, int z, int width, int height, TextureAtlasSprite sprite) {
    blitSprite(gui, sprite, x, y, z, width, height);
  }

  public static void blit(GuiGraphics gui, int x, int y, int z, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha) {
    int old = color;
    setColor(gui, red, green, blue, alpha);
    blitSprite(gui, sprite, x, y, z, width, height);
    color = old;
  }

  public static void blitSprite(GuiGraphics gui, TextureAtlasSprite sprite, int x, int y, int z, int width, int height) {
    gui.pose().pushPose();
    gui.pose().translate(0, 0, z);
    gui.blitSprite(RenderType::guiTextured, sprite, x, y, width, height, color);
    gui.pose().popPose();
  }

  public static void blitSprite(GuiGraphics gui, ResourceLocation sprite, int x, int y, int width, int height) {
    gui.blitSprite(RenderType::guiTextured, sprite, x, y, width, height, color);
  }

  public static void blitSprite(GuiGraphics gui, ResourceLocation sprite, int x, int y, int z, int width, int height) {
    gui.pose().pushPose();
    gui.pose().translate(0, 0, z);
    blitSprite(gui, sprite, x, y, width, height);
    gui.pose().popPose();
  }

  public static void blitSprite(GuiGraphics gui, ResourceLocation sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height) {
    gui.blitSprite(RenderType::guiTextured, sprite, textureWidth, textureHeight, u, v, x, y, width, height);
  }
}
*///?}
