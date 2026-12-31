package slimeknights.mantle.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** Log that becomes another block when stripped with an axe */
public class StrippableLogBlock extends RotatedPillarBlock {
  private final Supplier<? extends Block> stripped;

  public StrippableLogBlock(Supplier<? extends Block> stripped, Properties properties) {
    super(properties);
    this.stripped = stripped;
  }

  /** Gets the state after stripping the log */
  public BlockState getStripped(BlockState state) {
    return /*? if <1.17 {*//*stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS))*//*?} else {*/stripped.get().withPropertiesOf(state)/*?}*/;
  }
}
