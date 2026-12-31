package slimeknights.mantle.inventory;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.block.entity.MantleBlockEntity;

/** Container with a single slot inside a block entity */
@SuppressWarnings("unused")
@RequiredArgsConstructor
public abstract class SingleItemContainer<T extends MantleBlockEntity> implements Container {
  protected final T parent;
  @Getter
  private final int maxStackSize;

  /** Current item in this slot */
  @Getter
  private ItemStack stack = ItemStack.EMPTY;

  /** Sets the stack in this slot */
  public void setStack(ItemStack newStack) {
    this.stack = newStack;
    setChanged();
  }

  /** Checks if the given stack is valid for this slot */
  protected abstract boolean isItemValid(ItemStack stack);


  /* Container */

  @Override
  public int getContainerSize() {
    return 1;
  }

  @Override
  public boolean isEmpty() {
    return stack.isEmpty();
  }

  @Override
  public ItemStack getItem(int slot) {
    return slot == 0 ? stack : ItemStack.EMPTY;
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    if (slot == 0) {
      setStack(stack);
    }
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (slot != 0 || amount <= 0 || stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    ItemStack remaining = stack.copy();
    ItemStack removed = remaining.split(amount);
    setStack(remaining);
    return removed;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    if (slot != 0) {
      return ItemStack.EMPTY;
    }
    ItemStack removed = stack;
    this.stack = ItemStack.EMPTY;
    return removed;
  }

  @Override
  public void clearContent() {
    setStack(ItemStack.EMPTY);
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    return slot == 0 && isItemValid(stack);
  }

  @Override
  public boolean stillValid(Player player) {
    //? if <1.19.4 {
    /*net.minecraft.world.level.Level level = parent.getLevel();
    net.minecraft.core.BlockPos pos = parent.getBlockPos();
    if (level == null) {
      return false;
    }
    return level.getBlockEntity(pos) == parent && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    *///?} else {
    return Container.stillValidBlockEntity(parent, player);
    //?}
  }

  @Override
  public void setChanged() {
    parent.setChangedFast();
  }


  /* NBT */

  /** Writes this container to NBT */
  public CompoundTag writeToNBT(HolderLookup.Provider registries) {
    //? if >=1.21.6 {
    /*return stack.isEmpty() ? new CompoundTag() : (CompoundTag)slimeknights.mantle.util.NbtCompat.save(registries, stack, new CompoundTag());
    *///?} elif >=1.20.5 {
    return stack.isEmpty() ? new CompoundTag() : (CompoundTag)stack.save(registries, new CompoundTag());
    //?} else {
    /*return stack.isEmpty() ? new CompoundTag() : stack.save(new CompoundTag());
    *///?}
  }

  /** Reads this container from NBT */
  public void readFromNBT(CompoundTag nbt, HolderLookup.Provider registries) {
    //? if >=1.20.5 {
    stack = ItemStack.parseOptional(registries, nbt);
    //?} else {
    /*stack = nbt.isEmpty() ? ItemStack.EMPTY : ItemStack.of(nbt);
    *///?}
  }
}
