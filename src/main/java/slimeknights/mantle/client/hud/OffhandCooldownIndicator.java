package slimeknights.mantle.client.hud;

//? if <1.21.5
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.GameType;
import slimeknights.mantle.util.OffhandCooldownTracker;

/** Shows the attack cooldown of the offhand, see {@link OffhandCooldownTracker} */
public final class OffhandCooldownIndicator {
  private OffhandCooldownIndicator() {}

  /** Vanilla attack indicator sprites */
  //? if >=1.20.2 {
  private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background");
  private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_PROGRESS = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");
  private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/hotbar_attack_indicator_background");
  private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_PROGRESS = ResourceLocation.withDefaultNamespace("hud/hotbar_attack_indicator_progress");
  //?} else {
  /*private static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
  *///?}

  /** Draws the cooldown next to the crosshair or the hotbar, based on the vanilla attack indicator setting */
  public static void render(GuiGraphics graphics) {
    Minecraft minecraft = Minecraft.getInstance();
    Options settings = minecraft.options;
    if (settings.hideGui || minecraft.player == null || minecraft.gameMode == null || minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
      return;
    }
    float cooldown = OffhandCooldownTracker.getCooldown(minecraft.player);
    if (cooldown >= 1.0f) {
      return;
    }
    switch (/*? if <1.19 {*//*settings.attackIndicator*//*?} else {*/settings.attackIndicator().get()/*?}*/) {
      case CROSSHAIR -> renderCrosshair(graphics, minecraft, cooldown);
      case HOTBAR -> renderHotbar(graphics, minecraft, cooldown);
    }
  }

  private static void renderCrosshair(GuiGraphics graphics, Minecraft minecraft, float cooldown) {
    // the crosshair is not visible in these cases
    if (!minecraft.options.getCameraType().isFirstPerson() || /*? if >=1.20.2 {*/minecraft.getDebugOverlay().showDebugScreen()/*?} else {*//*minecraft.options.renderDebug*//*?}*/ && !minecraft.player.isReducedDebugInfo() && !/*? if <1.19 {*//*minecraft.options.reducedDebugInfo*//*?} else {*/minecraft.options.reducedDebugInfo().get()/*?}*/) {
      return;
    }
    int scaledHeight = graphics.guiHeight();
    // integer division makes this a pain to line up, there might be a simpler version of this formula but I cannot think of one
    int y = (scaledHeight / 2) - 14 + (2 * (scaledHeight % 2));
    int x = graphics.guiWidth() / 2 - 8;
    int width = (int)(cooldown * 17.0F);
    //? if >=1.21.5 {
    /*GuiGraphics gui = graphics;
    gui.blitSprite(net.minecraft.client.renderer.RenderType::crosshair, CROSSHAIR_ATTACK_INDICATOR_BACKGROUND, x, y, 16, 4);
    if (width > 0) {
      gui.blitSprite(net.minecraft.client.renderer.RenderType::crosshair, CROSSHAIR_ATTACK_INDICATOR_PROGRESS, 16, 4, 0, 0, x, y, width, 4);
    }
    *///?} else {
    RenderSystem.enableBlend();
    RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    //? if >=1.20.2 {
    graphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_BACKGROUND, x, y, 16, 4);
    if (width > 0) {
      graphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_PROGRESS, 16, 4, 0, 0, x, y, width, 4);
    }
    //?} else {
    /*graphics.blit(GUI_ICONS_LOCATION, x, y, 36, 94, 16, 4);
    if (width > 0) {
      graphics.blit(GUI_ICONS_LOCATION, x, y, 52, 94, width, 4);
    }
    *///?}
    RenderSystem.defaultBlendFunc();
    RenderSystem.disableBlend();
    //?}
  }

  private static void renderHotbar(GuiGraphics graphics, Minecraft minecraft, float cooldown) {
    if (minecraft.getCameraEntity() != minecraft.player) {
      return;
    }
    int centerWidth = graphics.guiWidth() / 2;
    int y = graphics.guiHeight() - 20;
    // opposite of the vanilla hand location, extra bit to offset past the offhand slot
    int x = minecraft.player.getMainArm() == HumanoidArm.RIGHT ? centerWidth - 91 - 22 - 32 : centerWidth + 91 + 6 + 32;
    // progress grows from the bottom
    int height = (int)(cooldown * 19.0F);
    //? if >=1.20.2 {
    graphics.blitSprite(HOTBAR_ATTACK_INDICATOR_BACKGROUND, x, y, 18, 18);
    if (height > 0) {
      graphics.blitSprite(HOTBAR_ATTACK_INDICATOR_PROGRESS, 18, 18, 0, 18 - height, x, y + 18 - height, 18, height);
    }
    //?} else {
    /*graphics.blit(GUI_ICONS_LOCATION, x, y, 0, 94, 18, 18);
    if (height > 0) {
      graphics.blit(GUI_ICONS_LOCATION, x, y + 18 - height, 18, 112 - height, 18, height);
    }
    *///?}
  }
}
