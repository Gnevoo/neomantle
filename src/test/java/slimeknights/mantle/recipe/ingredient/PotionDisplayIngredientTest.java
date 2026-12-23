package slimeknights.mantle.recipe.ingredient;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;
import slimeknights.mantle.MinecraftTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PotionDisplayIngredientTest extends MinecraftTest {
  /** The item used to be sent once per potion, so the client showed every potion many times */
  @Test
  void network_sendsEachItemOnce() {
    PotionDisplayIngredient ingredient = PotionDisplayIngredient.of(Items.TIPPED_ARROW, Items.POTION);
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    PotionDisplayIngredient.LOADABLE.encode(buffer, ingredient);
    PotionDisplayIngredient decoded = PotionDisplayIngredient.LOADABLE.decode(buffer);
    assertEquals(List.of(Items.TIPPED_ARROW, Items.POTION), decoded.getItemList());
    assertEquals(ingredient.getMatchingStacks().size(), decoded.getMatchingStacks().size());
  }
}
