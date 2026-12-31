package slimeknights.mantle.compat.fluid;

//? if <1.18.2 {
/*import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.Optional;

// Properties of a fluid, as the interface that Fabric has since 1.18.2
public interface FluidVariantAttributeHandler {
  default Component getName(FluidVariant variant) {
    return variant.getFluid().defaultFluidState().createLegacyBlock().getBlock().getName();
  }

  default Optional<SoundEvent> getFillSound(FluidVariant variant) {
    return Optional.empty();
  }

  default Optional<SoundEvent> getEmptySound(FluidVariant variant) {
    return Optional.empty();
  }

  default int getLuminance(FluidVariant variant) {
    return variant.getFluid().defaultFluidState().createLegacyBlock().getLightEmission();
  }

  default int getTemperature(FluidVariant variant) {
    return FluidVariantAttributes.WATER_TEMPERATURE;
  }

  default int getViscosity(FluidVariant variant, @Nullable Level level) {
    return FluidVariantAttributes.WATER_VISCOSITY;
  }

  default boolean isLighterThanAir(FluidVariant variant) {
    return false;
  }
}
*///?}
