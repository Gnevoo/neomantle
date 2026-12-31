package slimeknights.mantle.compat;

//? if <1.19.3 {
/*import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Path types of the blocks, which the Fabric API has since the last ones of 1.19.2
public final class BlockPathTypeRegistry {
  private static final Map<Block,Provider> TYPES = new ConcurrentHashMap<>();

  private BlockPathTypeRegistry() {}

  // Gets the type of a state, or the one of the places next to it. Null for that of the game
  @FunctionalInterface
  public interface Provider {
    @Nullable
    BlockPathTypes getPathType(BlockState state, boolean neighbor);
  }

  public static void register(Block block, @Nullable BlockPathTypes type, @Nullable BlockPathTypes near) {
    register(block, (state, neighbor) -> neighbor ? near : type);
  }

  public static void register(Block block, Provider type) {
    TYPES.put(block, type);
  }

  @Nullable
  public static BlockPathTypes get(BlockState state, boolean neighbor) {
    Provider type = TYPES.get(state.getBlock());
    return type == null ? null : type.getPathType(state, neighbor);
  }
}
*///?}
