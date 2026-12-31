package slimeknights.mantle.compat.block;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;

// The game made block entities without their position and state, which ours need. The mixins of the package put them here meanwhile
public final class BlockEntityCreation {
  private BlockEntityCreation() {}

  private record Place(BlockPos pos, BlockState state) {}

  private static final ThreadLocal<Place> PLACE = new ThreadLocal<>();

  // Runs something that makes a block entity for the given place
  public static <T> T at(BlockPos pos, BlockState state, Supplier<T> action) {
    Place previous = PLACE.get();
    PLACE.set(new Place(pos.immutable(), state));
    try {
      return action.get();
    } finally {
      PLACE.set(previous);
    }
  }

  // If true, the position and the state are those of the world
  public static boolean hasPlace() {
    return PLACE.get() != null;
  }

  @Nullable
  public static BlockEntity create(BiFunction<BlockPos, BlockState, BlockEntity> factory, BlockState fallback) {
    Place place = PLACE.get();
    return place == null ? factory.apply(BlockPos.ZERO, fallback) : factory.apply(place.pos, place.state);
  }

  // Factory for the block entity types of the game
  public static <T extends BlockEntity> Supplier<T> supplier(BlockEntitySupplier<? extends T> factory, Set<Block> blocks) {
    return () -> {
      Place place = PLACE.get();
      return place == null
        ? factory.create(BlockPos.ZERO, blocks.stream().findFirst().orElse(Blocks.AIR).defaultBlockState())
        : factory.create(place.pos, place.state);
    };
  }
}
*///?}
