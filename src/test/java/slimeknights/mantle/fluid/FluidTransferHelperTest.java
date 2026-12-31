package slimeknights.mantle.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.MinecraftTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the storage methods of {@link FluidTransferHelper}: fill, drain, simulation and transfers. */
public class FluidTransferHelperTest extends MinecraftTest {
  /** Creates an empty tank with a capacity of four buckets */
  private static SingleFluidStorage tank() {
    //? if <1.19 {
    /*return new SingleFluidStorage() {
      @Override
      protected long getCapacity(net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant variant) {
        return FluidConstants.BUCKET * 4;
      }
    };
    *///?} else
    return SingleFluidStorage.withFixedCapacity(FluidConstants.BUCKET * 4, () -> {});
  }

  private static FluidStack water(int amount) {
    return new FluidStack(Fluids.WATER, amount);
  }

  private static FluidStack lava(int amount) {
    return new FluidStack(Fluids.LAVA, amount);
  }

  /** Inserts raw droplets into a tank, bypassing the millibucket rounding of the helper */
  private static void putDroplets(SingleFluidStorage tank, FluidVariant variant, long droplets) {
    try (Transaction transaction = Transaction.openOuter()) {
      assertEquals(droplets, tank.insert(variant, droplets, transaction));
      transaction.commit();
    }
  }

  private static void putWater(SingleFluidStorage tank, int millibuckets) {
    putDroplets(tank, FluidVariant.of(Fluids.WATER), FluidStack.toDroplets(millibuckets));
  }

  @Test
  void fillInsertsMillibucketsAndChangesTank() {
    SingleFluidStorage tank = tank();
    FluidStack fluid = water(1000);

    int filled = FluidTransferHelper.fill(tank, fluid, null);
    assertEquals(1000, filled);
    assertEquals(FluidConstants.BUCKET, tank.getAmount());
    assertEquals(FluidVariant.of(Fluids.WATER), tank.getResource());
    assertEquals(1000, fluid.getAmount());

    assertEquals(500, FluidTransferHelper.fill(tank, water(500), null));
    assertEquals(FluidStack.toDroplets(1500), tank.getAmount());
  }

  @Test
  void fillOverCapacityInsertsOnlyWhatFits() {
    SingleFluidStorage tank = tank();
    putWater(tank, 3000);

    assertEquals(1000, FluidTransferHelper.fill(tank, water(2000), null));
    assertEquals(FluidConstants.BUCKET * 4, tank.getAmount());

    SingleFluidStorage emptyTank = tank();
    assertEquals(4000, FluidTransferHelper.fill(emptyTank, water(5000), null));
    assertEquals(FluidConstants.BUCKET * 4, emptyTank.getAmount());
  }

  @Test
  void simulateFillDoesNotChangeTank() {
    SingleFluidStorage tank = tank();
    putWater(tank, 1000);

    assertEquals(3000, FluidTransferHelper.simulateFill(tank, water(5000), null));
    assertEquals(FluidStack.toDroplets(1000), tank.getAmount());
    assertEquals(FluidVariant.of(Fluids.WATER), tank.getResource());

    SingleFluidStorage emptyTank = tank();
    assertEquals(4000, FluidTransferHelper.simulateFill(emptyTank, water(5000), null));
    assertEquals(0, emptyTank.getAmount());
    assertTrue(emptyTank.isResourceBlank());
  }

  @Test
  void drainRemovesRequestedAmount() {
    SingleFluidStorage tank = tank();
    putWater(tank, 2000);

    FluidStack drained = FluidTransferHelper.drain(tank, water(500), null);
    assertFalse(drained.isEmpty());
    assertSame(Fluids.WATER, drained.getFluid());
    assertEquals(500, drained.getAmount());
    assertEquals(FluidStack.toDroplets(1500), tank.getAmount());

    FluidStack remainder = FluidTransferHelper.drain(tank, water(5000), null);
    assertEquals(1500, remainder.getAmount());
    assertEquals(0, tank.getAmount());
    assertTrue(tank.isResourceBlank());
  }

  @Test
  void drainOfAnotherFluidReturnsEmptyAndChangesNothing() {
    SingleFluidStorage tank = tank();
    putWater(tank, 1000);

    FluidStack drained = FluidTransferHelper.drain(tank, lava(500), null);
    assertTrue(drained.isEmpty());
    assertSame(Fluids.EMPTY, drained.getFluid());
    assertEquals(FluidStack.toDroplets(1000), tank.getAmount());
    assertEquals(FluidVariant.of(Fluids.WATER), tank.getResource());

    assertTrue(FluidTransferHelper.drain(tank, FluidStack.EMPTY, null).isEmpty());
    assertEquals(FluidStack.toDroplets(1000), tank.getAmount());
  }

  @Test
  void getDrainableReturnsContentWithoutChangingTank() {
    SingleFluidStorage tank = tank();
    putWater(tank, 1500);

    FluidStack drainable = FluidTransferHelper.getDrainable(tank, null);
    assertFalse(drainable.isEmpty());
    assertSame(Fluids.WATER, drainable.getFluid());
    assertEquals(1500, drainable.getAmount());
    assertEquals(FluidStack.toDroplets(1500), tank.getAmount());
    assertEquals(FluidVariant.of(Fluids.WATER), tank.getResource());

    SingleFluidStorage emptyTank = tank();
    assertTrue(FluidTransferHelper.getDrainable(emptyTank, null).isEmpty());
  }

