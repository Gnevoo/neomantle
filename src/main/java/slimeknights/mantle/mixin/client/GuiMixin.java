package slimeknights.mantle.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if <1.20
/*import com.mojang.blaze3d.systems.RenderSystem;*/
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.client.hud.ExtraHeartRenderer;

/** Replaces the vanilla hearts with {@link ExtraHeartRenderer} */
@Mixin(Gui.class)
abstract class GuiMixin {
  @Shadow
  private int tickCount;
  //? if <1.20.5 {
  /*@Shadow
  private int screenHeight;
  *///?}

  //? if <1.17 {
  /*@Shadow
  private int screenWidth;
  @Shadow
  private int displayHealth;

  // The game draws the hearts in a loop from the last one, there are none to draw if it starts below 0
  @WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;ceil(F)I", ordinal = 4))
  private int mantle$renderHearts(float hearts, Operation<Integer> original, com.mojang.blaze3d.vertex.PoseStack poseStack, @com.llamalad7.mixinextras.sugar.Local Player player, @com.llamalad7.mixinextras.sugar.Local boolean highlight) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      int health = Mth.ceil(player.getHealth());
      int maxHealth = Mth.ceil(Math.max(player.getMaxHealth(), Math.max(this.displayHealth, health)));
      ExtraHeartRenderer.INSTANCE.render(new GuiGraphics(poseStack), player, this.screenWidth / 2 - 91, this.screenHeight - 39, maxHealth, health, this.displayHealth, Mth.ceil(player.getAbsorptionAmount()), highlight, tickCount);
      mantle$bindIcons();
      return 0;
    }
    return original.call(hearts);
  }
  *///?} elif <1.20 {
  /*@WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHearts(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"))
  private void mantle$renderHearts(Gui gui, com.mojang.blaze3d.vertex.PoseStack poseStack, Player player, int x, int y, int rowHeight, int regenHeart, float maxHealth, int health, int displayHealth, int absorption, boolean highlight, Operation<Void> original) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      ExtraHeartRenderer.INSTANCE.render(new GuiGraphics(poseStack), player, x, y, Mth.ceil(maxHealth), health, displayHealth, absorption, highlight, tickCount);
      mantle$bindIcons();
    } else {
      original.call(gui, poseStack, player, x, y, rowHeight, regenHeart, maxHealth, health, displayHealth, absorption, highlight);
    }
  }
  *///?} else {
  @WrapOperation(method = /*? if >=26.1 {*//*"extractPlayerHealth"*//*?} else {*/"renderPlayerHealth"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;" + /*? if >=26.1 {*//*"extractHearts"*//*?} else {*/"renderHearts"/*?}*/ + "(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"))
  private void mantle$renderHearts(Gui gui, GuiGraphics graphics, Player player, int x, int y, int rowHeight, int regenHeart, float maxHealth, int health, int displayHealth, int absorption, boolean highlight, Operation<Void> original) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      ExtraHeartRenderer.INSTANCE.render(graphics, player, x, y, Mth.ceil(maxHealth), health, displayHealth, absorption, highlight, tickCount);
    } else {
      original.call(gui, graphics, player, x, y, rowHeight, regenHeart, maxHealth, health, displayHealth, absorption, highlight);
    }
  }
  //?}

  //? if <1.20 {
  /*// The game draws the food and the air after the hearts, with the texture that is in use
  @org.spongepowered.asm.mixin.Unique
  private static void mantle$bindIcons() {
    RenderSystem.setShaderTexture(0, net.minecraft.client.gui.GuiComponent.GUI_ICONS_LOCATION);
  }
  *///?}

  //? if >=1.20.5 {
  @WrapOperation(method = /*? if >=26.1 {*//*"extractPlayerHealth"*//*?} else {*/"renderPlayerHealth"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;" + /*? if >=26.1 {*//*"extractArmor"*//*?} else {*/"renderArmor"/*?}*/ + "(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIII)V"))
  private void mantle$moveArmor(GuiGraphics graphics, Player player, int y, int heartRows, int rowHeight, int x, Operation<Void> original) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      // our hearts use at most two rows, the second one for the absorption
      int maxHealth = Mth.ceil(Math.max(player.getMaxHealth(), player.getHealth()));
      heartRows = 2;
      rowHeight = ExtraHeartRenderer.INSTANCE.getExtraHeight(maxHealth, Mth.ceil(player.getAbsorptionAmount()));
    }
    original.call(graphics, player, y, heartRows, rowHeight, x);
  }
  //?} else {
  /*@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", ordinal = 0), index = 17)
  private int mantle$moveArmor(int armorY, @com.llamalad7.mixinextras.sugar.Local Player player) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      int maxHealth = Mth.ceil(Math.max(player.getMaxHealth(), player.getHealth()));
      return (this.screenHeight - 39) - ExtraHeartRenderer.INSTANCE.getExtraHeight(maxHealth, Mth.ceil(player.getAbsorptionAmount())) - 10;
    }
    return armorY;
  }
  *///?}
}
