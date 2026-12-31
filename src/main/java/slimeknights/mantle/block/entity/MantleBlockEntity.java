package slimeknights.mantle.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class MantleBlockEntity extends BlockEntity {

  public MantleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    //? if <1.17 {
    /*super(type);
    // they only had both once they were in the world
    this.worldPosition = pos.immutable();
    this.blockState = state;
    *///?} else
    super(type, pos, state);
  }

  public boolean isClient() {
    return this.getLevel() != null && this.getLevel().isClientSide;
  }

  /**
   * Marks the chunk dirty without performing comparator updates (twice!!) or block state checks
   * Used since most of our markDirty calls only adjust TE data
   */
  @SuppressWarnings("deprecation")
  public void setChangedFast() {
    if (level != null) {
      if (level.hasChunkAt(worldPosition)) {
        level.getChunkAt(worldPosition).setUnsaved(true);
      }
    }
  }
  
  
  /* Syncing */

  /**
   * If true, this TE syncs when {@link net.minecraft.world.level.Level#blockUpdated(BlockPos, Block) is called
   * Syncs data from {@link #saveSynced(CompoundTag, HolderLookup.Provider)}
   */
  protected boolean shouldSyncOnUpdate() {
    return false;
  }

  //? if <1.18 {
  /*/^* Type of the packets of our block entities, outside of those of the game ^/
  public static final int SYNC_TYPE = 255;

  @Override
  @Nullable
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return shouldSyncOnUpdate() ? new ClientboundBlockEntityDataPacket(worldPosition, SYNC_TYPE, getUpdateTag()) : null;
  }
  *///?} else {
  @Override
  @Nullable
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    // number is just used for vanilla, -1 ensures it skips all instanceof checks as its not a vanilla TE
    return shouldSyncOnUpdate() ? ClientboundBlockEntityDataPacket.create(this) : null;
  }
  //?}

  /**
   * Write to NBT that is synced to the client in {@link #getUpdateTag(HolderLookup.Provider)} and in
   * {@link #saveAdditional(CompoundTag, HolderLookup.Provider)}
   * @param nbt        NBT
   * @param registries  Registry access
   */
  protected void saveSynced(CompoundTag nbt, HolderLookup.Provider registries) {}

  //? if >=26.4 {
  /*@Override
  public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
    return getUpdateTag(registries instanceof HolderLookup.Provider lookup ? lookup : slimeknights.mantle.util.RegistryCompat.registryAccess());
  }
  *///?}

  //? if >=1.20.5 {
  /*? if <26.4 {*/@Override/*?}*/
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag nbt = new CompoundTag();
    saveSynced(nbt, registries);
    return nbt;
  }

  //?}

  //? if >=1.21.6 {
  /*// block entities no longer save to a tag, but ours do
  private static final com.mojang.serialization.MapCodec<CompoundTag> TAG_CODEC = com.mojang.serialization.MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

  /^* Saves the data to the tag ^/
  public void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
    saveSynced(nbt, registries);
  }

  /^* Loads the data from the tag ^/
  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {}

  @Override
  protected final void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
    super.saveAdditional(output);
    CompoundTag nbt = new CompoundTag();
    saveAdditional(nbt, level != null ? level.registryAccess() : net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY));
    output.store(TAG_CODEC, nbt);
  }

  @Override
  protected final void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
    super.loadAdditional(input);
    loadAdditional(input.read(TAG_CODEC).orElseGet(CompoundTag::new), /^? if >=26.4 {^//^input.lookup() instanceof HolderLookup.Provider lookup ? lookup : slimeknights.mantle.util.RegistryCompat.registryAccess()^//^?} else {^/input.lookup()/^?}^/);
  }
  *///?} elif >=1.20.5 {
  @Override
  public void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
    super.saveAdditional(nbt, registries);
    saveSynced(nbt, registries);
  }
  //?} else {
  /*private HolderLookup.Provider mantle$registries() {
    return level != null ? level.registryAccess() : slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.defaultRegistryAccess();
  }

  @Override
  public CompoundTag getUpdateTag() {
    //? if <1.18 {
    /^// the position is part of the data
    CompoundTag nbt = super.getUpdateTag();
    ^///?} else
    CompoundTag nbt = new CompoundTag();
    saveSynced(nbt, mantle$registries());
    return nbt;
  }

  //? if <1.18 {
  /^@Override
  public CompoundTag save(CompoundTag nbt) {
    super.save(nbt);
    saveAdditional(nbt, mantle$registries());
    return nbt;
  }
  ^///?} else {
  @Override
  protected void saveAdditional(CompoundTag nbt) {
    saveAdditional(nbt, mantle$registries());
  }
  //?}

  public void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
    //? if >=1.18
    super.saveAdditional(nbt);
    saveSynced(nbt, registries);
  }

  @Override
  public void load(/^? if <1.17 {^//^BlockState state, ^//^?}^/CompoundTag nbt) {
    /^? if <1.17 {^//^this.blockState = state;^//^?}^/
    loadAdditional(nbt, mantle$registries());
  }

  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
    super.load(/^? if <1.17 {^//^blockState, ^//^?}^/nbt);
  }
  *///?}

  //? if >=1.21.5 {
  /*@Override
  public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    if (state.getBlock() instanceof slimeknights.mantle.block.InventoryBlock block) {
      if (level != null) {
        block.onBlockEntityRemoved(state, level, pos, this);
      }
      return;
    }
    super.preRemoveSideEffects(pos, state);
  }
  *///?}
}
