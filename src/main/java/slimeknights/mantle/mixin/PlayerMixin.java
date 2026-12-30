package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if <1.21.2
import net.minecraft.world.item.SwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.mantle.event.CriticalHitCallback;
import slimeknights.mantle.item.action.ToolActions;

/** Fires {@link CriticalHitCallback} and lets any tool with {@link ToolActions#SWORD_SWEEP} sweep */
@Mixin(Player.class)
//? if >=1.20.5 {
abstract class PlayerMixin {
//?} else {
/*abstract class PlayerMixin implements slimeknights.mantle.util.OffhandCooldownHolder {
  @Unique
  private slimeknights.mantle.util.OffhandCooldownTracker mantle$offhandCooldown;

  @Override
  public slimeknights.mantle.util.OffhandCooldownTracker mantle$getOffhandCooldown() {
    if (this.mantle$offhandCooldown == null) {
      this.mantle$offhandCooldown = new slimeknights.mantle.util.OffhandCooldownTracker((Player)(Object)this);
    }
    return this.mantle$offhandCooldown;
  }
*///?}
  @Unique
  private static final float VANILLA_MULTIPLIER = 1.5f;

  //? if >=1.21 {
  /** Index 9 is the local with whether the attack is critical */
  @ModifyVariable(method = "attack", at = @At("STORE"), index = 9)
  //?} else {
  /*/^* Index 8 is the local with whether the attack is critical ^/
  @ModifyVariable(method = "attack", at = @At("STORE"), index = 8)
  *///?}
  private boolean mantle$isCritical(boolean critical, @Local(argsOnly = true) Entity target, @Share("multiplier") LocalFloatRef multiplier) {
    multiplier.set(CriticalHitCallback.EVENT.invoker().getMultiplier((Player)(Object)this, target, critical ? VANILLA_MULTIPLIER : 1));
    return multiplier.get() > 1;
  }

  @ModifyExpressionValue(method = "attack", at = @At(value = "CONSTANT", args = "floatValue=1.5F"))
  private float mantle$criticalMultiplier(float original, @Share("multiplier") LocalFloatRef multiplier) {
    return multiplier.get();
  }

  //? if >=1.21.2 {
  /*@WrapOperation(method = /^? if >=1.21.11 {^//^"isSweepAttack"^//^?} else {^/"attack"/^?}^/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
  private boolean mantle$canSweep(net.minecraft.world.item.ItemStack stack, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag, Operation<Boolean> original) {
    return ToolActions.SWORD_SWEEP.canPerform(stack);
  }
  *///?} else {
  @WrapOperation(method = "attack", constant = @Constant(classValue = SwordItem.class))
  private boolean mantle$canSweep(Object item, Operation<Boolean> original) {
    return ToolActions.SWORD_SWEEP.canPerform(((LivingEntity)(Object)this).getItemInHand(InteractionHand.MAIN_HAND));
  }
  //?}
}
