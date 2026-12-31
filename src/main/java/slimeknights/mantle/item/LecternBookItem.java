package slimeknights.mantle.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Book item that can be placed on lecterns
 */
public abstract class LecternBookItem extends TooltipItem implements ILecternBookItem {
  public LecternBookItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState state = level.getBlockState(pos);
    if (state.is(Blocks.LECTERN)) {
      if (LecternBlock.tryPlaceBook(/*? if >=1.17 {*/context.getPlayer(), /*?}*/level, pos, state, context.getItemInHand())) {
        return InteractionResult.sidedSuccess(level.isClientSide);
      }
    }
    return InteractionResult.PASS;
  }

  /** Opens the screen of a lectern with one of our books, instead of the vanilla one */
  public static InteractionResult interactWithBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
    // client side has no access to the book, so just skip
    if (!world.isClientSide() && !player.isSpectator() && !player.isShiftKeyDown()) {
      BlockPos pos = hit.getBlockPos();
      if (world.getBlockState(pos).is(Blocks.LECTERN) && world.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
        ItemStack stack = lectern.getBook();
        if (stack.getItem() instanceof ILecternBookItem book && book.openLecternScreen(world, pos, player, stack)) {
          return /*? if >=1.21.2 {*//*InteractionResult.SUCCESS_SERVER*//*?} else {*/InteractionResult.SUCCESS/*?}*/;
        }
      }
    }
    return InteractionResult.PASS;
  }
}
