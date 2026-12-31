package slimeknights.mantle.recipe.container;

//? if <1.21 {
/*import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/^* Read only input of a recipe. Has the methods of the vanilla interface with this name, which newer versions use instead of this one ^/
public interface RecipeInput extends Container {
  /^* Number of slots ^/
  int size();

  @Override
  default int getContainerSize() {
    return size();
  }

  @Override
  default boolean isEmpty() {
    for (int i = 0; i < size(); i++) {
      if (!getItem(i).isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  default ItemStack removeItem(int slot, int amount) {
    return ItemStack.EMPTY;
  }

  @Override
  default ItemStack removeItemNoUpdate(int slot) {
    return ItemStack.EMPTY;
  }

  @Override
  default void setItem(int slot, ItemStack stack) {}

  @Override
  default void setChanged() {}

  @Override
  default boolean stillValid(Player player) {
    return true;
  }

  @Override
  default void clearContent() {}
}
*///?}
