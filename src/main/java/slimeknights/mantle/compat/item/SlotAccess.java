package slimeknights.mantle.compat.item;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// Place where a stack is, as the class that the game has since 1.17
public interface SlotAccess {
  ItemStack get();

  boolean set(ItemStack stack);

  // The stack that the player holds with the mouse
  static SlotAccess carried(Player player) {
    return new SlotAccess() {
      @Override
      public ItemStack get() {
        return player.inventory.getCarried();
      }

      @Override
      public boolean set(ItemStack stack) {
        player.inventory.setCarried(stack);
        return true;
      }
    };
  }
}
*///?}
