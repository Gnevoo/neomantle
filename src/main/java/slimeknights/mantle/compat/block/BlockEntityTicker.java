package slimeknights.mantle.compat.block;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// What a block entity does each tick, as the class that the game has since 1.17
@FunctionalInterface
public interface BlockEntityTicker<T extends BlockEntity> {
  void tick(Level level, BlockPos pos, BlockState state, T blockEntity);
}
*///?}
