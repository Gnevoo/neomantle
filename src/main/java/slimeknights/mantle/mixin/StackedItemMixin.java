package slimeknights.mantle.mixin;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.compat.item.ClickAction;
import slimeknights.mantle.compat.item.SlotAccess;
import slimeknights.mantle.compat.item.StackedItem;
import java.util.List;

// Asks our items first when a stack is clicked with another
@Mixin(AbstractContainerMenu.class)
abstract class StackedItemMixin {
  @Shadow
  @Final
  public List<Slot> slots;
  @Shadow
  private int quickcraftStatus;

  @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
  private void mantle$clickStack(int index, int button, ClickType type, Player player, CallbackInfoReturnable<ItemStack> cir) {
    if (type != ClickType.PICKUP || this.quickcraftStatus != 0 || button < 0 || button > 1 || index < 0 || index >= this.slots.size()) {
      return;
    }
    Slot slot = this.slots.get(index);
    ItemStack stack = slot.getItem();
    ItemStack held = player.inventory.getCarried();
    ClickAction action = button == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY;
    if (held.getItem() instanceof StackedItem item && item.overrideStackedOnOther(held, slot, action, player)
      || stack.getItem() instanceof StackedItem other && other.overrideOtherStackedOnMe(stack, held, slot, action, player, SlotAccess.carried(player))) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }
}
*///?}
