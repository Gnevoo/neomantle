package slimeknights.mantle.compat.block;

//? if <1.17 {
/*import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// Block entity that runs the ticker of its block, which the game does by itself since 1.17
public interface TickingBlockEntity extends TickableBlockEntity {
  @Override
  default void tick() {
    tickWith((BlockEntity)this);
  }

  @SuppressWarnings("unchecked")
  private static <T extends BlockEntity> void tickWith(T self) {
    Level level = self.getLevel();
    BlockState state = self.getBlockState();
    if (level != null && !self.isRemoved() && state.getBlock() instanceof EntityBlock block) {
      BlockEntityTicker<T> ticker = block.getTicker(level, state, (BlockEntityType<T>)self.getType());
      if (ticker != null) {
        ticker.tick(level, self.getBlockPos(), state, self);
      }
    }
  }
}
*///?}
