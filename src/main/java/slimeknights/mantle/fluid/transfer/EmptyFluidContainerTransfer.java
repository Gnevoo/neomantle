package slimeknights.mantle.fluid.transfer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.recipe.helper.FluidOutput;
import slimeknights.mantle.recipe.helper.ItemOutput;

import java.lang.reflect.Type;
import java.util.function.Consumer;

/** Fluid transfer info that empties a fluid from an item */
@RequiredArgsConstructor
public class EmptyFluidContainerTransfer implements IFluidContainerTransfer {
  public static final ResourceLocation ID = Mantle.getResource("empty_item");

  protected final Ingredient input;
  protected final ItemOutput result;
  protected final FluidOutput fluid;

  @Override
  public void addRepresentativeItems(Consumer<Item> consumer) {
    for (ItemStack stack : input.getItems()) {
      consumer.accept(stack.getItem());
    }
  }

  @Override
  public boolean matches(ItemStack stack, FluidStack fluid) {
    return input.test(stack);
  }

  /** Gets the contained fluid in the given stack */
  protected FluidStack getFluid(ItemStack stack) {
    return fluid.get();
  }

  @Nullable
  @Override
  public TransferResult transfer(ItemStack stack, FluidStack fluid, Storage<FluidVariant> tank, TransferDirection direction) {
    if (!direction.canEmpty()) {
      return null;
    }
    // must empty the whole item
    FluidStack contained = getFluid(stack);
    try (Transaction transaction = Transaction.openOuter()) {
      if (contained.isEmpty() || FluidTransferHelper.fill(tank, contained, transaction) != contained.getAmount()) {
        return null;
      }
      transaction.commit();
    }
    return new TransferResult(result.copy(), contained, false);
  }

  @Override
  public JsonObject serialize(JsonSerializationContext context) {
    JsonObject json = new JsonObject();
    json.addProperty("type", ID.toString());
    json.add("input", IngredientLoadable.DISALLOW_EMPTY.serialize(input));
    if (!result.isEmpty()) {
      json.add("result", result.serialize(false));
    }
    JsonObject fluidJson = new JsonObject();
    FluidOutput.Loadable.REQUIRED.serialize(fluid, fluidJson);
    json.add("fluid", fluidJson);
    return json;
  }

  /** Unique loader instance */
  public static final JsonDeserializer<EmptyFluidContainerTransfer> DESERIALIZER = new Deserializer<>(EmptyFluidContainerTransfer::new);

  /** Gets the result for the fluid transfer. */
  static ItemOutput getResult(JsonObject json) {
    String key = "result";
    if (!json.has(key) && json.has("filled")) {
      Mantle.logger.warn("Using deprecated field 'filled' for fluid container transfer, use 'result' instead.");
      key = "filled";
    }
    return ItemOutput.Loadable.OPTIONAL_ITEM.getOrEmpty(json, key);
  }

  /**
   * Generic deserializer
   */
  public record Deserializer<T extends EmptyFluidContainerTransfer>(TriFunction<Ingredient,ItemOutput,FluidOutput,T> factory) implements JsonDeserializer<T> {
    @Override
    public T deserialize(JsonElement element, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      JsonObject json = element.getAsJsonObject();
      Ingredient input = IngredientLoadable.DISALLOW_EMPTY.getIfPresent(json, "input");
      ItemOutput result = getResult(json);
      FluidOutput fluid = FluidOutput.Loadable.REQUIRED.getIfPresent(json, "fluid");
      return factory.apply(input, result, fluid);
    }
  }
}
