package slimeknights.mantle.compat.item;

//? if >=1.19 <1.19.3 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// What an item leaves in the crafting table. The Fabric API of 1.19 and 1.19.1 does not let it depend on the stack
public final class Remainders {
  private Remainders() {}

  private static boolean hasStacks = true;

  public static ItemStack get(ItemStack stack) {
    if (hasStacks) {
      try {
        return stack.getRecipeRemainder();
      } catch (NoSuchMethodError e) {
        hasStacks = false;
      }
    }
    Item item = stack.getItem();
    return item.hasCraftingRemainingItem() ? new ItemStack(item.getCraftingRemainingItem()) : ItemStack.EMPTY;
  }
}
*///?}
