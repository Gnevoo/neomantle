package slimeknights.mantle.fluid;

import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Contact of an entity with the fluids that define {@link FluidAttributes}.
 * Vanilla only moves entities in fluids of the water and lava tags, and those tags also give a fluid many other behaviors of water and lava.
 * The entity mixins use this class to make entities float, swim and drown in our fluids too.
 */
public final class EntityFluidContact {
  /** Slowest speed that a current gives to an entity that is still */
  private static final double MIN_PUSH = 0.0045;
  /** Speed under which an entity counts as still */
  private static final double STILL_SPEED = 0.003;
  /** Height of the fluid from which the current pushes with full strength */
  private static final double FULL_PUSH_HEIGHT = 0.4;

  /** Attributes of the deepest fluid the entity touches, null if it touches none */
  @Getter @Nullable
  private FluidAttributes attributes;
  /** Height of the fluid from the feet of the entity */
  @Getter
  private double height;

  /** Gets the contact of the given entity, which updates once per tick */
  public static EntityFluidContact get(Entity entity) {
    return ((Holder) entity).mantle$getFluidContact();
  }

  /** Checks if the entity is in one of our fluids */
  public boolean isInFluid() {
    return attributes != null;
  }

  /** Checks if the entity is in one of our fluids, and can swim there */
  public static boolean canSwim(Entity entity) {
    FluidAttributes attributes = get(entity).attributes;
    return attributes != null && entity instanceof LivingEntity living && attributes.canSwimIn(living);
  }

  /** Checks if the eyes of the entity are in one of our fluids, and it can swim there */
  public static boolean canSwimUnder(Entity entity) {
    FluidAttributes attributes = atEyes(entity);
    return attributes != null && entity instanceof LivingEntity living && attributes.canSwimIn(living);
  }

  /** Checks if the entity loses air in the fluid at its eyes */
  public static boolean isDrowning(LivingEntity entity) {
    FluidAttributes attributes = atEyes(entity);
    return attributes != null && attributes.canDrownIn(entity);
  }

  /** Checks if the box of the entity reaches the fluid at the given position */
  public static boolean isInside(Entity entity, Level level, BlockPos pos) {
    FluidState state = level.getFluidState(pos);
    return !state.isEmpty() && pos.getY() + state.getHeight(level, pos) >= entity.getBoundingBox().minY;
  }

  /** Gets the attributes of the fluid at the eyes of the entity, null if it is not one of ours */
  @Nullable
  public static FluidAttributes atEyes(Entity entity) {
    if (isDryInBoat(entity)) {
      return null;
    }
    double eyes = entity.getEyeY();
    BlockPos pos = BlockPos.containing(entity.getX(), eyes, entity.getZ());
    FluidState state = entity.level().getFluidState(pos);
    FluidAttributes attributes = getAttributes(state);
    return attributes != null && pos.getY() + state.getHeight(entity.level(), pos) > eyes ? attributes : null;
  }

  /** Gets the attributes of a fluid unless vanilla already handles it */
  @Nullable
  private static FluidAttributes getAttributes(FluidState state) {
    if (state.isEmpty() || state.is(FluidTags.WATER) || state.is(FluidTags.LAVA)) {
      return null;
    }
    return FluidAttributes.get(state.getType());
  }

  //? if <1.17 {
  /*private static boolean isInUnloadedChunk(Entity entity) {
    AABB box = entity.getBoundingBox().inflate(1);
    return !entity.level.hasChunksAt(Mth.floor(box.minX), 0, Mth.floor(box.minZ), Mth.ceil(box.maxX), 255, Mth.ceil(box.maxZ));
  }

  *///?}
  /** Checks if a boat keeps the entity out of the fluid */
  private static boolean isDryInBoat(Entity entity) {
    return entity.getVehicle() instanceof Boat boat && !boat.isUnderWater();
  }

  /**
   * Looks for the fluids around the entity and applies their effects on it: the current, the fall distance and the fire
   * @return  True if the entity is in one of our fluids
   */
  public boolean update(Entity entity) {
    attributes = null;
    height = 0;
    if (/*? if <1.17 {*//*isInUnloadedChunk(entity)*//*?} else {*/entity.touchingUnloadedChunk()/*?}*/ || isDryInBoat(entity)) {
      return false;
    }

    Level level = entity.level();
    AABB box = entity.getBoundingBox().deflate(0.001);
    boolean pushed = entity.isPushedByFluid();
    Vec3 flow = Vec3.ZERO;
    int flowing = 0;
    for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.ceil(box.maxX) - 1, Mth.ceil(box.maxY) - 1, Mth.ceil(box.maxZ) - 1)) {
      FluidState state = level.getFluidState(pos);
      FluidAttributes found = getAttributes(state);
      if (found == null) {
        continue;
      }
      double depth = pos.getY() + state.getHeight(level, pos) - box.minY;
      if (depth < 0) {
        continue;
      }
      if (attributes == null || depth > height) {
        attributes = found;
        height = depth;
      }
      if (pushed) {
        Vec3 current = state.getFlow(level, pos);
        flow = flow.add(height < FULL_PUSH_HEIGHT ? current.scale(height) : current);
        flowing++;
      }
    }

    if (attributes == null) {
      return false;
    }
    if (flow.lengthSqr() > 0) {
      push(entity, flow.scale(1.0 / flowing), attributes.getMotionScale());
    }
    // since Minecraft 26.4 the fluid itself tells it, see MantleFlowingFluid
    //? if <26.4
    entity.fallDistance *= attributes.getFallDistanceModifier();
    if (attributes.canExtinguish()) {
      entity.clearFire();
    }
    return true;
  }

  /** Moves the entity with the current as vanilla does in water */
  private static void push(Entity entity, Vec3 flow, double scale) {
    if (scale == 0) {
      return;
    }
    // players feel the strength of the current, the rest just its direction
    Vec3 push = (entity instanceof Player ? flow : flow.normalize()).scale(scale);
    Vec3 motion = entity.getDeltaMovement();
    if (Math.abs(motion.x) < STILL_SPEED && Math.abs(motion.z) < STILL_SPEED && push.length() < MIN_PUSH) {
      push = push.normalize().scale(MIN_PUSH);
    }
    entity.setDeltaMovement(motion.add(push));
  }

  /** Implemented by all entities */
  public interface Holder {
    EntityFluidContact mantle$getFluidContact();
  }
}
