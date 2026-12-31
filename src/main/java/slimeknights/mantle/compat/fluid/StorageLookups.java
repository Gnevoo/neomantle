package slimeknights.mantle.compat.fluid;

//? if <1.19 {
/*import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

// Finds the fluids and items that blocks store. Before 1.19, asking for them in the client throws an exception for blocks without them
public class StorageLookups {
  private StorageLookups() {}

  @Nullable
  public static <A, C> A find(BlockApiLookup<A, C> lookup, Level level, BlockPos pos, @Nullable C context) {
    return find(lookup, level, pos, null, null, context);
  }

  @Nullable
  public static <A, C> A find(BlockApiLookup<A, C> lookup, Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, @Nullable C context) {
    if (!level.isClientSide()) {
      return lookup.find(level, pos, state, blockEntity, context);
    }
    if (state == null) {
      state = level.getBlockState(pos);
    }
    BlockApiLookup.BlockApiProvider<A, C> provider = lookup.getProvider(state.getBlock());
    if (provider == null) {
      return null;
    }
    return provider.find(level, pos, state, blockEntity == null ? level.getBlockEntity(pos) : blockEntity, context);
  }
}
*///?}
