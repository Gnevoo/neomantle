package slimeknights.mantle.fluid;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.fluid.transfer.FluidContainerTransferManager;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferResult;

import javax.annotation.Nullable;
import java.util.function.ToLongBiFunction;

import static slimeknights.mantle.util.TranslationHelper.COMMA_FORMAT;

/**
 * Moves fluids between tanks and items. Works in millibuckets over the storages of the transfer API:
 * amounts that are not a whole number of millibuckets are never moved, so nothing is lost by rounding.
 */
@SuppressWarnings("unused")
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FluidTransferHelper {
  private static final String KEY_FILLED = Mantle.makeDescriptionId("block", "tank.filled");
  private static final String KEY_DRAINED = Mantle.makeDescriptionId("block", "tank.drained");


  /* Sounds */

  /** Gets the empty sound for a fluid */
  public static SoundEvent getEmptySound(FluidStack fluid) {
    return FluidVariantAttributes.getEmptySound(fluid.toVariant());
  }

  /** Gets the fill sound for a fluid */
  public static SoundEvent getFillSound(FluidStack fluid) {
    return FluidVariantAttributes.getFillSound(fluid.toVariant());
  }

  /** Plays the sound and shows the message of filling a tank */
  public static void playEmptySound(Level world, BlockPos pos, Player player, FluidStack transferred) {
    playTransferEffects(world, pos, player, transferred, getEmptySound(transferred), KEY_FILLED);
  }

  /** Plays the sound and shows the message of draining a tank */
  public static void playFillSound(Level world, BlockPos pos, Player player, FluidStack transferred) {
    playTransferEffects(world, pos, player, transferred, getFillSound(transferred), KEY_DRAINED);
  }

  private static void playTransferEffects(Level world, BlockPos pos, Player player, FluidStack transferred, SoundEvent sound, String message) {
    world.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    player.displayClientMessage(Component.translatable(message, COMMA_FORMAT.format(transferred.getAmount()), transferred.getHoverName()), true);
  }


  /* Storages */

  /** Moves as much as possible without splitting a millibucket. The operation takes droplets and returns those moved. */
  private static int moveWhole(int amount, TransactionContext transaction, ToLongBiFunction<Long,TransactionContext> operation) {
    long moved;
    try (Transaction nested = Transaction.openNested(transaction)) {
      moved = operation.applyAsLong(FluidStack.toDroplets(amount), nested);
      if (moved % FluidStack.DROPLETS_PER_MB == 0) {
        nested.commit();
        return FluidStack.fromDroplets(moved);
      }
    }
    // the storage stopped in the middle of a millibucket, retry with the amount rounded down
    long whole = moved - moved % FluidStack.DROPLETS_PER_MB;
    if (whole > 0) {
      try (Transaction nested = Transaction.openNested(transaction)) {
        if (operation.applyAsLong(whole, nested) == whole) {
          nested.commit();
          return FluidStack.fromDroplets(whole);
        }
      }
    }
    return 0;
  }

  /**
   * Fills a storage
   * @param storage      Storage to fill
   * @param fluid        Fluid and maximum amount, is not modified
   * @param transaction  Current transaction, null to apply right away. Abort it to simulate.
   * @return  Millibuckets filled
   */
  public static int fill(Storage<FluidVariant> storage, FluidStack fluid, @Nullable TransactionContext transaction) {
    if (fluid.isEmpty()) {
      return 0;
    }
    try (Transaction nested = Transaction.openNested(transaction)) {
      FluidVariant variant = fluid.toVariant();
      int filled = moveWhole(fluid.getAmount(), nested, (amount, context) -> storage.insert(variant, amount, context));
      nested.commit();
      return filled;
    }
  }

  /**
   * Drains a specific fluid from a storage
   * @param storage      Storage to drain
   * @param fluid        Fluid and maximum amount, is not modified
   * @param transaction  Current transaction, null to apply right away. Abort it to simulate.
   * @return  Fluid drained, empty if none
   */
  public static FluidStack drain(Storage<FluidVariant> storage, FluidStack fluid, @Nullable TransactionContext transaction) {
    if (fluid.isEmpty()) {
      return FluidStack.EMPTY;
    }
    try (Transaction nested = Transaction.openNested(transaction)) {
      FluidVariant variant = fluid.toVariant();
      int drained = moveWhole(fluid.getAmount(), nested, (amount, context) -> storage.extract(variant, amount, context));
      nested.commit();
      return fluid.copyWithAmount(drained);
    }
  }

  /** Checks how much of the fluid fits in the storage */
  public static int simulateFill(Storage<FluidVariant> storage, FluidStack fluid, @Nullable TransactionContext transaction) {
    try (Transaction nested = Transaction.openNested(transaction)) {
      return fill(storage, fluid, nested);
    }
  }

  /** Gets the first fluid that can be drained from the storage, without draining it */
  public static FluidStack getDrainable(Storage<FluidVariant> storage, @Nullable TransactionContext transaction) {
    ResourceAmount<FluidVariant> content = StorageUtil.findExtractableContent(storage, transaction);
    return content == null ? FluidStack.EMPTY : FluidStack.of(content.resource(), FluidStack.fromDroplets(content.amount()));
  }

  /**
   * Attempts to transfer the first fluid of the input
   * @param input        Fluid source
   * @param output       Fluid destination
   * @param maxFill      Maximum to transfer
   * @param transaction  Current transaction, null to apply right away
   * @return  Fluid transferred, empty if none
   */
  public static FluidStack tryTransfer(Storage<FluidVariant> input, Storage<FluidVariant> output, int maxFill, @Nullable TransactionContext transaction) {
    FluidStack fluid = getDrainable(input, transaction);
    fluid.limitSize(maxFill);
    return tryTransfer(input, output, fluid, transaction);
  }

  /**
   * Attempts to transfer a fluid. Either the whole result moves from the input to the output, or nothing changes.
   * @param input        Fluid source
   * @param output       Fluid destination
   * @param fluid        Fluid and maximum amount to transfer
   * @param transaction  Current transaction, null to apply right away
   * @return  Fluid transferred, empty if none
   */
  public static FluidStack tryTransfer(Storage<FluidVariant> input, Storage<FluidVariant> output, FluidStack fluid, @Nullable TransactionContext transaction) {
    int accepted = simulateFill(output, fluid, transaction);
    if (accepted > 0) {
      try (Transaction nested = Transaction.openNested(transaction)) {
        FluidStack drained = drain(input, fluid.copyWithAmount(accepted), nested);
        if (!drained.isEmpty() && fill(output, drained, nested) == drained.getAmount()) {
          nested.commit();
          return drained;
        }
      }
    }
    return FluidStack.EMPTY;
  }


  /* Items */

  /** Single item able to hold fluid, along with whatever it becomes after moving the fluid */
  private record ItemTank(SimpleContainer slot, Storage<FluidVariant> storage) {
    /** Finds the storage for one item of the stack, null if it does not hold fluids. The stack is not modified. */
    @Nullable
    static ItemTank find(ItemStack stack) {
      SimpleContainer slot = new SimpleContainer(stack.copyWithCount(1));
      Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(InventoryStorage.of(slot, null).getSlot(0)).find(FluidStorage.ITEM);
      return storage == null ? null : new ItemTank(slot, storage);
    }

    ItemStack result() {
      return slot.getItem(0);
    }
  }

  /** Checks if the stack is able to hold fluids, through a JSON transfer or a storage */
  public static boolean isFluidContainer(ItemStack stack) {
    return !stack.isEmpty() && (FluidContainerTransferManager.INSTANCE.mayHaveTransfer(stack) || ItemTank.find(stack) != null);
  }

  /** Transfers fluid between a tank and a single item of the stack, which is not modified. Returns null if nothing moved. */
  @Nullable
  private static TransferResult transferItem(Storage<FluidVariant> tank, ItemStack stack, TransferDirection direction) {
    if (stack.isEmpty()) {
      return null;
    }
    // JSON transfers have priority
    if (FluidContainerTransferManager.INSTANCE.mayHaveTransfer(stack)) {
      FluidStack current = getDrainable(tank, null);
      IFluidContainerTransfer transfer = FluidContainerTransferManager.INSTANCE.getTransfer(stack, current);
      if (transfer != null) {
        TransferResult result = transfer.transfer(stack, current, tank, direction);
        if (result != null) {
          return result;
        }
      }
    }
    ItemTank item = ItemTank.find(stack);
    if (item == null) {
      return null;
    }
    // reverse means try filling the item first
    boolean fillFirst = direction == TransferDirection.REVERSE;
    if (!fillFirst && direction.canEmpty()) {
      FluidStack emptied = tryTransfer(item.storage, tank, Integer.MAX_VALUE, null);
      if (!emptied.isEmpty()) {
        return new TransferResult(item.result(), emptied, false);
      }
    }
    if (direction.canFill()) {
      FluidStack filled = tryTransfer(tank, item.storage, Integer.MAX_VALUE, null);
      if (!filled.isEmpty()) {
        return new TransferResult(item.result(), filled, true);
      }
    }
    if (fillFirst) {
      FluidStack emptied = tryTransfer(item.storage, tank, Integer.MAX_VALUE, null);
      if (!emptied.isEmpty()) {
        return new TransferResult(item.result(), emptied, false);
      }
    }
    return null;
  }


  /* Players */

  /** Return options for interaction methods */
  public enum FluidInteractionResult {
    /** Indicates fluid filled the item stack, draining the block entity */
    FILLED_STACK,
    /** Indicates fluid drained the stack, filling the block entity */
    DRAINED_STACK,
    /** Indicates there was a fluid container, but no fluid was transferred. Note that client side will never attempt transfer */
    CONTAINER,
    /** Indicates there was no block entity or the player was not holding a fluid container */
    MISSING;

    /** Returns true if fluid did move */
    public boolean didTransfer() {
      return this == FILLED_STACK || this == DRAINED_STACK;
    }

    /** Returns true if a container is present */
    public boolean hasContainer() {
      return this != MISSING;
    }
  }

  /**
   * Attempts to empty a filled bucket into a tank. Unlike {@link #interactWithContainer(Level, BlockPos, Storage, Player, InteractionHand)}
   * it handles fish buckets, which are not fluid storages.
   * @param world     World instance
   * @param pos       Block position
   * @param tank      Tank in the block entity
   * @param player    Player
   * @param hand      Hand
   * @param offset    Direction to place fish
   * @return {@link FluidInteractionResult} indicating the type of interaction that happened.
   */
  public static FluidInteractionResult interactWithFilledBucket(Level world, BlockPos pos, Storage<FluidVariant> tank, Player player, InteractionHand hand, Direction offset) {
    ItemStack held = player.getItemInHand(hand);
    if (!(held.getItem() instanceof BucketItem bucket) || bucket.content == Fluids.EMPTY) {
      return FluidInteractionResult.MISSING;
    }
    if (!world.isClientSide) {
      FluidStack fluid = new FluidStack(bucket.content, FluidStack.BUCKET);
      // must empty the whole bucket
      try (Transaction transaction = Transaction.openOuter()) {
        if (fill(tank, fluid, transaction) != FluidStack.BUCKET) {
          return FluidInteractionResult.CONTAINER;
        }
        transaction.commit();
      }
      bucket.checkExtraContent(/*? if >=1.17 {*/player, /*?}*/world, held, pos.relative(offset));
      playEmptySound(world, pos, player, fluid);
      if (!player.isCreative()) {
        player.setItemInHand(hand, slimeknights.mantle.item.ContainerFoodItem.getRemainder(held));
      }
      return FluidInteractionResult.DRAINED_STACK;
    }
    return FluidInteractionResult.CONTAINER;
  }

  /**
   * Base logic to interact with a tank by fetching it from the block entity.
   * @param world   World instance
   * @param pos     Tank position
   * @param player  Player instance
   * @param hand    Hand used
   * @param hit     Hit position
   * @return {@link FluidInteractionResult} indicating the type of interaction that happened.
   * @see #interactWithTank(Level, BlockPos, Player, InteractionHand, BlockHitResult)
   */
  public static FluidInteractionResult interactWithContainer(Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    if (!player.getItemInHand(hand).isEmpty()) {
      Storage<FluidVariant> tank = FluidStorage.SIDED.find(world, pos, hit.getDirection());
      if (tank != null) {
        return interactWithContainer(world, pos, tank, player, hand);
      }
    }
    return FluidInteractionResult.MISSING;
  }

  /**
   * Base logic to interact with a tank within a block entity.
   * @param world     World instance
   * @param pos       Tank position
   * @param tank      Tank in the block entity
   * @param player    Player instance
   * @param hand      Hand used
   * @return {@link FluidInteractionResult} indicating the type of interaction that happened.
   */
  public static FluidInteractionResult interactWithContainer(Level world, BlockPos pos, Storage<FluidVariant> tank, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (!isFluidContainer(stack)) {
      return FluidInteractionResult.MISSING;
    }
    // only transfer on the server, the client just needs to know it is a container
    TransferResult result = world.isClientSide ? null : transferItem(tank, stack, TransferDirection.AUTO);
    if (result == null) {
      return FluidInteractionResult.CONTAINER;
    }
    if (result.didFill()) {
      playFillSound(world, pos, player, result.fluid());
    } else {
      playEmptySound(world, pos, player, result.fluid());
    }
    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result.stack()));
    return result.didFill() ? FluidInteractionResult.FILLED_STACK : FluidInteractionResult.DRAINED_STACK;
  }

  /**
   * Utility to try fluid item then bucket.
   * @param world   World instance
   * @param pos     Tank position
   * @param player  Player instance
   * @param hand    Hand used
   * @param hit     Hit position
   * @return  True if interacted
   * @see #interactWithTank(Level, BlockPos, Player, InteractionHand, Direction, Direction)
   */
  public static boolean interactWithTank(Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    Direction direction = hit.getDirection();
    return interactWithTank(world, pos, player, hand, direction, direction);
  }

  /**
   * Utility to try fluid item then bucket
   * @param world   World instance
   * @param pos     Tank position
   * @param player  Player instance
   * @param hand    Hand used
   * @param hit     Hit direction
   * @param offset  Offset to spawn the mob in the bucket, if present
   * @return  True if interacted
   */
  public static boolean interactWithTank(Level world, BlockPos pos, Player player, InteractionHand hand, Direction hit, Direction offset) {
    if (!player.getItemInHand(hand).isEmpty()) {
      Storage<FluidVariant> tank = FluidStorage.SIDED.find(world, pos, hit);
      if (tank != null) {
        return interactWithContainer(world, pos, tank, player, hand).hasContainer()
          || interactWithFilledBucket(world, pos, tank, player, hand, offset).hasContainer();
      }
    }
    return false;
  }


  /* Menus */

  /**
   * Attempts to transfer fluid between a tank and an item.
   * @param tank       Tank
   * @param stack      Input stack, shrinks by one if something was transferred
   * @param direction  Determines whether we may empty the item, fill, or both
   * @return  What was transferred and the resulting stack, or null if no transfer happened.
   */
  @Nullable
  public static TransferResult interactWithStack(Storage<FluidVariant> tank, ItemStack stack, TransferDirection direction) {
    TransferResult result = transferItem(tank, stack, direction);
    if (result != null) {
      stack.shrink(1);
    }
    return result;
  }

  /**
   * Attempts to fill an item with a specific fluid of a tank.
   * @param tank   Tank
   * @param stack  Input stack, shrinks by one if something was transferred
   * @param fluid  Determines the fluid used to fill the item
   * @return  What was transferred and the resulting stack, or null if no transfer happened.
   */
  @Nullable
  public static TransferResult fillStack(Storage<FluidVariant> tank, ItemStack stack, FluidStack fluid) {
    if (stack.isEmpty()) {
      return null;
    }
    TransferResult result = null;
    if (FluidContainerTransferManager.INSTANCE.mayHaveTransfer(stack)) {
      IFluidContainerTransfer transfer = FluidContainerTransferManager.INSTANCE.getTransfer(stack, fluid);
      if (transfer != null) {
        result = transfer.transfer(stack, fluid, tank, TransferDirection.FILL_ITEM);
      }
    }
    if (result == null) {
      ItemTank item = ItemTank.find(stack);
      if (item != null) {
        FluidStack filled = tryTransfer(tank, item.storage, fluid, null);
        if (!filled.isEmpty()) {
          result = new TransferResult(item.result(), filled, true);
        }
      }
    }
    if (result != null) {
      stack.shrink(1);
    }
    return result;
  }

  /**
   * Same as {@link net.minecraft.world.item.ItemUtils#createFilledResult(ItemStack, Player, ItemStack)} but doesn't shrink results or check creative.
   * Useful in UIs along {@link #interactWithStack(Storage, ItemStack, TransferDirection)}.
   */
  public static ItemStack getOrTransferFilled(Player player, ItemStack emptyStack, ItemStack filledStack) {
    // if no more helpd
    if (emptyStack.isEmpty()) {
      return filledStack;
    }
    if (!player.getInventory().add(filledStack)) {
      player.drop(filledStack, false/*? if >=26.3 {*//*, net.minecraft.util.Prediction.PREDICTED*//*?}*/);
    }
    return emptyStack;
  }

  /** Plays sound only to the targeted player. Works by sending a targeted packet to server players, or a local packet to client. */
  @SuppressWarnings("deprecation")
  public static void playUISound(Player player, SoundEvent sound) {
    if (player.level().isClientSide) {
      player.playSound(sound/*? if <1.19 {*//*, 1, 1*//*?}*/);
    } else if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.connection.send(new ClientboundSoundPacket(/*? if <1.19.3 {*//*sound*//*?} else {*/BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound)/*?}*/, player.getSoundSource(), player.getX(), player.getY(), player.getZ(), 1, 1/*? if >=1.19 {*/, player.getRandom().nextLong()/*?}*/));
    }
  }

  /**
   * Combination of {@link #getOrTransferFilled(Player, ItemStack, ItemStack)} and {@link #playUISound(Player, SoundEvent)}.
   * For working with {@link #interactWithStack(Storage, ItemStack, TransferDirection)} and {@link #fillStack(Storage, ItemStack, FluidStack)} in UIs.
   */
  public static ItemStack handleUIResult(Player player, ItemStack emptyStack, @Nullable TransferResult result) {
    if (result == null) {
      return emptyStack;
    }
    playUISound(player, result.getSound());
    return getOrTransferFilled(player, emptyStack, result.stack());
  }
}
