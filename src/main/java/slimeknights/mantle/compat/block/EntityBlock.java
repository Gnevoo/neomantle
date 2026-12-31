package slimeknights.mantle.compat.block;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

// Block with a block entity, with the methods that the game has since 1.17. TickingBlockEntity calls the ticker
public interface EntityBlock extends net.minecraft.world.level. block.EntityBlock {
  @Nullable
  BlockEntity newBlockEntity(BlockPos pos, BlockState state);

  @Nullable
  default <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
    return null;
  }

  @Nullable
  @Override
  default BlockEntity newBlockEntity(BlockGetter level) {
    return BlockEntityCreation.create(this::newBlockEntity, ((Block)this).defaultBlockState());
  }
}
*///?}
