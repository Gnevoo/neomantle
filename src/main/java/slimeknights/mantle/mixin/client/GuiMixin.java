package slimeknights.mantle.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.20.5 {
/*import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
import slimeknights.mantle.client.hud.ExtraHeartRenderer;

/** Replaces the vanilla hearts with {@link ExtraHeartRenderer} */
@Mixin(Gui.class)
abstract class GuiMixin {
  @Shadow
  private int tickCount;

  @WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHearts(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"))
  private void mantle$renderHearts(Gui gui, GuiGraphics graphics, Player player, int x, int y, int rowHeight, int regenHeart, float maxHealth, int health, int displayHealth, int absorption, boolean highlight, Operation<Void> original) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      ExtraHeartRenderer.INSTANCE.render(graphics, player, x, y, Mth.ceil(maxHealth), health, displayHealth, absorption, highlight, tickCount);
    } else {
      original.call(gui, graphics, player, x, y, rowHeight, regenHeart, maxHealth, health, displayHealth, absorption, highlight);
    }
  }

  //? if >=1.20.5 {
  @WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderArmor(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIII)V"))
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
  /*/^* The armor is drawn in the same method, over the position in this variable ^/
  @ModifyVariable(method = "renderPlayerHealth", at = @At("STORE"), index = 17)
  private int mantle$moveArmor(int armorY, @Local(ordinal = 0) Player player, @Local(index = 12) int y) {
    if (ExtraHeartRenderer.INSTANCE.isEnabled()) {
      int maxHealth = Mth.ceil(Math.max(player.getMaxHealth(), player.getHealth()));
      return y - ExtraHeartRenderer.INSTANCE.getExtraHeight(maxHealth, Mth.ceil(player.getAbsorptionAmount())) - 10;
    }
    return armorY;
  }
  *///?}
}
