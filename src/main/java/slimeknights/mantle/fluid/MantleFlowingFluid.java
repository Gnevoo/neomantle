package slimeknights.mantle.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Supplier;

/** Flowing fluid that takes its behavior from {@link Properties}, see {@link slimeknights.mantle.registration.deferred.FluidDeferredRegister} to create them. */
public abstract class MantleFlowingFluid extends FlowingFluid {
  private final Properties properties;

  protected MantleFlowingFluid(Properties properties) {
    this.properties = properties;
  }

  @Override
  public Fluid getSource() {
    return properties.still.get();
  }

  @Override
  public Fluid getFlowing() {
    return properties.flowing.get();
  }

  @Override
  public boolean isSame(Fluid fluid) {
    return fluid == getSource() || fluid == getFlowing();
  }

  @Override
  public Item getBucket() {
    return properties.bucket == null ? Items.AIR : properties.bucket.get();
  }

  @Override
  public Optional<SoundEvent> getPickupSound() {
    return properties.attributes.getFillSound(FluidVariant.of(getSource()));
  }

  @Override
  protected boolean canConvertToSource(Level level) {
    return properties.attributes.canConvertToSource();
  }

  @Override
  protected int getSlopeFindDistance(LevelReader level) {
    return properties.slopeFindDistance;
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return properties.levelDecreasePerBlock;
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return properties.tickRate;
  }

  @Override
  protected float getExplosionResistance() {
    return properties.explosionResistance;
  }

  @Override
  protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
    return direction == Direction.DOWN && !isSame(fluid);
  }

  @Override
  protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
    Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    if (properties.block == null) {
      return Blocks.AIR.defaultBlockState();
    }
    return properties.block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
  }

  /**
   * Values shared by the still and the flowing fluid
   * @param attributes             Attributes of the fluid
   * @param still                  Still fluid
   * @param flowing                Flowing fluid
   * @param bucket                 Bucket item, null for no bucket
   * @param block                  Block form, null for no block
   * @param slopeFindDistance      Distance the fluid looks for a hole to flow to
   * @param levelDecreasePerBlock  Levels lost on each block when flowing
   * @param explosionResistance    Resistance to explosions
   * @param tickRate               Ticks between each update of the flow
   */
  public record Properties(
    FluidAttributes attributes, Supplier<? extends Fluid> still, Supplier<? extends Fluid> flowing,
    @Nullable Supplier<? extends Item> bucket, @Nullable Supplier<? extends LiquidBlock> block,
    int slopeFindDistance, int levelDecreasePerBlock, float explosionResistance, int tickRate
  ) {}

  /** Flowing variant of the fluid */
  public static class Flowing extends MantleFlowingFluid {
    public Flowing(Properties properties) {
      super(properties);
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid,FluidState> builder) {
      super.createFluidStateDefinition(builder);
      builder.add(LEVEL);
    }

    @Override
    public int getAmount(FluidState state) {
      return state.getValue(LEVEL);
    }

    @Override
    public boolean isSource(FluidState state) {
      return false;
    }
  }

  /** Still variant of the fluid */
  public static class Source extends MantleFlowingFluid {
    public Source(Properties properties) {
      super(properties);
    }

    @Override
    public int getAmount(FluidState state) {
      return 8;
    }

    @Override
    public boolean isSource(FluidState state) {
      return true;
    }
  }
}
