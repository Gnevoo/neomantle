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
    //? if >=26.4
    /*super(Fluid.Properties.of());*/
    this.properties = properties;
  }

  //? if >=26.4 {
  /*/^* Since Minecraft 26.4 a fluid is both still and flowing, so this is the fluid registered with this name ^/
  public Fluid getStill() {
    return properties.still.get();
  }

  /^* Checks if both are the same fluid ^/
  public boolean isSame(Fluid fluid) {
    return fluid == getStill();
  }

  public Fluid getFlowing() {
    return getStill();
  }

  @Override
  public float getFallDistanceMultiplier() {
    return FluidAttributes.get(this).getFallDistanceModifier();
  }

  @Override
  public net.minecraft.resources.ResourceKey<Item> getBucket() {
    return net.minecraft.core.registries.BuiltInRegistries.ITEM.getResourceKey(properties.bucket == null ? Items.AIR : properties.bucket.get()).orElseThrow();
  }
  *///?} else {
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
  //?}

  /*? if >=1.17 {*/@Override/*?}*/
  public Optional<SoundEvent> getPickupSound() {
    return properties.attributes.getFillSound(FluidVariant.of(/*? if >=26.4 {*//*getStill()*//*?} else {*/getSource()/*?}*/));
  }

  @Override
  //? if <1.19.3 {
  /*protected boolean canConvertToSource() {
  *///?} else {
  protected boolean canConvertToSource(Level level) {
  //?}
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
  protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, /*? if >=26.4 {*//*FluidState*//*?} else {*/Fluid/*?}*/ fluid, Direction direction) {
    return direction == Direction.DOWN && !isSame(fluid/*? if >=26.4 {*//*.getType()*//*?}*/);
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
      //? if <26.4
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
    }

    //? if <26.4 {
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
    //?}
  }

  /** Still variant of the fluid */
  public static class Source extends MantleFlowingFluid {
    public Source(Properties properties) {
      super(properties);
    }

    //? if <26.4 {
    @Override
    public int getAmount(FluidState state) {
      return 8;
    }

    @Override
    public boolean isSource(FluidState state) {
      return true;
    }
    //?}
  }
}
