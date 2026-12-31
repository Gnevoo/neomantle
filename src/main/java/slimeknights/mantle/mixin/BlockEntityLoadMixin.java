package slimeknights.mantle.mixin;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.compat.block.BlockEntityCreation;

// Gives our block entities their position and state when they are read
@Mixin(BlockEntity.class)
abstract class BlockEntityLoadMixin {
  @WrapMethod(method = "loadStatic")
  private static BlockEntity mantle$load(BlockState state, CompoundTag tag, Operation<BlockEntity> original) {
    return BlockEntityCreation.at(new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")), state, () -> original.call(state, tag));
  }
}
*///?}
