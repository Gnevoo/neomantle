package slimeknights.mantle.compat.client;

//? if <1.20 {
/*import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/^* Stand-in for the graphics object of Minecraft 1.20 on older versions, wrapping a pose stack ^/
public class GuiGraphics {
  private final Minecraft minecraft = Minecraft.getInstance();
  private final PoseStack pose;
  private final MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
  @Nullable
  private static Screen tooltipScreen;
  private static int tooltipScreenWidth;
  private static int tooltipScreenHeight;

  public GuiGraphics(PoseStack pose) {
    this.pose = pose;
  }

  public int guiWidth() {
    return this.minecraft.getWindow().getGuiScaledWidth();
  }

  public int guiHeight() {
    return this.minecraft.getWindow().getGuiScaledHeight();
  }

  public PoseStack pose() {
    return this.pose;
  }

  public MultiBufferSource.BufferSource bufferSource() {
    return this.bufferSource;
  }

  public void flush() {
    RenderSystem.disableDepthTest();
    this.bufferSource.endBatch();
    RenderSystem.enableDepthTest();
  }

  public void setColor(float red, float green, float blue, float alpha) {
    RenderSystem.setShaderColor(red, green, blue, alpha);
  }

  public void enableScissor(int x1, int y1, int x2, int y2) {
    //? if <1.19.3 {
    /^com.mojang.blaze3d.platform.Window window = Minecraft.getInstance().getWindow();
    double scale = window.getGuiScale();
    RenderSystem.enableScissor((int) (x1 * scale), (int) (window.getHeight() - y2 * scale), (int) ((x2 - x1) * scale), (int) ((y2 - y1) * scale));
    ^///?} else
    GuiComponent.enableScissor(x1, y1, x2, y2);
  }

  public void disableScissor() {
    //? if <1.19.3 {
    /^RenderSystem.disableScissor();
    ^///?} else
    GuiComponent.disableScissor();
  }

  public void hLine(int x1, int x2, int y, int color) {
    Lines.hLineOf(this.pose, x1, x2, y, color);
  }

  public void hLine(RenderType renderType, int x1, int x2, int y, int color) {
    Lines.hLineOf(this.pose, x1, x2, y, color);
  }

  public void vLine(int x, int y1, int y2, int color) {
    Lines.vLineOf(this.pose, x, y1, y2, color);
  }

  public void vLine(RenderType renderType, int x, int y1, int y2, int color) {
    Lines.vLineOf(this.pose, x, y1, y2, color);
  }

  public void fill(int x1, int y1, int x2, int y2, int color) {
    GuiComponent.fill(this.pose, x1, y1, x2, y2, color);
  }

  public void fill(int x1, int y1, int x2, int y2, int z, int color) {
    /^? if <1.19.4 {^//^Lines.fillWithZ(this.pose, x1, y1, x2, y2, z, color);^//^?} else {^/GuiComponent.fill(this.pose, x1, y1, x2, y2, z, color);/^?}^/
  }

  public void fill(RenderType renderType, int x1, int y1, int x2, int y2, int color) {
    this.fill(x1, y1, x2, y2, color);
  }

  public void fill(RenderType renderType, int x1, int y1, int x2, int y2, int z, int color) {
    this.fill(x1, y1, x2, y2, z, color);
  }

  public void fillGradient(int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
    Lines.fillGradientOf(this.pose, x1, y1, x2, y2, colorFrom, colorTo);
  }

  public void fillGradient(int x1, int y1, int x2, int y2, int z, int colorFrom, int colorTo) {
    Lines.fillGradientOf(this.pose, x1, y1, x2, y2, colorFrom, colorTo, z);
  }

  public void fillGradient(RenderType renderType, int x1, int y1, int x2, int y2, int z, int colorFrom, int colorTo) {
    Lines.fillGradientOf(this.pose, x1, y1, x2, y2, colorFrom, colorTo, z);
  }

  public void drawCenteredString(Font font, String text, int x, int y, int color) {
    GuiComponent.drawCenteredString(this.pose, font, text, x, y, color);
  }

  public void drawCenteredString(Font font, Component text, int x, int y, int color) {
    GuiComponent.drawCenteredString(this.pose, font, text, x, y, color);
  }

  public void drawCenteredString(Font font, FormattedCharSequence text, int x, int y, int color) {
    //? if <1.17 {
    /^font.drawShadow(this.pose, text, (float) (x - font.width(text) / 2), (float) y, color);
    ^///?} else
    GuiComponent.drawCenteredString(this.pose, font, text, x, y, color);
  }

  public int drawString(Font font, @Nullable String text, int x, int y, int color) {
    return this.drawString(font, text, x, y, color, true);
  }

  public int drawString(Font font, @Nullable String text, int x, int y, int color, boolean dropShadow) {
    if (text == null) {
      return 0;
    }
    return dropShadow ? font.drawShadow(this.pose, text, (float) x, (float) y, color) : font.draw(this.pose, text, (float) x, (float) y, color);
  }

  public int drawString(Font font, FormattedCharSequence text, int x, int y, int color) {
    return this.drawString(font, text, x, y, color, true);
  }

  public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow) {
    return dropShadow ? font.drawShadow(this.pose, text, (float) x, (float) y, color) : font.draw(this.pose, text, (float) x, (float) y, color);
  }

  public int drawString(Font font, Component text, int x, int y, int color) {
    return this.drawString(font, text, x, y, color, true);
  }

  public int drawString(Font font, Component text, int x, int y, int color, boolean dropShadow) {
    return dropShadow ? font.drawShadow(this.pose, text, (float) x, (float) y, color) : font.draw(this.pose, text, (float) x, (float) y, color);
  }

  public void drawWordWrap(Font font, FormattedText text, int x, int y, int lineWidth, int color) {
    for (FormattedCharSequence line : font.split(text, lineWidth)) {
      this.drawString(font, line, x, y, color, false);
      y += 9;
    }
  }

  private void bindTexture(ResourceLocation texture) {
    RenderSystem.setShaderTexture(0, texture);
  }

  public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
    this.bindTexture(texture);
    Lines.INSTANCE.blit(this.pose, x, y, u, v, width, height);
  }

  public void blit(ResourceLocation texture, int x, int y, int blitZ, float u, float v, int width, int height, int texWidth, int texHeight) {
    this.bindTexture(texture);
    GuiComponent.blit(this.pose, x, y, blitZ, u, v, width, height, texWidth, texHeight);
  }

  public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int texWidth, int texHeight) {
    this.bindTexture(texture);
    GuiComponent.blit(this.pose, x, y, width, height, u, v, regionWidth, regionHeight, texWidth, texHeight);
  }

  public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int texWidth, int texHeight) {
    this.bindTexture(texture);
    GuiComponent.blit(this.pose, x, y, u, v, width, height, texWidth, texHeight);
  }

  public void blit(int x, int y, int blitZ, int width, int height, TextureAtlasSprite sprite) {
    this.bindTexture(sprite.atlasLocation());
    GuiComponent.blit(this.pose, x, y, blitZ, width, height, sprite);
  }

  public void blit(int x, int y, int blitZ, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha) {
    this.bindTexture(sprite.atlasLocation());
    /^? if <1.19.4 {^//^Lines.blitWithColor(this.pose, x, y, blitZ, width, height, sprite, red, green, blue, alpha);^//^?} else {^/GuiComponent.blit(this.pose, x, y, blitZ, width, height, sprite, red, green, blue, alpha);/^?}^/
  }

  public void renderOutline(int x, int y, int width, int height, int color) {
    /^? if <1.19.4 {^//^Lines.renderOutlineOf(this.pose, x, y, width, height, color);^//^?} else {^/GuiComponent.renderOutline(this.pose, x, y, width, height, color);/^?}^/
  }

  public void renderItem(ItemStack stack, int x, int y) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderAndDecorateItem(stack, x, y));^//^?} else {^/this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y);/^?}^/
  }

  public void renderItem(ItemStack stack, int x, int y, int seed) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderAndDecorateItem(stack, x, y, seed));^//^?} else {^/this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y, seed);/^?}^/
  }

  public void renderItem(ItemStack stack, int x, int y, int seed, int z) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderAndDecorateItem(stack, x, y, seed, z));^//^?} else {^/this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y, seed, z);/^?}^/
  }

  public void renderFakeItem(ItemStack stack, int x, int y) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderAndDecorateFakeItem(stack, x, y));^//^?} else {^/this.minecraft.getItemRenderer().renderAndDecorateFakeItem(this.pose, stack, x, y);/^?}^/
  }

  public void renderItem(LivingEntity entity, ItemStack stack, int x, int y, int seed) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderAndDecorateItem(entity, stack, x, y, seed));^//^?} else {^/this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, entity, stack, x, y, seed);/^?}^/
  }

  public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderGuiItemDecorations(font, stack, x, y));^//^?} else {^/this.minecraft.getItemRenderer().renderGuiItemDecorations(this.pose, font, stack, x, y);/^?}^/
    // the text disables it, and then what is drawn later covers the item
    RenderSystem.enableDepthTest();
  }

  public void renderItemDecorations(Font font, ItemStack stack, int x, int y, @Nullable String text) {
    /^? if <1.19.4 {^//^renderItemWithPose(() -> this.minecraft.getItemRenderer().renderGuiItemDecorations(font, stack, x, y, text));^//^?} else {^/this.minecraft.getItemRenderer().renderGuiItemDecorations(this.pose, font, stack, x, y, text);/^?}^/
    // the text disables it, and then what is drawn later covers the item
    RenderSystem.enableDepthTest();
  }

  //? if <1.17 {
  /^private void renderItemWithPose(Runnable renderer) {
    OldRender.withPose(this.pose, renderer);
  }
  ^///?} elif <1.19.4 {
  /^private void renderItemWithPose(Runnable renderer) {
    PoseStack modelView = RenderSystem.getModelViewStack();
    modelView.pushPose();
    modelView.mulPoseMatrix(this.pose.last().pose());
    RenderSystem.applyModelViewMatrix();
    renderer.run();
    modelView.popPose();
    RenderSystem.applyModelViewMatrix();
  }
  ^///?}

  /^* Gets the screen that receives the tooltips, which in this version always needs one ^/
  private Screen getTooltipScreen() {
    Screen screen = this.minecraft.screen;
    if (screen != null) {
      return screen;
    }
    int width = this.guiWidth();
    int height = this.guiHeight();
    Screen fallback = tooltipScreen;
    if (fallback == null || tooltipScreenWidth != width || tooltipScreenHeight != height) {
      fallback = new Screen(Component.empty()) {};
      fallback.init(this.minecraft, width, height);
      tooltipScreen = fallback;
      tooltipScreenWidth = width;
      tooltipScreenHeight = height;
    }
    return fallback;
  }

  public void renderTooltip(Font font, ItemStack stack, int x, int y) {
    List<Component> lines = stack.getTooltipLines(this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    this.renderTooltip(font, lines, /^? if <1.17 {^//^Optional.empty()^//^?} else {^/stack.getTooltipImage()/^?}^/, x, y);
  }

  public void renderTooltip(Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y) {
    List<ClientTooltipComponent> components = lines.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).collect(Collectors.toList());
    //? if >=1.17
    image.ifPresent(tooltip -> components.add(1, ClientTooltipComponent.create(tooltip)));
    this.renderTooltipInternal(font, components, x, y, /^? if <1.19.3 {^//^null^//^?} else {^/net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE/^?}^/);
  }

  public void renderTooltip(Font font, Component text, int x, int y) {
    this.renderTooltip(font, List.of(text.getVisualOrderText()), x, y);
  }

  public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) {
    this.renderTooltip(font, Lists.transform(lines, Component::getVisualOrderText), x, y);
  }

  public void renderTooltip(Font font, List<? extends FormattedCharSequence> lines, int x, int y) {
    this.renderTooltipInternal(font, lines.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), x, y, /^? if <1.19.3 {^//^null^//^?} else {^/net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE/^?}^/);
  }

  public void renderTooltip(Font font, List<FormattedCharSequence> lines, /^? if <1.19.3 {^//^slimeknights.mantle.compat.client.ClientTooltipPositioner^//^?} else {^/net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner/^?}^/ positioner, int x, int y) {
    this.renderTooltipInternal(font, lines.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), x, y, positioner);
  }

  public void renderTooltipInternal(Font font, List<ClientTooltipComponent> components, int x, int y, /^? if <1.19.3 {^//^slimeknights.mantle.compat.client.ClientTooltipPositioner^//^?} else {^/net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner/^?}^/ positioner) {
    if (!components.isEmpty()) {
      //? if <1.19.3 {
      /^Screen screen = this.getTooltipScreen();
      if (positioner == null) {
        this.renderTooltipIn(screen, components, x, y);
        return;
      }
      int width = 0;
      int height = components.size() == 1 ? -2 : 0;
      for (ClientTooltipComponent component : components) {
        width = Math.max(width, component.getWidth(font));
        height += component.getHeight();
      }
      Vector2i position = positioner.positionTooltip(screen, x, y, width, height);
      // the screen moves it 12 pixels from the mouse, and more when it does not fit, which a large size prevents
      int screenWidth = screen.width;
      int screenHeight = screen.height;
      screen.width = Short.MAX_VALUE;
      screen.height = Short.MAX_VALUE;
      try {
        this.renderTooltipIn(screen, components, position.x - 12, position.y + 12);
      } finally {
        screen.width = screenWidth;
        screen.height = screenHeight;
      }
      ^///?} else
      this.getTooltipScreen().renderTooltipInternal(this.pose, components, x, y, positioner);
    }
  }

  //? if <1.17 {
  /^private void renderTooltipIn(Screen screen, List<ClientTooltipComponent> components, int x, int y) {
    screen.renderTooltip(this.pose, components.stream().map(ClientTooltipComponent::text).collect(Collectors.toList()), x, y);
  }
  ^///?} elif <1.19.3 {
  /^private void renderTooltipIn(Screen screen, List<ClientTooltipComponent> components, int x, int y) {
    screen.renderTooltipInternal(this.pose, components, x, y);
  }
  ^///?}

  /^* The lines and gradients of GuiComponent are only for its subclasses ^/
  private static class Lines extends GuiComponent {
    private static final Lines INSTANCE = new Lines();

    static void hLineOf(PoseStack pose, int x1, int x2, int y, int color) {
      INSTANCE.hLine(pose, x1, x2, y, color);
    }

    static void vLineOf(PoseStack pose, int x, int y1, int y2, int color) {
      INSTANCE.vLine(pose, x, y1, y2, color);
    }

    static void fillGradientOf(PoseStack pose, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
      INSTANCE.fillGradient(pose, x1, y1, x2, y2, colorFrom, colorTo);
    }

    static void fillGradientOf(PoseStack pose, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int z) {
      //? if <1.17 {
      /^int offset = INSTANCE.getBlitOffset();
      INSTANCE.setBlitOffset(z);
      INSTANCE.fillGradient(pose, x1, y1, x2, y2, colorFrom, colorTo);
      INSTANCE.setBlitOffset(offset);
      ^///?} else
      fillGradient(pose, x1, y1, x2, y2, colorFrom, colorTo, z);
    }

    /^? if <1.19.4 {^//^static void fillWithZ(PoseStack pose, int x1, int y1, int x2, int y2, int z, int color) {
      Matrix4f matrix = pose.last().pose();
      if (x1 < x2) {
        int swap = x1;
        x1 = x2;
        x2 = swap;
      }
      if (y1 < y2) {
        int swap = y1;
        y1 = y2;
        y2 = swap;
      }
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      BufferBuilder buffer = Tesselator.getInstance().getBuilder();
      RenderSystem.enableBlend();
      RenderSystem.disableTexture();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.vertex(matrix, x1, y2, z).color(r, g, b, a).endVertex();
      buffer.vertex(matrix, x2, y2, z).color(r, g, b, a).endVertex();
      buffer.vertex(matrix, x2, y1, z).color(r, g, b, a).endVertex();
      buffer.vertex(matrix, x1, y1, z).color(r, g, b, a).endVertex();
      BufferUploader.drawWithShader(buffer.end());
      RenderSystem.enableTexture();
      RenderSystem.disableBlend();
    }

    static void blitWithColor(PoseStack pose, int x, int y, int blitZ, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha) {
      RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
      RenderSystem.enableBlend();
      BufferBuilder buffer = Tesselator.getInstance().getBuilder();
      buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
      Matrix4f matrix = pose.last().pose();
      float u0 = sprite.getU0();
      float u1 = sprite.getU1();
      float v0 = sprite.getV0();
      float v1 = sprite.getV1();
      buffer.vertex(matrix, x, y, blitZ).color(red, green, blue, alpha).uv(u0, v0).endVertex();
      buffer.vertex(matrix, x, y + height, blitZ).color(red, green, blue, alpha).uv(u0, v1).endVertex();
      buffer.vertex(matrix, x + width, y + height, blitZ).color(red, green, blue, alpha).uv(u1, v1).endVertex();
      buffer.vertex(matrix, x + width, y, blitZ).color(red, green, blue, alpha).uv(u1, v0).endVertex();
      BufferUploader.drawWithShader(buffer.end());
      RenderSystem.disableBlend();
    }

    static void renderOutlineOf(PoseStack pose, int x, int y, int width, int height, int color) {
      GuiComponent.fill(pose, x, y, x + width, y + 1, color);
      GuiComponent.fill(pose, x, y + height - 1, x + width, y + height, color);
      GuiComponent.fill(pose, x, y + 1, x + 1, y + height - 1, color);
      GuiComponent.fill(pose, x + width - 1, y + 1, x + width, y + height - 1, color);
    }^/
    /^?}^/
  }
}
*///?}
