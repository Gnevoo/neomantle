package slimeknights.mantle.fluid;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.MinecraftTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the amount conversions, components, comparison and codecs of {@link FluidStack}. */
public class FluidStackTest extends MinecraftTest {
  private static RegistryOps<JsonElement> jsonOpsWithRegistries() {
    //? if >=1.20.5 {
    return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).createSerializationContext(JsonOps.INSTANCE);
    //?} else {
    /*return RegistryOps.create(JsonOps.INSTANCE, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    *///?}
  }

  @Test
  void toDropletsOfBucketEqualsFluidConstantsBucket() {
    assertEquals(FluidConstants.BUCKET, FluidStack.toDroplets(FluidStack.BUCKET));
    assertEquals(81000L, FluidStack.toDroplets(1000));
    assertEquals(FluidStack.DROPLETS_PER_MB, FluidStack.toDroplets(1));
  }

  @Test
  void fromDropletsRoundsDown() {
    assertEquals(0, FluidStack.fromDroplets(0));
    assertEquals(0, FluidStack.fromDroplets(80));
    assertEquals(1, FluidStack.fromDroplets(81));
    assertEquals(1, FluidStack.fromDroplets(161));
    assertEquals(2, FluidStack.fromDroplets(162));
  }

  @Test
  void fromDropletsOfHugeAmountClampsToIntMax() {
    assertEquals(Integer.MAX_VALUE, FluidStack.fromDroplets(Long.MAX_VALUE));
    assertEquals(Integer.MAX_VALUE, FluidStack.fromDroplets((long)Integer.MAX_VALUE * FluidStack.DROPLETS_PER_MB));
    assertTrue(FluidStack.fromDroplets(Long.MAX_VALUE) > 0);
  }

  @Test
  void stacksWithZeroAmountOrEmptyFluidAreEmpty() {
    FluidStack zeroWater = new FluidStack(Fluids.WATER, 0);
    assertTrue(zeroWater.isEmpty());
    assertSame(Fluids.EMPTY, zeroWater.getFluid());
    assertEquals(0, zeroWater.getAmount());

    assertTrue(FluidStack.EMPTY.isEmpty());
    assertSame(Fluids.EMPTY, FluidStack.EMPTY.getFluid());
    assertEquals(0, FluidStack.EMPTY.getAmount());

    FluidStack emptyFluid = new FluidStack(Fluids.EMPTY, 1000);
    assertTrue(emptyFluid.isEmpty());
    assertSame(Fluids.EMPTY, emptyFluid.getFluid());
    assertEquals(0, emptyFluid.getAmount());
  }

  @Test
  void splitTakesAtMostWhatExistsAndLeavesTheRest() {
    FluidStack stack = new FluidStack(Fluids.WATER, 500);

    FluidStack nothing = stack.split(0);
    assertTrue(nothing.isEmpty());
    assertEquals(500, stack.getAmount());

    FluidStack part = stack.split(200);
    assertFalse(part.isEmpty());
    assertSame(Fluids.WATER, part.getFluid());
    assertEquals(200, part.getAmount());
    assertEquals(300, stack.getAmount());

    FluidStack rest = stack.split(1000);
    assertEquals(300, rest.getAmount());
    assertTrue(stack.isEmpty());
    assertEquals(0, stack.getAmount());
  }

  @Test
  void splitKeepsComponents() {
    FluidStack stack = new FluidStack(Fluids.WATER, 400);
    stack.set(DataComponents.CUSTOM_NAME, Component.literal("x"));

    FluidStack part = stack.split(100);
    assertEquals(100, part.getAmount());
    assertEquals(Component.literal("x"), part.get(DataComponents.CUSTOM_NAME));
    assertEquals(300, stack.getAmount());
    assertEquals(Component.literal("x"), stack.get(DataComponents.CUSTOM_NAME));
  }

  @Test
  void copyIsIndependentFromOriginal() {
    FluidStack original = new FluidStack(Fluids.WATER, 500);
    original.set(DataComponents.CUSTOM_NAME, Component.literal("x"));

    FluidStack copy = original.copy();
    assertEquals(500, copy.getAmount());
    assertSame(Fluids.WATER, copy.getFluid());
    assertEquals(Component.literal("x"), copy.get(DataComponents.CUSTOM_NAME));

    copy.grow(100);
    copy.set(DataComponents.CUSTOM_NAME, Component.literal("y"));
    assertEquals(500, original.getAmount());
    assertEquals(Component.literal("x"), original.get(DataComponents.CUSTOM_NAME));

    original.setAmount(10);
    assertEquals(600, copy.getAmount());
  }

  @Test
  void limitSizeReducesAmountOnlyWhenLarger() {
    FluidStack stack = new FluidStack(Fluids.WATER, 500);
    stack.limitSize(1000);
    assertEquals(500, stack.getAmount());
    stack.limitSize(100);
    assertEquals(100, stack.getAmount());

    FluidStack empty = new FluidStack(Fluids.WATER, 0);
    empty.limitSize(10);
    assertTrue(empty.isEmpty());
    assertEquals(0, empty.getAmount());
  }

  @Test
  void growAndShrinkChangeAmount() {
    FluidStack stack = new FluidStack(Fluids.WATER, 500);
    stack.grow(100);
    assertEquals(600, stack.getAmount());
    stack.shrink(150);
    assertEquals(450, stack.getAmount());
  }

  @Test
  void isSameFluidSameComponentsIgnoresAmountButMatchesDoesNot() {
    FluidStack small = new FluidStack(Fluids.WATER, 500);
    FluidStack large = new FluidStack(Fluids.WATER, 1000);

    assertTrue(FluidStack.isSameFluid(small, large));
    assertTrue(FluidStack.isSameFluidSameComponents(small, large));
    assertFalse(FluidStack.matches(small, large));

    FluidStack largeCopy = large.copy();
    assertTrue(FluidStack.matches(large, largeCopy));
  }

  @Test
  void componentsMakeStacksDiffer() {
    FluidStack plain = new FluidStack(Fluids.WATER, 1000);
    FluidStack named = new FluidStack(Fluids.WATER, 1000);
    named.set(DataComponents.CUSTOM_NAME, Component.literal("x"));

    assertTrue(FluidStack.isSameFluid(plain, named));
    assertFalse(FluidStack.isSameFluidSameComponents(plain, named));
    assertFalse(FluidStack.matches(plain, named));

    FluidStack otherNamed = new FluidStack(Fluids.WATER, 1000);
    otherNamed.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
    assertTrue(FluidStack.isSameFluidSameComponents(named, otherNamed));
    assertTrue(FluidStack.matches(named, otherNamed));
  }

  @Test
  void differentFluidsAndEmptyStacksAreNotSame() {
    FluidStack water = new FluidStack(Fluids.WATER, 1000);
    FluidStack lava = new FluidStack(Fluids.LAVA, 1000);
    assertFalse(FluidStack.isSameFluid(water, lava));
    assertFalse(FluidStack.isSameFluidSameComponents(water, lava));
    assertFalse(FluidStack.matches(water, lava));

    FluidStack empty = new FluidStack(Fluids.WATER, 0);
    assertTrue(FluidStack.isSameFluid(FluidStack.EMPTY, empty));
    assertTrue(FluidStack.isSameFluidSameComponents(FluidStack.EMPTY, empty));
    assertTrue(FluidStack.matches(FluidStack.EMPTY, empty));
    assertFalse(FluidStack.isSameFluid(water, FluidStack.EMPTY));
    assertFalse(FluidStack.matches(water, FluidStack.EMPTY));
  }

  @Test
  void hashFluidAndComponentsIsEqualForSameFluidAndComponents() {
    FluidStack small = new FluidStack(Fluids.WATER, 500);
    FluidStack large = new FluidStack(Fluids.WATER, 1000);
    assertEquals(FluidStack.hashFluidAndComponents(small), FluidStack.hashFluidAndComponents(large));

    FluidStack namedSmall = new FluidStack(Fluids.WATER, 500);
    namedSmall.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
    FluidStack namedLarge = new FluidStack(Fluids.WATER, 1000);
    namedLarge.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
    assertEquals(FluidStack.hashFluidAndComponents(namedSmall), FluidStack.hashFluidAndComponents(namedLarge));

    FluidStack zeroWater = new FluidStack(Fluids.WATER, 0);
    assertEquals(FluidStack.hashFluidAndComponents(FluidStack.EMPTY), FluidStack.hashFluidAndComponents(zeroWater));
  }

  @Test
  void codecRoundTripsWaterStackThroughJson() {
    RegistryOps<JsonElement> ops = jsonOpsWithRegistries();
    FluidStack stack = new FluidStack(Fluids.WATER, 250);

    JsonElement encoded = FluidStack.CODEC.encodeStart(ops, stack).getOrThrow();
    FluidStack decoded = FluidStack.CODEC.parse(ops, encoded).getOrThrow();

    assertFalse(decoded.isEmpty());
    assertSame(Fluids.WATER, decoded.getFluid());
    assertEquals(250, decoded.getAmount());
    assertTrue(FluidStack.matches(stack, decoded));
  }

  @Test
  void codecRoundTripsComponentsThroughJson() {
    RegistryOps<JsonElement> ops = jsonOpsWithRegistries();
    FluidStack stack = new FluidStack(Fluids.WATER, 250);
    stack.set(DataComponents.CUSTOM_NAME, Component.literal("x"));

    JsonElement encoded = FluidStack.CODEC.encodeStart(ops, stack).getOrThrow();
    FluidStack decoded = FluidStack.CODEC.parse(ops, encoded).getOrThrow();

    assertSame(Fluids.WATER, decoded.getFluid());
    assertEquals(250, decoded.getAmount());
    assertEquals(Component.literal("x"), decoded.get(DataComponents.CUSTOM_NAME));
    assertTrue(FluidStack.isSameFluidSameComponents(stack, decoded));
  }

  @Test
  void optionalCodecRoundTripsEmptyStack() {
    RegistryOps<JsonElement> ops = jsonOpsWithRegistries();
    JsonElement encoded = FluidStack.OPTIONAL_CODEC.encodeStart(ops, FluidStack.EMPTY).getOrThrow();
    FluidStack decoded = FluidStack.OPTIONAL_CODEC.parse(ops, encoded).getOrThrow();
    assertTrue(decoded.isEmpty());
    assertSame(FluidStack.EMPTY, decoded);
  }

  @Test
  void variantRoundTripKeepsComponents() {
    FluidStack stack = new FluidStack(Fluids.WATER, 250);
    stack.set(DataComponents.CUSTOM_NAME, Component.literal("x"));

    FluidVariant variant = stack.toVariant();
    assertFalse(variant.isBlank());
    assertSame(Fluids.WATER, variant.getFluid());

    FluidStack restored = FluidStack.of(variant, 250);
    assertEquals(250, restored.getAmount());
    assertSame(Fluids.WATER, restored.getFluid());
    assertEquals(Component.literal("x"), restored.get(DataComponents.CUSTOM_NAME));
    assertEquals(variant, restored.toVariant());
    assertTrue(FluidStack.isSameFluidSameComponents(stack, restored));
  }

  @Test
  void blankVariantAndEmptyStackMapToEachOther() {
    assertTrue(FluidStack.EMPTY.toVariant().isBlank());
    assertEquals(FluidVariant.blank(), FluidStack.EMPTY.toVariant());
    assertTrue(FluidStack.of(FluidVariant.blank(), 1000).isEmpty());
    assertTrue(FluidStack.of(FluidVariant.of(Fluids.WATER), 0).isEmpty());

    FluidStack restored = FluidStack.of(FluidVariant.of(Fluids.WATER), 400);
    assertEquals(400, restored.getAmount());
    assertSame(Fluids.WATER, restored.getFluid());
  }
}
