package slimeknights.mantle.compat.client;

//? if <1.20 {
/*import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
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
    GuiComponent.enableScissor(x1, y1, x2, y2);
  }

  public void disableScissor() {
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
    GuiComponent.fill(this.pose, x1, y1, x2, y2, z, color);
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
    GuiComponent.blit(this.pose, x, y, u, v, width, height);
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
    GuiComponent.blit(this.pose, x, y, blitZ, width, height, sprite, red, green, blue, alpha);
  }

  public void renderOutline(int x, int y, int width, int height, int color) {
    GuiComponent.renderOutline(this.pose, x, y, width, height, color);
  }

  public void renderItem(ItemStack stack, int x, int y) {
    this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y);
  }

  public void renderItem(ItemStack stack, int x, int y, int seed) {
    this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y, seed);
  }

  public void renderItem(ItemStack stack, int x, int y, int seed, int z) {
    this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, stack, x, y, seed, z);
  }

  public void renderFakeItem(ItemStack stack, int x, int y) {
    this.minecraft.getItemRenderer().renderAndDecorateFakeItem(this.pose, stack, x, y);
  }

  public void renderItem(LivingEntity entity, ItemStack stack, int x, int y, int seed) {
    this.minecraft.getItemRenderer().renderAndDecorateItem(this.pose, entity, stack, x, y, seed);
  }

  public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
    this.minecraft.getItemRenderer().renderGuiItemDecorations(this.pose, font, stack, x, y);
  }

  public void renderItemDecorations(Font font, ItemStack stack, int x, int y, @Nullable String text) {
    this.minecraft.getItemRenderer().renderGuiItemDecorations(this.pose, font, stack, x, y, text);
  }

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
    this.renderTooltip(font, lines, stack.getTooltipImage(), x, y);
  }

  public void renderTooltip(Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y) {
    List<ClientTooltipComponent> components = lines.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).collect(Collectors.toList());
    image.ifPresent(tooltip -> components.add(1, ClientTooltipComponent.create(tooltip)));
    this.renderTooltipInternal(font, components, x, y, DefaultTooltipPositioner.INSTANCE);
  }

  public void renderTooltip(Font font, Component text, int x, int y) {
    this.renderTooltip(font, List.of(text.getVisualOrderText()), x, y);
  }

  public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) {
    this.renderTooltip(font, Lists.transform(lines, Component::getVisualOrderText), x, y);
  }

  public void renderTooltip(Font font, List<? extends FormattedCharSequence> lines, int x, int y) {
    this.renderTooltipInternal(font, lines.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), x, y, DefaultTooltipPositioner.INSTANCE);
  }

  public void renderTooltip(Font font, List<FormattedCharSequence> lines, ClientTooltipPositioner positioner, int x, int y) {
    this.renderTooltipInternal(font, lines.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), x, y, positioner);
  }

  public void renderTooltipInternal(Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner) {
    if (!components.isEmpty()) {
      this.getTooltipScreen().renderTooltipInternal(this.pose, components, x, y, positioner);
    }
  }

  /^* The lines and gradients of GuiComponent are only for its subclasses ^/
  private static class Lines extends GuiComponent {
    static void hLineOf(PoseStack pose, int x1, int x2, int y, int color) {
      hLine(pose, x1, x2, y, color);
    }

    static void vLineOf(PoseStack pose, int x, int y1, int y2, int color) {
      vLine(pose, x, y1, y2, color);
    }

    static void fillGradientOf(PoseStack pose, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
      fillGradient(pose, x1, y1, x2, y2, colorFrom, colorTo);
    }

    static void fillGradientOf(PoseStack pose, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int z) {
      fillGradient(pose, x1, y1, x2, y2, colorFrom, colorTo, z);
    }
  }
}
*///?}
