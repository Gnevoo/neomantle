package slimeknights.mantle.compat.ingredient;

//? if <1.19 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// The ingredient types that come with the Fabric API since 1.19
public final class DefaultCustomIngredients {
  private DefaultCustomIngredients() {}

  // Registers the types
  public static void init() {
    CustomIngredientSerializer.register(ListIngredient.ALL);
    CustomIngredientSerializer.register(ListIngredient.ANY);
    CustomIngredientSerializer.register(DifferenceIngredient.SERIALIZER);
    CustomIngredientSerializer.register(NbtIngredient.SERIALIZER);
  }

  public static Ingredient all(Ingredient... ingredients) {
    return new ListIngredient(ListIngredient.ALL, List.of(ingredients)).toVanilla();
  }

  public static Ingredient any(Ingredient... ingredients) {
    return new ListIngredient(ListIngredient.ANY, List.of(ingredients)).toVanilla();
  }

  public static Ingredient difference(Ingredient base, Ingredient subtracted) {
    return new DifferenceIngredient(base, subtracted).toVanilla();
  }

  public static Ingredient nbt(Ingredient base, @Nullable CompoundTag nbt, boolean strict) {
    return new NbtIngredient(base, nbt, strict).toVanilla();
  }

  public static Ingredient nbt(ItemStack stack, boolean strict) {
    return nbt(Ingredient.of(stack.getItem()), stack.getTag(), strict);
  }

  // Matches every ingredient of a list, or any of them
  private record ListIngredient(ListSerializer serializer, List<Ingredient> ingredients) implements CustomIngredient {
    static final ListSerializer ALL = new ListSerializer(new ResourceLocation("fabric", "all"));
    static final ListSerializer ANY = new ListSerializer(new ResourceLocation("fabric", "any"));

    private ListIngredient {
      if (ingredients.isEmpty()) {
        throw new IllegalArgumentException("ALL or ANY ingredient must have at least one sub-ingredient");
      }
    }

    @Override
    public boolean test(ItemStack stack) {
      return serializer == ALL
        ? ingredients.stream().allMatch(ingredient -> ingredient.test(stack))
        : ingredients.stream().anyMatch(ingredient -> ingredient.test(stack));
    }

    @Override
    public List<ItemStack> getMatchingStacks() {
      List<ItemStack> stacks = new ArrayList<>(List.of(ingredients.get(0).getItems()));
      for (Ingredient ingredient : ingredients.subList(1, ingredients.size())) {
        if (serializer == ALL) {
          stacks.removeIf(stack -> !ingredient.test(stack));
        } else {
          stacks.addAll(List.of(ingredient.getItems()));
        }
      }
      return stacks;
    }

    @Override
    public boolean requiresTesting() {
      return ingredients.stream().anyMatch(VanillaIngredient::requiresTesting);
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
      return serializer;
    }
  }

  private record ListSerializer(ResourceLocation id) implements CustomIngredientSerializer<ListIngredient> {
    @Override
    public ResourceLocation getIdentifier() {
      return id;
    }

    @Override
    public ListIngredient read(JsonObject json) {
      List<Ingredient> ingredients = new ArrayList<>();
      for (JsonElement element : GsonHelper.getAsJsonArray(json, "ingredients")) {
        ingredients.add(Ingredient.fromJson(element));
      }
      return new ListIngredient(this, ingredients);
    }

    @Override
    public void write(JsonObject json, ListIngredient ingredient) {
      JsonArray array = new JsonArray();
      ingredient.ingredients.forEach(value -> array.add(value.toJson()));
      json.add("ingredients", array);
    }

    @Override
    public ListIngredient read(FriendlyByteBuf buffer) {
      //? if <1.17 {
      /^int size = buffer.readVarInt();
      List<Ingredient> ingredients = new ArrayList<>();
      for (int i = 0; i < size; i++) {
        ingredients.add(Ingredient.fromNetwork(buffer));
      }
      return new ListIngredient(this, ingredients);
      ^///?} else {
      return new ListIngredient(this, buffer.readList(Ingredient::fromNetwork));
      //?}
    }

    @Override
    public void write(FriendlyByteBuf buffer, ListIngredient ingredient) {
      //? if <1.17 {
      /^buffer.writeVarInt(ingredient.ingredients.size());
      ingredient.ingredients.forEach(value -> value.toNetwork(buffer));
      ^///?} else {
      buffer.writeCollection(ingredient.ingredients, (buf, value) -> value.toNetwork(buf));
      //?}
    }
  }

