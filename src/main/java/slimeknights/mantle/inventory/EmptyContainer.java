package slimeknights.mantle.inventory;

import net.minecraft.world.SimpleContainer;

/** Container with no slots */
public final class EmptyContainer extends SimpleContainer {
  public static final EmptyContainer INSTANCE = new EmptyContainer();

  private EmptyContainer() {
    super(0);
  }
}
