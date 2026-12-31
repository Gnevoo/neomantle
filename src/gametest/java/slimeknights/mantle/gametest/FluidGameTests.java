package slimeknights.mantle.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
//? if >=1.19
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import slimeknights.mantle.fluid.EntityFluidContact;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import slimeknights.mantle.fluid.transfer.IFluidContainerTransfer.TransferResult;

/** Tests of fluids that are neither water nor lava */
public class FluidGameTests implements FabricGameTest {
  /** Bottom block of the fluid inside the pool */
  private static final BlockPos BOTTOM = new BlockPos(3, 2, 3);
  private static final int DEPTH = 4;

  /** Makes a pool of oil one block wide with glass walls */
  private static void makePool(GameTestHelper helper) {
    for (BlockPos pos : BlockPos.betweenClosed(BOTTOM.offset(-1, -1, -1), BOTTOM.offset(1, DEPTH, 1))) {
      helper.setBlock(pos, Blocks.GLASS);
    }
    for (int i = 0; i < DEPTH; i++) {
      helper.setBlock(BOTTOM.above(i), TestContent.OIL.getBlock());
    }
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
  public void itemsFloat(GameTestHelper helper) {
    makePool(helper);
    ItemEntity item = helper.spawnItem(Items.STICK, BOTTOM);
    double start = item.getY();
    helper.succeedWhen(() -> {
      helper.assertTrue(EntityFluidContact.get(item).isInFluid(), "The item is not in the fluid");
      helper.assertTrue(item.getY() > start + 1, "The item does not float up");
    });
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
  public void entitiesLoseAirAndFire(GameTestHelper helper) {
    makePool(helper);
    Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, BOTTOM);
    cow.setRemainingFireTicks(200);
    helper.succeedWhen(() -> {
      helper.assertFalse(cow.isInWater(), "Oil must not count as water");
      helper.assertTrue(cow.getAirSupply() < cow.getMaxAirSupply(), "The cow does not lose air");
      helper.assertFalse(cow.isOnFire(), "The fluid does not put out the fire");
    });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void bucketsMoveWholeBuckets(GameTestHelper helper) {
    /*? if <1.19 {*//*net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage<FluidVariant> tank = OldChecks.tank(FluidConstants.BUCKET * 2);*//*?} else {*/SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(FluidConstants.BUCKET * 2, () -> {});/*?}*/
    ItemStack bucket = new ItemStack(TestContent.OIL.asItem());
    helper.assertTrue(FluidTransferHelper.isFluidContainer(bucket), "The bucket is not a fluid container");

    TransferResult emptied = FluidTransferHelper.interactWithStack(tank, bucket, TransferDirection.EMPTY_ITEM);
    helper.assertTrue(emptied != null && emptied.stack().getItem() == Items.BUCKET, "The bucket was not emptied");
    helper.assertTrue(tank.amount == FluidConstants.BUCKET && tank.variant.equals(FluidVariant.of(TestContent.OIL.get())), "The tank does not have a bucket of oil");

    TransferResult filled = FluidTransferHelper.interactWithStack(tank, new ItemStack(Items.BUCKET), TransferDirection.FILL_ITEM);
    helper.assertTrue(filled != null && filled.stack().getItem() == TestContent.OIL.asItem(), "The bucket was not filled");
    helper.assertTrue(tank.amount == 0, "The tank kept fluid");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void potionsFillFromDataPack(GameTestHelper helper) {
    // comes from data/mantle/mantle/fluid_transfer
    /*? if <1.19 {*//*net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage<FluidVariant> tank = OldChecks.tank(FluidConstants.BUCKET);*//*?} else {*/SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(FluidConstants.BUCKET, () -> {});/*?}*/
    FluidTransferHelper.fill(tank, new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), null);
    TransferResult filled = FluidTransferHelper.interactWithStack(tank, new ItemStack(Items.GLASS_BOTTLE), TransferDirection.FILL_ITEM);
    helper.assertTrue(filled != null && filled.stack().getItem() == Items.POTION, "The bottle was not filled with water");
    helper.succeed();
  }
}