  // Matches the first ingredient without the second
  private record DifferenceIngredient(Ingredient base, Ingredient subtracted) implements CustomIngredient {
    static final CustomIngredientSerializer<DifferenceIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
      private final ResourceLocation id = new ResourceLocation("fabric", "difference");

      @Override
      public ResourceLocation getIdentifier() {
        return id;
      }

      @Override
      public DifferenceIngredient read(JsonObject json) {
        return new DifferenceIngredient(Ingredient.fromJson(json.get("base")), Ingredient.fromJson(json.get("subtracted")));
      }

      @Override
      public void write(JsonObject json, DifferenceIngredient ingredient) {
        json.add("base", ingredient.base.toJson());
        json.add("subtracted", ingredient.subtracted.toJson());
      }

      @Override
      public DifferenceIngredient read(FriendlyByteBuf buffer) {
        Ingredient base = Ingredient.fromNetwork(buffer);
        return new DifferenceIngredient(base, Ingredient.fromNetwork(buffer));
      }

      @Override
      public void write(FriendlyByteBuf buffer, DifferenceIngredient ingredient) {
        ingredient.base.toNetwork(buffer);
        ingredient.subtracted.toNetwork(buffer);
      }
    };

    @Override
    public boolean test(ItemStack stack) {
      return base.test(stack) && !subtracted.test(stack);
    }

    @Override
    public List<ItemStack> getMatchingStacks() {
      List<ItemStack> stacks = new ArrayList<>(List.of(base.getItems()));
      stacks.removeIf(subtracted);
      return stacks;
    }

    @Override
    public boolean requiresTesting() {
      return VanillaIngredient.requiresTesting(base) || VanillaIngredient.requiresTesting(subtracted);
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
      return SERIALIZER;
    }
  }

  // Matches the data of the stack too
  private record NbtIngredient(Ingredient base, @Nullable CompoundTag nbt, boolean strict) implements CustomIngredient {
    static final CustomIngredientSerializer<NbtIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
      private final ResourceLocation id = new ResourceLocation("fabric", "nbt");

      @Override
      public ResourceLocation getIdentifier() {
        return id;
      }

      @Override
      public NbtIngredient read(JsonObject json) {
        JsonElement element = json.get("nbt");
        CompoundTag nbt = null;
        if (element != null && !element.isJsonNull()) {
          try {
            nbt = TagParser.parseTag(element.isJsonObject() ? element.toString() : GsonHelper.convertToString(element, "nbt"));
          } catch (CommandSyntaxException e) {
            throw new JsonSyntaxException("Invalid nbt tag: " + e.getMessage());
          }
        }
        return new NbtIngredient(Ingredient.fromJson(json.get("base")), nbt, GsonHelper.getAsBoolean(json, "strict", false));
      }

      @Override
      public void write(JsonObject json, NbtIngredient ingredient) {
        json.add("base", ingredient.base.toJson());
        json.addProperty("strict", ingredient.strict);
        if (ingredient.nbt != null) {
          // as text, which keeps the types of the numbers
          json.addProperty("nbt", ingredient.nbt.toString());
        }
      }

      @Override
      public NbtIngredient read(FriendlyByteBuf buffer) {
        Ingredient base = Ingredient.fromNetwork(buffer);
        CompoundTag nbt = buffer.readNbt();
        return new NbtIngredient(base, nbt, buffer.readBoolean());
      }

      @Override
      public void write(FriendlyByteBuf buffer, NbtIngredient ingredient) {
        ingredient.base.toNetwork(buffer);
        buffer.writeNbt(ingredient.nbt);
        buffer.writeBoolean(ingredient.strict);
      }
    };

    private NbtIngredient {
      if (nbt == null && !strict) {
        throw new IllegalArgumentException("NbtIngredient can only have null NBT in strict mode");
      }
    }

    @Override
    public boolean test(ItemStack stack) {
      return base.test(stack) && (strict ? Objects.equals(nbt, stack.getTag()) : NbtUtils.compareNbt(nbt, stack.getTag(), true));
    }

    @Override
    public List<ItemStack> getMatchingStacks() {
      List<ItemStack> stacks = new ArrayList<>();
      for (ItemStack stack : base.getItems()) {
        ItemStack copy = stack.copy();
        if (nbt != null) {
          copy.setTag(nbt.copy());
        }
        if (base.test(copy)) {
          stacks.add(copy);
        }
      }
      return stacks;
    }

    @Override
    public boolean requiresTesting() {
      return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
      return SERIALIZER;
    }
  }
}
*///?}
