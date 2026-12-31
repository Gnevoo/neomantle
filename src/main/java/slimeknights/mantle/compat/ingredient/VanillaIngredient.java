package slimeknights.mantle.compat.ingredient;

//? if <1.19 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

// Custom ingredient in the class that the recipes of Minecraft use, with the format of the Fabric API
public final class VanillaIngredient extends Ingredient {
  public static final String TYPE_KEY = "fabric:type";
  public static final int PACKET_MARKER = -1;
  static final Map<ResourceLocation,CustomIngredientSerializer<?>> SERIALIZERS = new ConcurrentHashMap<>();

  private final CustomIngredient custom;

  VanillaIngredient(CustomIngredient custom) {
    super(Stream.empty());
    this.custom = custom;
  }

  // Gets the custom ingredient, or null if it is a normal one
  @Nullable
  public static CustomIngredient getCustom(Ingredient ingredient) {
    return ingredient instanceof VanillaIngredient vanilla ? vanilla.custom : null;
  }

  // Checks if the item is not enough to know if a stack matches
  public static boolean requiresTesting(Ingredient ingredient) {
    return ingredient instanceof VanillaIngredient vanilla && vanilla.custom.requiresTesting();
  }

  public static Ingredient read(JsonObject json) {
    ResourceLocation type = new ResourceLocation(GsonHelper.getAsString(json, TYPE_KEY));
    CustomIngredientSerializer<?> serializer = CustomIngredientSerializer.get(type);
    if (serializer == null) {
      throw new IllegalArgumentException("Unknown custom ingredient type: " + type);
    }
    return serializer.read(json).toVanilla();
  }

  public static Ingredient read(FriendlyByteBuf buffer) {
    ResourceLocation type = buffer.readResourceLocation();
    CustomIngredientSerializer<?> serializer = CustomIngredientSerializer.get(type);
    if (serializer == null) {
      throw new IllegalArgumentException("Cannot read custom ingredient of unknown type " + type);
    }
    return serializer.read(buffer).toVanilla();
  }

  @Override
  public ItemStack[] getItems() {
    if (this.itemStacks == null) {
      this.itemStacks = this.custom.getMatchingStacks().toArray(ItemStack[]::new);
    }
    return this.itemStacks;
  }

  @Override
  public void dissolve() {
    getItems();
  }

  @Override
  public boolean test(@Nullable ItemStack stack) {
    return stack != null && this.custom.test(stack);
  }

  @Override
  public boolean isEmpty() {
    // the stacks may depend on tags that are not loaded yet, so do not look for them here
    return this.itemStacks != null && this.itemStacks.length == 0;
  }

  @SuppressWarnings("unchecked")
  @Override
  public void toNetwork(FriendlyByteBuf buffer) {
    CustomIngredientSerializer<CustomIngredient> serializer = (CustomIngredientSerializer<CustomIngredient>) this.custom.getSerializer();
    buffer.writeVarInt(PACKET_MARKER);
    buffer.writeResourceLocation(serializer.getIdentifier());
    serializer.write(buffer, this.custom);
  }

  @SuppressWarnings("unchecked")
  @Override
  public JsonElement toJson() {
    CustomIngredientSerializer<CustomIngredient> serializer = (CustomIngredientSerializer<CustomIngredient>) this.custom.getSerializer();
    JsonObject json = new JsonObject();
    json.addProperty(TYPE_KEY, serializer.getIdentifier().toString());
    serializer.write(json, this.custom);
    return json;
  }
}
*///?}
