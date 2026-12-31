package slimeknights.mantle.block;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.util.TranslationHelper;

import javax.annotation.Nullable;
import java.util.Iterator;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static slimeknights.mantle.util.TranslationHelper.COMMA_FORMAT;

/**
 * Decorative block to place on the side of a tank, reads fluid value.
 * @see slimeknights.mantle.datagen.MantleTags.Blocks#ATTACHED_GAUGES
 */
public class GaugeBlock extends Block {
  private static final String CAPACITY_KEY = Mantle.makeDescriptionId("gui", "fluid.capacity");
  private static final String CONTENTS_KEY = Mantle.makeDescriptionId("gui", "fluid.contents");
  private static final String CONTENTS_FORMAT = Mantle.makeDescriptionId("gui", "fluid.format");

  private static final VoxelShape[] BOUNDS = {
    box( 4,15,  4, 12, 16, 12), // D
    box( 4, 0,  4, 12,  1, 12), // U
    box( 4, 4, 15, 12, 12, 16), // N
    box( 4, 4,  0, 12, 12,  1), // S
    box(15, 4,  4, 16, 12, 12), // W
    box( 0, 4,  4,  1, 12, 12)  // E
  };

  public GaugeBlock(Properties builder) {
    super(builder);
    this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
  }


  /* Behavior */

  /** Formats the capacity tooltip */
  public static MutableComponent formatCapacity(int capacity) {
    return Component.translatable(CAPACITY_KEY, TranslationHelper.COMMA_FORMAT.format(capacity));
  }

  @Override
  //? if >=1.20.5 {
  protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
  //?} else {
  /*public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
  *///?}
    // display adjacent tank contents
    if (!world.isClientSide()) {
      Direction side = state.getValue(FACING);
      BlockPos neighbor = pos.relative(side.getOpposite());
      BlockEntity te = world.getBlockEntity(neighbor);
      if (te != null) {
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(world, neighbor, side);
        if (storage != null) {
          // only the first tank
          Iterator<StorageView<FluidVariant>> tanks = /*? if <1.19 {*//*slimeknights.mantle.compat.CompatUtil.views(storage).iterator()*//*?} else {*/storage.iterator()/*?}*/;
          if (tanks.hasNext()) {
            StorageView<FluidVariant> tank = tanks.next();
            int capacity = FluidStack.fromDroplets(tank.getCapacity());
            FluidStack fluid = FluidStack.of(tank.getResource(), FluidStack.fromDroplets(tank.getAmount()));
            if (fluid.isEmpty()) {
              // show simple empty message if gauge amount is hidden
              player.displayClientMessage(formatCapacity(capacity), true);
            } else {
              Component contents = Component.translatable(CONTENTS_FORMAT, COMMA_FORMAT.format(fluid.getAmount()), COMMA_FORMAT.format(capacity), fluid.getHoverName());
              player.displayClientMessage(Component.translatable(CONTENTS_KEY, contents), true);
            }
          }
        }
      }
    }

    return InteractionResult.SUCCESS;
  }


  /* Visuals */

  @SuppressWarnings("deprecation")
  @Deprecated
  @Override
  public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return BOUNDS[state.getValue(FACING).get3DDataValue()];
  }

  @Override
  /*? if >=1.20.5 {*/protected/*?} else {*//*public*//*?}*/ boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
    Direction direction = state.getValue(FACING);
    BlockPos neighbor = pos.relative(direction.getOpposite());
    if (!(world instanceof Level level)) {
      return world.getBlockEntity(neighbor) != null;
    }
    return FluidStorage.SIDED.find(level, neighbor, direction) != null;
  }

  @Override
  @Nullable
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    BlockState state = this.defaultBlockState();
    LevelReader world = context.getLevel();
    BlockPos pos = context.getClickedPos();
    Direction[] nearestDir = context.getNearestLookingDirections();
    for (Direction direction : nearestDir) {
      state = state.setValue(FACING, direction.getOpposite());
      if (state.canSurvive(world, pos)) {
        return state;
      }
    }

    return null;
  }

  @SuppressWarnings("deprecation")
  @Deprecated
  @Override
  //? if >=1.21.2 {
  /*public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader worldIn, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {
  *///?} else {
  public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
  //?}
    return facing.getOpposite() == state.getValue(FACING) && !state.canSurvive(worldIn, currentPos) ? Blocks.AIR.defaultBlockState() : state;
  }

  @Override
  @SuppressWarnings("deprecation")
  @Deprecated
  public BlockState rotate(BlockState state, Rotation rot) {
    return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  @Deprecated
  public BlockState mirror(BlockState state, Mirror mirror) {
    return state.rotate(mirror.getRotation(state.getValue(FACING)));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }
}
