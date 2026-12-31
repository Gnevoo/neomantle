package slimeknights.mantle.util;

//? if >=1.21.2 {
/*import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/^* Creates what were results with a stack before Minecraft 1.21.2 ^/
public final class InteractionResults {
  private InteractionResults() {}

  /^* Sets the stack that the hand will hold ^/
  public static InteractionResult of(InteractionResult result, ItemStack stack) {
    return result instanceof InteractionResult.Success success ? success.heldItemTransformedTo(stack) : result;
  }

  public static InteractionResult success(ItemStack stack) {
    return InteractionResult.SUCCESS.heldItemTransformedTo(stack);
  }

  public static InteractionResult consume(ItemStack stack) {
    return InteractionResult.CONSUME.heldItemTransformedTo(stack);
  }

  public static InteractionResult pass(ItemStack stack) {
    return InteractionResult.PASS;
  }

  public static InteractionResult fail(ItemStack stack) {
    return InteractionResult.FAIL;
  }

  /^* Swings the arm only in the client that used the item ^/
  public static InteractionResult sidedSuccess(ItemStack stack, boolean client) {
    return client ? success(stack) : consume(stack);
  }

  /^* Swings the arm only in the client that used the item ^/
  public static InteractionResult sidedSuccess(boolean client) {
    return client ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
  }
}
*///?}
