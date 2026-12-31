package slimeknights.mantle.compat.item;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Item that does something when clicked with another in an inventory. All items have these methods since 1.17
public interface StackedItem {
  // The item is in the mouse, true if it did something
  default boolean overrideStackedOnOther(ItemStack held, Slot slot, ClickAction action, Player player) {
    return false;
  }

  // The item is in the slot, true if it did something
  default boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack held, Slot slot, ClickAction action, Player player, SlotAccess access) {
    return false;
  }
}
*///?}
