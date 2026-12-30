package slimeknights.mantle.recipe.helper;

//? if >=1.21.2 {
/*import com.google.common.collect.MapMaker;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.util.RegistryCompat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/^* What {@link Ingredient} could do before Minecraft 1.21.2: be empty, be made from stacks and list the stacks it shows ^/
public final class IngredientHelper {
  private static final Map<Ingredient,ItemStack[]> ITEMS = new MapMaker().weakKeys().makeMap();
  private static final ItemStack[] NO_ITEMS = {};
  /^* Ingredient that only matches an empty stack ^/
  public static final Ingredient EMPTY = Empty.INSTANCE.toVanilla();

  private IngredientHelper() {}

  public static boolean isEmpty(Ingredient ingredient) {
    return ingredient.getCustomIngredient() instanceof Empty;
  }

  /^* Turns JSON for older versions, such as {@code {"tag": "c:ingots"}}, into the current format ^/
  public static JsonElement fixJson(JsonElement element) {
    if (element.isJsonArray()) {
      JsonArray array = new JsonArray();
      boolean onlyItems = true;
      for (JsonElement child : element.getAsJsonArray()) {
        JsonElement fixed = fixJson(child);
        onlyItems &= fixed.isJsonPrimitive() && !fixed.getAsString().startsWith("#");
        array.add(fixed);
      }
      if (array.size() == 1) {
        return array.get(0);
      }
      if (onlyItems && !array.isEmpty()) {
        return array;
      }
      JsonObject any = new JsonObject();
      any.addProperty("fabric:type", array.isEmpty() ? Empty.ID.toString() : "fabric:any");
      if (!array.isEmpty()) {
        any.add("ingredients", array);
      }
      return any;
    }
    if (element.isJsonObject()) {
      JsonObject json = element.getAsJsonObject();
      // other keys may belong to the object holding the ingredient
      if (!json.has("fabric:type")) {
        if (json.has("item")) {
          return json.get("item");
        }
        if (json.has("tag")) {
          return new JsonPrimitive("#" + json.get("tag").getAsString());
        }
      } else {
        JsonObject fixed = new JsonObject();
        for (Map.Entry<String,JsonElement> entry : json.entrySet()) {
          fixed.add(entry.getKey(), switch (entry.getKey()) {
            case "base", "subtracted", "ingredient" -> fixJson(entry.getValue());
            case "ingredients" -> {
              JsonArray array = new JsonArray();
              entry.getValue().getAsJsonArray().forEach(child -> array.add(fixJson(child)));
              yield array;
            }
            default -> entry.getValue();
          });
        }
        return fixed;
      }
    }
    return element;
  }

  /^* Codec that also reads the format of older versions ^/
  public static final Codec<Ingredient> CODEC = Codec.of(Ingredient.CODEC, new Decoder<>() {
    @SuppressWarnings("unchecked")
    @Override
    public <T> DataResult<Pair<Ingredient,T>> decode(DynamicOps<T> ops, T input) {
      return Ingredient.CODEC.decode(ops, input instanceof JsonElement json ? (T) fixJson(json) : input);
    }
  });

  /^* Creates an ingredient for a tag, that may be empty or not loaded ^/
  public static Ingredient of(TagKey<Item> tag) {
    return Ingredient.of(RegistryCompat.ITEMS.getOrThrow(tag));
  }

  public static Ingredient of(ItemStack... stacks) {
    return stacks.length == 0 ? EMPTY : Ingredient.of(Arrays.stream(stacks).map(ItemStack::getItem));
  }

  public static Ingredient of(ItemLike... items) {
    return items.length == 0 ? EMPTY : Ingredient.of(items);
  }

  /^* Gets the stacks to show for the ingredient, the same array until tags change ^/
  public static ItemStack[] getItems(Ingredient ingredient) {
    if (isEmpty(ingredient)) {
      return NO_ITEMS;
    }
    return ITEMS.computeIfAbsent(ingredient, key -> {
      if (key.getCustomIngredient() instanceof StackIngredient custom) {
        return custom.getMatchingStacks().toArray(ItemStack[]::new);
      }
      // tags may contain air when a mod adds a block without an item
      return key.items()/^? if >=1.21.4 {^//^^//^?} else {^/.stream()/^?}^/.map(ItemStack::new).filter(stack -> !stack.isEmpty()).toArray(ItemStack[]::new);
    });
  }

  /^* Forgets the stacks of all ingredients, called when tags change ^/
  public static void invalidate() {
    ITEMS.clear();
  }

  /^* Custom ingredient that shows stacks with components ^/
  public interface StackIngredient extends CustomIngredient {
    List<ItemStack> getMatchingStacks();

    @Override
    default /^? if >=1.21.4 {^//^java.util.stream.Stream^//^?} else {^/List/^?}^/<Holder<Item>> getMatchingItems() {
      return getMatchingStacks().stream().map(ItemStack::getItemHolder).distinct()/^? if >=1.21.4 {^//^^//^?} else {^/.toList()/^?}^/;
    }

    @Override
    default SlotDisplay toDisplay() {
      return new SlotDisplay.Composite(getMatchingStacks().stream().<SlotDisplay>map(/^? if >=26.1 {^//^stack -> new SlotDisplay.ItemStackSlotDisplay(net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(stack))^//^?} else {^/SlotDisplay.ItemStackSlotDisplay::new/^?}^/).toList());
    }
  }

  /^* Ingredient that only matches an empty stack ^/
  public enum Empty implements CustomIngredient {
    INSTANCE;

    public static final ResourceLocation ID = Mantle.getResource("empty");
    public static final CustomIngredientSerializer<Empty> SERIALIZER = new CustomIngredientSerializer<>() {
      @Override
      public ResourceLocation getIdentifier() {
        return ID;
      }

      @Override
      public MapCodec<Empty> getCodec() {
        return MapCodec.unit(INSTANCE);
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf,Empty> getPacketCodec() {
        return StreamCodec.unit(INSTANCE);
      }
    };

    @Override
    public boolean test(ItemStack stack) {
      return stack.isEmpty();
    }

    @Override
    public /^? if >=1.21.4 {^//^java.util.stream.Stream^//^?} else {^/List/^?}^/<Holder<Item>> getMatchingItems() {
      return /^? if >=1.21.4 {^//^java.util.stream.Stream^//^?} else {^/List/^?}^/.of();
    }

    @Override
    public boolean requiresTesting() {
      return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
      return SERIALIZER;
    }

    @Override
    public SlotDisplay toDisplay() {
      return SlotDisplay.Empty.INSTANCE;
    }
  }
}
*///?}
