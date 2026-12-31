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

  //? if >=1.21.6 {
  /^/^¹* Colors without alpha were opaque, now they are not drawn ¹^/
  private static int textColor(int color) {
    return (color & 0xFC000000) == 0 ? color | 0xFF000000 : color;
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, @javax.annotation.Nullable String text, int x, int y, int color, boolean shadow) {
    if (text == null) {
      return 0;
    }
    gui.drawString(font, text, x, y, textColor(color), shadow);
    return x + font.width(text);
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, @javax.annotation.Nullable String text, int x, int y, int color) {
    return drawString(gui, font, text, x, y, color, true);
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence text, int x, int y, int color, boolean shadow) {
    gui.drawString(font, text, x, y, textColor(color), shadow);
    return x + font.width(text);
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
    return drawString(gui, font, text, x, y, color, true);
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
    return drawString(gui, font, text.getVisualOrderText(), x, y, color, shadow);
  }

  public static int drawString(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color) {
    return drawString(gui, font, text, x, y, color, true);
  }

  public static void renderTooltip(GuiGraphics gui, net.minecraft.client.gui.Font font, java.util.List<net.minecraft.network.chat.Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> image, int x, int y) {
    renderTooltipInternal(gui, font, lines, image, x, y, null);
  }

  public static void renderTooltip(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component line, int x, int y) {
    renderTooltip(gui, font, java.util.List.of(line), java.util.Optional.empty(), x, y);
  }

  public static void renderTooltip(GuiGraphics gui, net.minecraft.client.gui.Font font, net.minecraft.world.item.ItemStack stack, int x, int y) {
    renderTooltipInternal(gui, font, net.minecraft.client.gui.screens.Screen.getTooltipFromItem(net.minecraft.client.Minecraft.getInstance(), stack), stack.getTooltipImage(), x, y, stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE));
  }

  private static void renderTooltipInternal(GuiGraphics gui, net.minecraft.client.gui.Font font, java.util.List<net.minecraft.network.chat.Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> image, int x, int y, @javax.annotation.Nullable ResourceLocation style) {
    java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> components = new java.util.ArrayList<>();
    for (net.minecraft.network.chat.Component line : lines) {
      components.add(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(line.getVisualOrderText()));
    }
    image.ifPresent(component -> components.add(components.isEmpty() ? 0 : 1, net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(component)));
    renderTooltipInternal(gui, font, components, x, y, net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE, style);
  }

  /^¹* Draws a tooltip over everything else with the position and scale of this moment ¹^/
  public static void renderTooltipInternal(GuiGraphics gui, net.minecraft.client.gui.Font font, java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> components, int x, int y, net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner positioner, @javax.annotation.Nullable ResourceLocation style) {
    if (components.isEmpty()) {
      return;
    }
    // only screens draw the deferred ones
    if (net.minecraft.client.Minecraft.getInstance().screen == null) {
      gui.nextStratum();
      gui.renderTooltip(font, components, x, y, positioner, style/^¹? if >=26.4 {¹^//^¹, 0¹^//^¹?} elif >=26.3 {¹^//^¹, false¹^//^¹?}¹^/);
      return;
    }
    org.joml.Matrix3x2f pose = new org.joml.Matrix3x2f(gui.pose());
    gui.deferredTooltip = () -> {
      org.joml.Matrix3x2fStack stack = gui.pose();
      stack.pushMatrix();
      stack.set(pose);
      gui.renderTooltip(font, components, x, y, positioner, style/^¹? if >=26.4 {¹^//^¹, 0¹^//^¹?} elif >=26.3 {¹^//^¹, false¹^//^¹?}¹^/);
      stack.popMatrix();
    };
  }
  ^///?}
}
*///?}