  @Test
  void tryTransferMovesAtMostMaxFill() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 2000);

    FluidStack moved = FluidTransferHelper.tryTransfer(input, output, 1000, null);
    assertFalse(moved.isEmpty());
    assertSame(Fluids.WATER, moved.getFluid());
    assertEquals(1000, moved.getAmount());
    assertEquals(FluidStack.toDroplets(1000), input.getAmount());
    assertEquals(FluidStack.toDroplets(1000), output.getAmount());
    assertEquals(FluidStack.toDroplets(2000), input.getAmount() + output.getAmount());
  }

  @Test
  void tryTransferMovesOnlyWhatInputContains() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 3000);

    FluidStack moved = FluidTransferHelper.tryTransfer(input, output, 5000, null);
    assertEquals(3000, moved.getAmount());
    assertEquals(0, input.getAmount());
    assertEquals(FluidStack.toDroplets(3000), output.getAmount());
  }

  @Test
  void tryTransferMovesOnlyWhatOutputHasSpaceFor() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 3000);
    putWater(output, 3500);

    FluidStack moved = FluidTransferHelper.tryTransfer(input, output, 5000, null);
    assertEquals(500, moved.getAmount());
    assertEquals(FluidStack.toDroplets(2500), input.getAmount());
    assertEquals(FluidConstants.BUCKET * 4, output.getAmount());
    assertEquals(FluidStack.toDroplets(6500), input.getAmount() + output.getAmount());
  }

  @Test
  void tryTransferWithFluidStackMovesAtMostGivenAmount() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 2000);

    FluidStack moved = FluidTransferHelper.tryTransfer(input, output, water(700), null);
    assertEquals(700, moved.getAmount());
    assertSame(Fluids.WATER, moved.getFluid());
    assertEquals(FluidStack.toDroplets(1300), input.getAmount());
    assertEquals(FluidStack.toDroplets(700), output.getAmount());
  }

  @Test
  void tryTransferWithFluidMissingInInputMovesNothing() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 2000);

    assertTrue(FluidTransferHelper.tryTransfer(input, output, lava(500), null).isEmpty());
    assertEquals(FluidStack.toDroplets(2000), input.getAmount());
    assertEquals(0, output.getAmount());
    assertTrue(output.isResourceBlank());
  }

  @Test
  void tryTransferIntoOtherFluidMovesNothing() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 2000);
    putDroplets(output, FluidVariant.of(Fluids.LAVA), FluidStack.toDroplets(1000));

    assertTrue(FluidTransferHelper.tryTransfer(input, output, 1000, null).isEmpty());
    assertEquals(FluidStack.toDroplets(2000), input.getAmount());
    assertEquals(FluidStack.toDroplets(1000), output.getAmount());
    assertEquals(FluidVariant.of(Fluids.LAVA), output.getResource());
  }

  @Test
  void tryTransferFromEmptyInputMovesNothing() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();

    assertTrue(FluidTransferHelper.tryTransfer(input, output, 1000, null).isEmpty());
    assertEquals(0, input.getAmount());
    assertEquals(0, output.getAmount());
  }

  @Test
  void drainKeepsRemainderSmallerThanMillibucket() {
    SingleFluidStorage tank = tank();
    putDroplets(tank, FluidVariant.of(Fluids.WATER), 81L * 5 + 40);

    FluidStack drained = FluidTransferHelper.drain(tank, water(1000), null);
    assertEquals(5, drained.getAmount());
    assertSame(Fluids.WATER, drained.getFluid());
    assertEquals(40, tank.getAmount());
    assertEquals(FluidVariant.of(Fluids.WATER), tank.getResource());
  }

  @Test
  void tryTransferKeepsRemainderSmallerThanMillibucket() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putDroplets(input, FluidVariant.of(Fluids.WATER), 81L * 5 + 40);

    FluidStack moved = FluidTransferHelper.tryTransfer(input, output, 1000, null);
    assertEquals(5, moved.getAmount());
    assertEquals(40, input.getAmount());
    assertEquals(405, output.getAmount());
    assertEquals(81L * 5 + 40, input.getAmount() + output.getAmount());
  }

  @Test
  void abortedOuterTransactionLeavesBothTanksUntouched() {
    SingleFluidStorage input = tank();
    SingleFluidStorage output = tank();
    putWater(input, 2000);

    try (Transaction outer = Transaction.openOuter()) {
      FluidStack moved = FluidTransferHelper.tryTransfer(input, output, 1000, outer);
      assertEquals(1000, moved.getAmount());
      assertEquals(FluidStack.toDroplets(1000), input.getAmount());
      assertEquals(FluidStack.toDroplets(1000), output.getAmount());
    }

    assertEquals(FluidStack.toDroplets(2000), input.getAmount());
    assertEquals(0, output.getAmount());
    assertTrue(output.isResourceBlank());

    SingleFluidStorage filledTank = tank();
    try (Transaction outer = Transaction.openOuter()) {
      assertEquals(1000, FluidTransferHelper.fill(filledTank, water(1000), outer));
    }
    assertEquals(0, filledTank.getAmount());
    assertTrue(filledTank.isResourceBlank());
  }
}
