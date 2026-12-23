package slimeknights.mantle.fluid;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathType;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Properties of a fluid: those the transfer API shares with other mods, plus how entities behave inside the fluid.
 * The still and the flowing fluid share the same instance.
 * Extend to make a property depend on the components of the fluid or on the entity.
 */
public class FluidAttributes implements FluidVariantAttributeHandler {
  @Nullable
  private final String descriptionId;
  private final int temperature;
  private final int viscosity;
  private final int lightLevel;
  private final boolean lighterThanAir;
  private final SoundEvent fillSound;
  private final SoundEvent emptySound;
  /** Speed the current pushes entities with, 0 to not push */
  @Getter
  private final double motionScale;
  /** Multiplier for the fall distance of entities inside the fluid */
  @Getter
  private final float fallDistanceModifier;
  private final boolean canSwim;
  private final boolean canDrown;
  private final boolean canExtinguish;
  private final boolean canConvertToSource;
  /** Path type of the fluid for mobs, null to use the default of the block */
  @Getter @Nullable
  private final PathType pathType;

  public FluidAttributes(Properties properties) {
    this.descriptionId = properties.descriptionId;
    this.temperature = properties.temperature;
    this.viscosity = properties.viscosity;
    this.lightLevel = properties.lightLevel;
    this.lighterThanAir = properties.density < 0;
    this.fillSound = properties.fillSound;
    this.emptySound = properties.emptySound;
    this.motionScale = properties.motionScale;
    this.fallDistanceModifier = properties.fallDistanceModifier;
    this.canSwim = properties.canSwim;
    this.canDrown = properties.canDrown;
    this.canExtinguish = properties.canExtinguish;
    this.canConvertToSource = properties.canConvertToSource;
    this.pathType = properties.pathType;
  }

  /** Gets the attributes of a fluid, or null if the fluid does not use this class, as vanilla fluids */
  @Nullable
  public static FluidAttributes get(Fluid fluid) {
    return FluidVariantAttributes.getHandler(fluid) instanceof FluidAttributes attributes ? attributes : null;
  }


  /* Shared with other mods */

  /** Gets the translation key for the given fluid */
  public String getDescriptionId(FluidVariant variant) {
    return descriptionId != null ? descriptionId : Util.makeDescriptionId("fluid_type", BuiltInRegistries.FLUID.getKey(variant.getFluid()));
  }

  @Override
  public Component getName(FluidVariant variant) {
    return Component.translatable(getDescriptionId(variant));
  }

  @Override
  public Optional<SoundEvent> getFillSound(FluidVariant variant) {
    return Optional.of(fillSound);
  }

  @Override
  public Optional<SoundEvent> getEmptySound(FluidVariant variant) {
    return Optional.of(emptySound);
  }

  @Override
  public int getLuminance(FluidVariant variant) {
    return lightLevel;
  }

  @Override
  public int getTemperature(FluidVariant variant) {
    return temperature;
  }

  @Override
  public int getViscosity(FluidVariant variant, @Nullable Level level) {
    return viscosity;
  }

  @Override
  public boolean isLighterThanAir(FluidVariant variant) {
    return lighterThanAir;
  }


  /* Entities and world */

  /** Checks if entities can swim in the fluid */
  public boolean canSwimIn(LivingEntity entity) {
    return canSwim;
  }

  /** Checks if the given entity loses air with its eyes in the fluid */
  public boolean canDrownIn(LivingEntity entity) {
    return canDrown;
  }

  /** Checks if the fluid puts out burning entities */
  public boolean canExtinguish() {
    return canExtinguish;
  }

  /** Checks if two still blocks make a third one, like water */
  public boolean canConvertToSource() {
    return canConvertToSource;
  }

  /** Values to create the attributes. Defaults are those of a fluid as light and cold as water. */
  @Setter
  @Accessors(fluent = true)
  public static class Properties {
    /** Translation key, if unset is based on the ID of the fluid */
    @Nullable
    private String descriptionId;
    /** Temperature in kelvin */
    private int temperature = FluidConstants.WATER_TEMPERATURE;
    /** Density in kg/m^3, the fluid rises instead of falling if negative */
    private int density = 1000;
    /** Viscosity as defined by {@link FluidConstants#WATER_VISCOSITY} */
    private int viscosity = FluidConstants.WATER_VISCOSITY;
    /** Light emitted from 0 to 15 */
    private int lightLevel = 0;
    private SoundEvent fillSound = SoundEvents.BUCKET_FILL;
    private SoundEvent emptySound = SoundEvents.BUCKET_EMPTY;
    private double motionScale = 0.014;
    private float fallDistanceModifier = 0.5f;
    private boolean canSwim = true;
    private boolean canDrown = true;
    private boolean canExtinguish = false;
    private boolean canConvertToSource = false;
    @Nullable
    private PathType pathType = PathType.WATER;

    private Properties() {}

    public static Properties create() {
      return new Properties();
    }
  }
}
