package slimeknights.mantle.mixin;

//? if <1.19 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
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
    BlockPathTypes type = BlockPathTypeRegistry.get(level.getBlockState(pos).getBlock());
    if (type != null) {
      cir.setReturnValue(type);
    }
  }
}
*///?}
