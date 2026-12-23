package slimeknights.mantle.item.action;

import net.minecraft.world.item.ItemStack;

/** Item that decides which actions it is able to perform. Other items use the defaults for their class. */
public interface ToolActionItem {
  /** Checks if the stack is able to perform the action, use {@link ToolAction#canPerform(ItemStack)} to query it */
  boolean canPerformAction(ItemStack stack, ToolAction action);
}
