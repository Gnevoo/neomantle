package slimeknights.mantle.mixin;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level. block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.compat.block.BlockEntityCreation;

// Gives our block entities their position and state when they are made
@Mixin(LevelChunk.class)
abstract class BlockEntityPlaceMixin {
  @WrapOperation(method = "setBlockState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/EntityBlock;newBlockEntity(Lnet/minecraft/world/level/BlockGetter;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
  private BlockEntity mantle$placed(EntityBlock block, BlockGetter level, Operation<BlockEntity> original, BlockPos pos, BlockState state, boolean moved) {
    return BlockEntityCreation.at(pos, state, () -> original.call(block, level));
  }

  @WrapOperation(method = "createBlockEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/EntityBlock;newBlockEntity(Lnet/minecraft/world/level/BlockGetter;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
  private BlockEntity mantle$created(EntityBlock block, BlockGetter level, Operation<BlockEntity> original, BlockPos pos) {
    return BlockEntityCreation.at(pos, level.getBlockState(pos), () -> original.call(block, level));
  }

  @WrapOperation(method = "promotePendingBlockEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/EntityBlock;newBlockEntity(Lnet/minecraft/world/level/BlockGetter;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
  private BlockEntity mantle$promoted(EntityBlock block, BlockGetter level, Operation<BlockEntity> original, BlockPos pos, net.minecraft.nbt.CompoundTag tag) {
    return BlockEntityCreation.at(pos, level.getBlockState(pos), () -> original.call(block, level));
  }
}
*///?}
