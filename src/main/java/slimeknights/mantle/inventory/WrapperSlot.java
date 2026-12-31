package slimeknights.mantle.inventory;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Used to wrap the slots inside Modules/Subcontainers
 */
public class WrapperSlot extends Slot {

  public final Slot parent;

  public WrapperSlot(Slot slot) {
    super(slot.container, slot.getContainerSlot(), slot.x, slot.y/*? if >=26.4 {*//*, slot.getSection()*//*?}*/);
    this.parent = slot;
  }

  @Override
  public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {
    this.parent.onQuickCraft(oldStack, newStack);
  }

  @Override
  //? if <1.17 {
  /*public ItemStack onTake(Player playerIn, ItemStack stack) {
    return this.parent.onTake(playerIn, stack);
  *///?} else {
  public void onTake(Player playerIn, ItemStack stack) {
    this.parent.onTake(playerIn, stack);
  //?}
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    return this.parent.mayPlace(stack);
  }

  @Override
  public ItemStack getItem() {
    return this.parent.getItem();
  }

  @Override
  public boolean hasItem() {
    return this.parent.hasItem();
  }

  //? if <1.19.4 {
  /*// 1.19.3 has no setByPlayer, vanilla calls set() when the player puts an item, which forwards below
  *///?} else {
  @Override
  public void setByPlayer(ItemStack stack) {
    this.parent.setByPlayer(stack);
  }
  //?}

  //? if >=1.20.2 {
  @Override
  public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
    this.parent.setByPlayer(newStack, oldStack);
  }
  //?}

  @Override
  public void set(ItemStack stack) {
    this.parent.set(stack);
  }

  @Override
  public void setChanged() {
    this.parent.setChanged();
  }

  @Override
  public int getMaxStackSize() {
    return this.parent.getMaxStackSize();
  }

  @Override
  public int getMaxStackSize(ItemStack stack) {
    return this.parent.getMaxStackSize(stack);
  }

  @Override
  public /*? if >=1.21.4 {*//*ResourceLocation*//*?} else {*/Pair<ResourceLocation, ResourceLocation>/*?}*/ getNoItemIcon() {
    return this.parent.getNoItemIcon();
  }

  @Override
  public ItemStack remove(int amount) {
    return this.parent.remove(amount);
  }

  @Override
  public boolean mayPickup(Player playerIn) {
    return this.parent.mayPickup(playerIn);
  }

  @Override
  public boolean isActive() {
    return this.parent.isActive();
  }

  //? if >=1.17 {
  @Override
  public Optional<ItemStack> tryRemove(int pCount, int pDecrement, Player pPlayer) {
    return this.parent.tryRemove(pCount, pDecrement, pPlayer);
  }

  @Override
  public ItemStack safeTake(int pCount, int pDecrement, Player pPlayer) {
    return this.parent.safeTake(pCount, pDecrement, pPlayer);
  }

  @Override
  public ItemStack safeInsert(ItemStack pStack, int pIncrement) {
    return this.parent.safeInsert(pStack, pIncrement);
  }

  @Override
  public boolean allowModification(Player pPlayer) {
    return this.parent.allowModification(pPlayer);
  }
  //?}

  //? if >=1.20 {
  @Override
  public boolean isHighlightable() {
    return this.parent.isHighlightable();
  }
  //?}

  //? if >=1.20.3 {
  @Override
  public boolean isFake() {
    return this.parent.isFake();
  }
  //?}
}
