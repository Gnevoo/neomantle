package slimeknights.mantle.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import slimeknights.mantle.block.entity.InventoryBlockEntity;
import slimeknights.mantle.inventory.MultiModuleContainerMenu;

/** Tests of the inventories of blocks and their menus */
public class InventoryGameTests implements FabricGameTest {
  /** Block entity with nothing but an inventory */
  private static class TestBlockEntity extends InventoryBlockEntity {
    private TestBlockEntity() {
      super(/*? if >=26.2 {*//*net.minecraft.world.level.block.entity.BlockEntityTypes*//*?} else {*/BlockEntityType/*?}*/.CHEST, BlockPos.ZERO, Blocks.CHEST.defaultBlockState(), Component.literal("test"), false, 3);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return null;
    }
  }

  /** Menu with a single slot */
  private static class TestModule extends AbstractContainerMenu {
    private TestModule(Container container) {
      super(null, 0);
      this.addSlot(new Slot(container, 0, 0, 0/*? if >=26.4 {*//*, Slot.Section.CONTAINER*//*?}*/));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
      return true;
    }
  }

  /** Menu with a module for each container, and the last container as the inventory of the player */
  private static class TestMenu extends MultiModuleContainerMenu<BlockEntity> {
    private TestMenu(Container player, Container... modules) {
      super(null, 0, null, null);
      for (Container module : modules) {
        this.addSubContainer(new TestModule(module), false);
      }
      this.addSlot(new Slot(player, 0, 0, 0/*? if >=26.4 {*//*, Slot.Section.CONTAINER*//*?}*/));
      this.playerInventoryStart = this.slots.size() - 1;
    }
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void readingReplacesTheInventory(GameTestHelper helper) {
    HolderLookup.Provider registries = helper.getLevel().registryAccess();
    TestBlockEntity saved = new TestBlockEntity();
    saved.setItem(1, new ItemStack(Items.EMERALD));
    CompoundTag tag = new CompoundTag();
    saved.writeInventoryToNBT(tag, registries);

    TestBlockEntity loaded = new TestBlockEntity();
    loaded.setItem(0, new ItemStack(Items.DIAMOND));
    loaded.readInventoryFromNBT(new CompoundTag(), registries);
    helper.assertTrue(loaded.getItem(0).getItem() == Items.DIAMOND, "A tag without items cleared the inventory");
    loaded.readInventoryFromNBT(tag, registries);
    helper.assertTrue(loaded.getItem(0).isEmpty(), "The old item is still there");
    helper.assertTrue(loaded.getItem(1).getItem() == Items.EMERALD, "The saved item was not read");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void shiftClickTriesEveryModule(GameTestHelper helper) {
    SimpleContainer full = new SimpleContainer(new ItemStack(Items.STONE, 64));
    SimpleContainer empty = new SimpleContainer(1);
    SimpleContainer player = new SimpleContainer(new ItemStack(Items.DIAMOND, 5));
    TestMenu menu = new TestMenu(player, full, empty);
    menu.quickMoveStack(null, 2);
    helper.assertTrue(player.getItem(0).isEmpty(), "The item did not move");
    helper.assertTrue(empty.getItem(0).getCount() == 5, "The second module has " + empty.getItem(0).getCount() + " diamonds");
    helper.succeed();
  }
}
