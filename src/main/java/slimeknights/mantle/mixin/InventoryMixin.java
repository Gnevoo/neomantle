package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.item.Soulbound;

/** Skips soulbound items when a player drops the inventory */
@Mixin(Inventory.class)
abstract class InventoryMixin {
  @Shadow @Final
  public Player player;

  @WrapOperation(method = "dropAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
  private boolean mantle$keepSoulbound(ItemStack stack, Operation<Boolean> original) {
    return original.call(stack) || Soulbound.keepOnDeath(player, stack);
  }

  //? if >=1.21.5 {
  /*@WrapOperation(method = "dropAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityEquipment;dropAll(Lnet/minecraft/world/entity/LivingEntity;)V"))
  private void mantle$keepSoulboundEquipment(net.minecraft.world.entity.EntityEquipment equipment, net.minecraft.world.entity.LivingEntity living, Operation<Void> original) {
    for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.VALUES) {
      ItemStack stack = equipment.get(slot);
      if (!stack.isEmpty() && !Soulbound.keepOnDeath(player, stack)) {
        living.drop(stack, true, /^? if >=26.3 {^//^net.minecraft.util.Prediction.SERVER_ONLY^//^?} else {^/false/^?}^/);
        equipment.set(slot, ItemStack.EMPTY);
      }
    }
  }
  *///?}
}
