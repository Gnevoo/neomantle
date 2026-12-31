package slimeknights.mantle.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import slimeknights.mantle.block.entity.MantleSignBlockEntity;

public class MantleStandingSignBlock extends StandingSignBlock {
  public MantleStandingSignBlock(Properties props, WoodType type) {
    super(type, props);
  }

  @Override
  //? if <1.17 {
  /*public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter level) {
    return slimeknights.mantle.compat.block.BlockEntityCreation.create(MantleSignBlockEntity::new, defaultBlockState());
  *///?} else {
  public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
    return new MantleSignBlockEntity(pPos, pState);
  //?}
  }
}
