package slimeknights.mantle.mixin;

//? if <1.19.3 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.compat.BlockPathTypeRegistry;

// Uses the path types of our fluids
@Mixin(WalkNodeEvaluator.class)
abstract class WalkNodeEvaluatorMixin {
  @Inject(method = "getBlockPathTypeRaw", at = @At("HEAD"), cancellable = true)
  private static void mantle$getPathType(BlockGetter level, BlockPos pos, CallbackInfoReturnable<BlockPathTypes> cir) {
    BlockPathTypes type = BlockPathTypeRegistry.get(level.getBlockState(pos), false);
    if (type != null) {
      cir.setReturnValue(type);
    }
  }

  // before the game looks at each block around
  @Inject(method = "checkNeighbourBlocks", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 0), cancellable = true)
  private static void mantle$getNeighborPathType(BlockGetter level, BlockPos.MutableBlockPos pos, BlockPathTypes original, CallbackInfoReturnable<BlockPathTypes> cir, @Local BlockState state) {
    BlockPathTypes type = BlockPathTypeRegistry.get(state, true);
    if (type != null) {
      cir.setReturnValue(type);
    }
  }
}
*///?}
