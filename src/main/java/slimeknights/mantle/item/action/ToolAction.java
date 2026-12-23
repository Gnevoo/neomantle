package slimeknights.mantle.item.action;

import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Something a tool is able to do besides mining, such as stripping logs. Each name has a single instance, so they compare by identity.
 * @see ToolActions
 */
public final class ToolAction {
  private static final Map<String,ToolAction> ACTIONS = new ConcurrentHashMap<>();

  private final String name;

  private ToolAction(String name) {
    this.name = name;
  }

  /** Gets the action with the given name, creating it if needed */
  public static ToolAction get(String name) {
    return ACTIONS.computeIfAbsent(name, ToolAction::new);
  }

  /** Gets all actions created so far */
  public static Collection<ToolAction> getAll() {
    return Collections.unmodifiableCollection(ACTIONS.values());
  }

  /** Checks if the stack is able to perform this action */
  public boolean canPerform(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    if (stack.getItem() instanceof ToolActionItem item) {
      return item.canPerformAction(stack, this);
    }
    return ToolActions.isDefault(stack.getItem(), this);
  }

  public String name() {
    return name;
  }

  @Override
  public String toString() {
    return "ToolAction[" + name + ']';
  }
}
