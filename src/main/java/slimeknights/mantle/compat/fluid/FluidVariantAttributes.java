package slimeknights.mantle.compat.fluid;

//? if <1.18.2 {
/*import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Properties of the fluids, as the class that Fabric has since 1.18.2
public final class FluidVariantAttributes {
  public static final int WATER_TEMPERATURE = 300;
  public static final int LAVA_TEMPERATURE = 1300;
  public static final int WATER_VISCOSITY = 1000;
  public static final int LAVA_VISCOSITY = 6000;
  public static final int LAVA_VISCOSITY_NETHER = 2000;

  private static final Map<Fluid, FluidVariantAttributeHandler> HANDLERS = new ConcurrentHashMap<>();
  private static final FluidVariantAttributeHandler DEFAULT = new FluidVariantAttributeHandler() {};

  static {
    FluidVariantAttributeHandler lava = new FluidVariantAttributeHandler() {
      @Override
      public Optional<SoundEvent> getFillSound(FluidVariant variant) {
        return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
      }

      @Override
      public Optional<SoundEvent> getEmptySound(FluidVariant variant) {
        return Optional.of(SoundEvents.BUCKET_EMPTY_LAVA);
      }

      @Override
      public int getTemperature(FluidVariant variant) {
        return LAVA_TEMPERATURE;
      }

      @Override
      public int getViscosity(FluidVariant variant, @Nullable Level level) {
        return level != null && level.dimensionType().ultraWarm() ? LAVA_VISCOSITY_NETHER : LAVA_VISCOSITY;
      }
    };
    register(Fluids.LAVA, lava);
    register(Fluids.FLOWING_LAVA, lava);
  }

  private FluidVariantAttributes() {}

  public static void register(Fluid fluid, FluidVariantAttributeHandler handler) {
    if (HANDLERS.putIfAbsent(fluid, handler) != null) {
      throw new IllegalArgumentException("Duplicate handler for fluid " + fluid);
    }
  }

  @Nullable
  public static FluidVariantAttributeHandler getHandler(Fluid fluid) {
    return HANDLERS.get(fluid);
  }

  public static FluidVariantAttributeHandler getHandlerOrDefault(Fluid fluid) {
    return HANDLERS.getOrDefault(fluid, DEFAULT);
  }

  public static Component getName(FluidVariant variant) {
    return getHandlerOrDefault(variant.getFluid()).getName(variant);
  }

  public static SoundEvent getFillSound(FluidVariant variant) {
    return getHandlerOrDefault(variant.getFluid()).getFillSound(variant)
      //? if >=1.17
      .or(() -> variant.getFluid().getPickupSound())
      .orElse(/^? if <1.17 {^//^variant.getFluid().is(net.minecraft.tags.FluidTags.LAVA) ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL^//^?} else {^/SoundEvents.BUCKET_FILL/^?}^/);
  }

  public static SoundEvent getEmptySound(FluidVariant variant) {
    return getHandlerOrDefault(variant.getFluid()).getEmptySound(variant).orElse(SoundEvents.BUCKET_EMPTY);
  }

  public static int getLuminance(FluidVariant variant) {
    int light = getHandlerOrDefault(variant.getFluid()).getLuminance(variant);
    return light < 0 || light > 15 ? DEFAULT.getLuminance(variant) : light;
  }

  public static int getTemperature(FluidVariant variant) {
    return Math.max(0, getHandlerOrDefault(variant.getFluid()).getTemperature(variant));
  }

  public static int getViscosity(FluidVariant variant, @Nullable Level level) {
    int viscosity = getHandlerOrDefault(variant.getFluid()).getViscosity(variant, level);
    return viscosity <= 0 ? WATER_VISCOSITY : viscosity;
  }

  public static boolean isLighterThanAir(FluidVariant variant) {
    return getHandlerOrDefault(variant.getFluid()).isLighterThanAir(variant);
  }
}
*///?}
