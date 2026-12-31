package slimeknights.mantle.compat;

//? if <1.20.5 {
/*import net.minecraft.world.InteractionResult;

// Result of using an item on a block, which vanilla split from InteractionResult in 1.20.5.
public enum ItemInteractionResult {
  SUCCESS(InteractionResult.SUCCESS),
  CONSUME(InteractionResult.CONSUME),
  CONSUME_PARTIAL(/^? if <1.17 {^//^InteractionResult.CONSUME^//^?} else {^/InteractionResult.CONSUME_PARTIAL/^?}^/),
  PASS_TO_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
  SKIP_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
  FAIL(InteractionResult.FAIL);

  private final InteractionResult result;

  ItemInteractionResult(InteractionResult result) {
    this.result = result;
  }

  public static ItemInteractionResult sidedSuccess(boolean isClientSide) {
    return isClientSide ? SUCCESS : CONSUME;
  }

  public boolean consumesAction() {
    return result.consumesAction();
  }

  public InteractionResult result() {
    return result;
  }
}
*///?}
