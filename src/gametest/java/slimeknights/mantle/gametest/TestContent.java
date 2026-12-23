package slimeknights.mantle.gametest;

import net.fabricmc.api.ModInitializer;
import net.minecraft.world.level.material.MapColor;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.mantle.fluid.MantleFlowingFluid;
import slimeknights.mantle.registration.ModRegistrar;
import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.object.FlowingFluidObject;

/** Content for the features that Mantle offers but does not use itself */
public class TestContent implements ModInitializer {
  static final String MOD_ID = "mantle-gametest";
  private static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(MOD_ID);

  /** Fluid outside the water tag */
  static final FlowingFluidObject<MantleFlowingFluid> OIL = FLUIDS.register("oil")
    .type(FluidAttributes.Properties.create().canExtinguish(true))
    .bucket().block(MapColor.COLOR_BLACK, 0).flowing();

  @Override
  public void onInitialize() {
    ModRegistrar.of(MOD_ID).registerAll();
  }
}
