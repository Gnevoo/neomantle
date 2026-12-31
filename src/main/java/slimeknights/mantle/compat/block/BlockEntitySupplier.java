package slimeknights.mantle.compat.block;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// Makes a block entity in its place, as the class that the game has since 1.17
@FunctionalInterface
public interface BlockEntitySupplier<T extends BlockEntity> {
  T create(BlockPos pos, BlockState state);
}
*///?}
