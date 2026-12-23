package slimeknights.mantle.recipe.ingredient;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.MinecraftTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FluidIngredientTest extends MinecraftTest {
  /** Sends the ingredient over the network */
  private static FluidIngredient send(FluidIngredient ingredient) {
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    FluidIngredient.LOADABLE.encode(buffer, ingredient);
    FluidIngredient decoded = FluidIngredient.LOADABLE.decode(buffer);
    assertEquals(0, buffer.readableBytes());
    return decoded;
  }

  /** Recipes compare with the empty instance */
  @Test
  void network_emptyStaysEmpty() {
    assertSame(FluidIngredient.EMPTY, send(FluidIngredient.EMPTY));
  }

  @Test
  void network_keepsAllFluids() {
    FluidIngredient decoded = send(FluidIngredient.of(FluidIngredient.of(Fluids.WATER, 100), FluidIngredient.of(Fluids.LAVA, 200)));
    assertTrue(decoded.test(Fluids.WATER));
    assertTrue(decoded.test(Fluids.LAVA));
    assertFalse(decoded.test(Fluids.EMPTY));
    assertEquals(100, decoded.getAmount(Fluids.WATER));
    assertEquals(200, decoded.getAmount(Fluids.LAVA));
    assertEquals(2, decoded.getFluids().size());
  }
}
