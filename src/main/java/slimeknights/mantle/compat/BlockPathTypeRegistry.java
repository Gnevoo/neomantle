package slimeknights.mantle.compat;

//? if <1.19 {
/*import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Path types of the blocks, which the Fabric API has since 1.19
public final class BlockPathTypeRegistry {
  private static final Map<Block,BlockPathTypes> TYPES = new ConcurrentHashMap<>();

  private BlockPathTypeRegistry() {}

  public static void register(Block block, BlockPathTypes type, @Nullable BlockPathTypes near) {
    TYPES.put(block, type);
  }

  @Nullable
  public static BlockPathTypes get(Block block) {
    return TYPES.get(block);
  }
}
*///?}
