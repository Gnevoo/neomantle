package slimeknights.mantle.gametest.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GameTestHelper {
  private final ServerLevel level;
  private final BlockPos origin;
  private boolean succeeded;
  private Runnable succeedCondition;
  private Throwable lastFailure;

  public GameTestHelper(ServerLevel level, BlockPos origin) {
    this.level = level;
    this.origin = origin;
  }

  public ServerLevel getLevel() {
    return this.level;
  }

  public BlockPos absolutePos(BlockPos pos) {
    return this.origin.offset(pos);
  }

  public void setBlock(BlockPos pos, Block block) {
    this.setBlock(pos, block.defaultBlockState());
  }

  public void setBlock(BlockPos pos, BlockState state) {
    this.level.setBlock(this.absolutePos(pos), state, 3);
  }

  public BlockState getBlockState(BlockPos pos) {
    return this.level.getBlockState(this.absolutePos(pos));
  }

  public BlockEntity getBlockEntity(BlockPos pos) {
    return this.level.getBlockEntity(this.absolutePos(pos));
  }

  public <E extends Entity> E spawn(EntityType<E> type, BlockPos pos) {
    E entity = type.create(this.level);
    if (entity == null) {
      throw new IllegalStateException("Could not create entity of type " + type);
    }
    BlockPos abs = this.absolutePos(pos);
    entity.moveTo(abs.getX() + 0.5, abs.getY() + 0.5, abs.getZ() + 0.5, 0.0F, 0.0F);
    this.level.addFreshEntity(entity);
    return entity;
  }

  public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> type, int x, int y, int z) {
    E mob = this.spawn(type, new BlockPos(x, y, z));
    mob.setSilent(true);
    return mob;
  }

  public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> type, BlockPos pos) {
    return this.spawnWithNoFreeWill(type, pos.getX(), pos.getY(), pos.getZ());
  }

  public ItemEntity spawnItem(Item item, float x, float y, float z) {
    ItemEntity entity = new ItemEntity(
      this.level,
      this.origin.getX() + x,
      this.origin.getY() + y,
      this.origin.getZ() + z,
      new ItemStack(item)
    );
    entity.setDeltaMovement(Vec3.ZERO);
    this.level.addFreshEntity(entity);
    return entity;
  }

  public void fail(String message) {
    throw new AssertionError(message);
  }

  public void succeed() {
    this.succeeded = true;
    this.succeedCondition = null;
  }

  public void succeedWhen(Runnable condition) {
    this.succeedCondition = condition;
  }

  boolean isSucceeded() {
    return this.succeeded;
  }

  boolean hasSucceedCondition() {
    return this.succeedCondition != null;
  }

  void tickCondition() {
    if (this.succeedCondition == null) {
      return;
    }
    try {
      this.succeedCondition.run();
      this.succeeded = true;
      this.succeedCondition = null;
      this.lastFailure = null;
    } catch (Throwable t) {
      this.lastFailure = t;
    }
  }

  Throwable getLastFailure() {
    return this.lastFailure;
  }
}
*///?}
