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
}
