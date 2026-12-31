package slimeknights.mantle.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slot that only accepts the items its container accepts */
public class SmartContainerSlot extends Slot {
  public SmartContainerSlot(Container container, int index, int xPosition, int yPosition) {
    super(container, index, xPosition, yPosition/*? if >=26.4 {*//*, Slot.Section.CONTAINER*//*?}*/);
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    return container.canPlaceItem(getContainerSlot(), stack);
  }
}
