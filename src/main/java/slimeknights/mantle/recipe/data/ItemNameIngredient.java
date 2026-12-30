package slimeknights.mantle.recipe.data;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import slimeknights.mantle.Mantle;

import java.util.Arrays;
import java.util.List;

/**
 * Ingredient for a non-NBT sensitive item from another mod, should never be used outside datagen.
 * <p>
 * Serializes via {@link #SERIALIZER}. It is written at datagen while the referenced items may not be loaded, but the
 * generated recipe is guarded by a condition, so it only loads at runtime once the item is present.
 */
public class ItemNameIngredient implements /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.StackIngredient*//*?} else {*/CustomIngredient/*?}*/ {
  public static final ResourceLocation ID = Mantle.getResource("item_name");
  /** Ingredient serializer. Registered in MantleIngredients. */
  public static final CustomIngredientSerializer<ItemNameIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
    private final MapCodec<ItemNameIngredient> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
      ResourceLocation.CODEC.listOf().fieldOf("items").forGetter(i -> i.names)
    ).apply(inst, ItemNameIngredient::new));
    private final StreamCodec<RegistryFriendlyByteBuf,ItemNameIngredient> packetCodec = ResourceLocation.STREAM_CODEC
      .apply(ByteBufCodecs.list())
      .map(ItemNameIngredient::new, i -> i.names)
      .cast();

    @Override
    public ResourceLocation getIdentifier() {
      return ID;
    }

    //? if >=1.20.5 {
    @Override
    public MapCodec<ItemNameIngredient> getCodec(/*? if <1.21.2 {*/boolean allowEmpty/*?}*/) {
      return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf,ItemNameIngredient> getPacketCodec() {
      return packetCodec;
    }
    //?} elif >=1.20.2 {
    /*@Override
    public com.mojang.serialization.Codec<ItemNameIngredient> getCodec(boolean allowEmpty) {
      return codec.codec();
    }

    @Override
    public ItemNameIngredient read(net.minecraft.network.FriendlyByteBuf buf) {
      return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
    }

    @Override
    public void write(net.minecraft.network.FriendlyByteBuf buf, ItemNameIngredient ingredient) {
      packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
    }
    *///?} else {
    /*@Override
    public ItemNameIngredient read(com.google.gson.JsonObject json) {
      return codec.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
        .getOrThrow(false, msg -> { throw new com.google.gson.JsonSyntaxException(msg); });
    }

    @Override
    public void write(com.google.gson.JsonObject json, ItemNameIngredient ingredient) {
      com.google.gson.JsonElement encoded = codec.codec().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, ingredient)
        .getOrThrow(false, IllegalStateException::new);
      if (encoded.isJsonObject()) {
        for (var entry : encoded.getAsJsonObject().entrySet()) {
          json.add(entry.getKey(), entry.getValue());
        }
      }
    }

    @Override
    public ItemNameIngredient read(net.minecraft.network.FriendlyByteBuf buf) {
      return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
    }

    @Override
    public void write(net.minecraft.network.FriendlyByteBuf buf, ItemNameIngredient ingredient) {
      packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
    }
    *///?}
  };

  private final List<ResourceLocation> names;
  protected ItemNameIngredient(List<ResourceLocation> names) {
    this.names = names;
  }

  /** Creates a new ingredient from a list of names */
  public static ItemNameIngredient from(List<ResourceLocation> names) {
    return new ItemNameIngredient(names);
  }

  /** Creates a new ingredient from a list of names */
  public static ItemNameIngredient from(ResourceLocation... names) {
    return from(Arrays.asList(names));
  }

  @Override
  public boolean test(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    // resolve each name against the registry; a name may still be absent if several are listed and only some are loaded
    for (ResourceLocation name : names) {
      Item item = BuiltInRegistries.ITEM.get(name);
      if (item != Items.AIR && stack.is(item)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public List<ItemStack> getMatchingStacks() {
    // datagen-only; return the items that happen to resolve so the ingredient is not considered empty
    return names.stream()
                .map(BuiltInRegistries.ITEM::/*? if >=1.21.2 {*//*getValue*//*?} else {*/get/*?}*/)
                .filter(item -> item != Items.AIR)
                .map(ItemStack::new)
                .toList();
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
  public boolean equals(Object obj) {
    return obj instanceof ItemNameIngredient other && names.equals(other.names);
  }

  @Override
  public int hashCode() {
    return names.hashCode();
  }
}
