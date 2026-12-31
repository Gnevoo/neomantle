package slimeknights.mantle.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.registration.MantleRegistrations;

/** Sign block entity to make it easier for signs to be registered, as the vanilla block entity has a closed set of blocks */
public class MantleSignBlockEntity extends SignBlockEntity {
  public MantleSignBlockEntity(BlockPos pos, BlockState state) {
    super(/*? if >=1.19.3 {*/MantleRegistrations.SIGN.get(), /*?}*//*? if >=1.17 {*/pos, state/*?}*/);
    //? if <1.17 {
    /*this.worldPosition = pos.immutable();
    this.blockState = state;
    *///?}
  }

  //? if <1.19.3 {
  /*@Override
  public net.minecraft.world.level.block.entity.BlockEntityType<?> getType() {
    return MantleRegistrations.SIGN.get();
  }
  *///?}
}
