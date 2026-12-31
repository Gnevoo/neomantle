package slimeknights.mantle.block.entity;

//? if >=1.19.3 {
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.registration.MantleRegistrations;

/** Hanging sign block entity to make it easier for signs to be registered, as the vanilla block entity has a closed set of blocks */
public class MantleHangingSignBlockEntity extends HangingSignBlockEntity {
  public MantleHangingSignBlockEntity(BlockPos pos, BlockState state) {
    super(pos, state);
  }

  @Override
  public BlockEntityType<?> getType() {
    return MantleRegistrations.HANGING_SIGN.get();
  }

  //? if >=1.21 {
  /** Vanilla checks the state against its own type in the constructor, as it has no constructor taking the type */
  @Override
  public boolean isValidBlockState(BlockState state) {
    return getType().isValid(state);
  }
  //?}
}
//?}
