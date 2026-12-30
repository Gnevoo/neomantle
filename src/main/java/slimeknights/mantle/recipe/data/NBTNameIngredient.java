package slimeknights.mantle.recipe.data;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Ingredient for an NBT sensitive item from another mod, should never be used outside datagen.
 * <p>
 * Serializes {item, nbt} using a legacy {@link CompoundTag}. Downstream datapacks may need the data-component format.
 */
public class NBTNameIngredient implements /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.StackIngredient*//*?} else {*/CustomIngredient/*?}*/ {
  public static final ResourceLocation ID = Mantle.getResource("nbt_name");
  /** Ingredient serializer. Registered in MantleIngredients. */
  // TODO(fabric): NBTNameIngredient uses legacy NBT; downstream datapacks may need component format
  public static final CustomIngredientSerializer<NBTNameIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
    private final MapCodec<NBTNameIngredient> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
      ResourceLocation.CODEC.fieldOf("item").forGetter(i -> i.name),
      CompoundTag.CODEC.optionalFieldOf("nbt").forGetter(i -> Optional.ofNullable(i.nbt))
    ).apply(inst, (name, nbt) -> new NBTNameIngredient(name, nbt.orElse(null))));
    private final StreamCodec<RegistryFriendlyByteBuf,NBTNameIngredient> packetCodec = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC, i -> i.name,
      ByteBufCodecs.optional(ByteBufCodecs.COMPOUND_TAG), i -> Optional.ofNullable(i.nbt),
      (name, nbt) -> new NBTNameIngredient(name, nbt.orElse(null))
    );

    @Override
    public ResourceLocation getIdentifier() {
      return ID;
    }

    //? if >=1.20.5 {
    @Override
    public MapCodec<NBTNameIngredient> getCodec(/*? if <1.21.2 {*/boolean allowEmpty/*?}*/) {
      return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf,NBTNameIngredient> getPacketCodec() {
      return packetCodec;
    }
    //?} elif >=1.20.2 {
    /*@Override
    public com.mojang.serialization.Codec<NBTNameIngredient> getCodec(boolean allowEmpty) {
      return codec.codec();
    }

    @Override
    public NBTNameIngredient read(net.minecraft.network.FriendlyByteBuf buf) {
      return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
    }

    @Override
    public void write(net.minecraft.network.FriendlyByteBuf buf, NBTNameIngredient ingredient) {
      packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
    }
    *///?} else {
    /*@Override
    public NBTNameIngredient read(com.google.gson.JsonObject json) {
      return codec.codec().parse(com.mojang.serialization.JsonOps.INSTANCE, json)
        .getOrThrow(false, msg -> { throw new com.google.gson.JsonSyntaxException(msg); });
    }

    @Override
    public void write(com.google.gson.JsonObject json, NBTNameIngredient ingredient) {
      com.google.gson.JsonElement encoded = codec.codec().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, ingredient)
        .getOrThrow(false, IllegalStateException::new);
      if (encoded.isJsonObject()) {
        for (var entry : encoded.getAsJsonObject().entrySet()) {
          json.add(entry.getKey(), entry.getValue());
        }
      }
    }

    @Override
    public NBTNameIngredient read(net.minecraft.network.FriendlyByteBuf buf) {
      return packetCodec.decode(RegistryFriendlyByteBuf.wrap(buf));
    }

    @Override
    public void write(net.minecraft.network.FriendlyByteBuf buf, NBTNameIngredient ingredient) {
      packetCodec.encode(RegistryFriendlyByteBuf.wrap(buf), ingredient);
    }
    *///?}
  };

  private final ResourceLocation name;
  @Nullable
  private final CompoundTag nbt;

  protected NBTNameIngredient(ResourceLocation name, @Nullable CompoundTag nbt) {
    this.name = name;
    this.nbt = nbt;
  }

  /**
   * Creates an ingredient for the given name and NBT
   * @param name  Item name
   * @param nbt   NBT
   * @return  Ingredient
   */
  public static NBTNameIngredient from(ResourceLocation name, CompoundTag nbt) {
    return new NBTNameIngredient(name, nbt);
  }

  /**
   * Creates an ingredient for an item that must have no NBT
   * @param name  Item name
   * @return  Ingredient
   */
  public static NBTNameIngredient from(ResourceLocation name) {
    return new NBTNameIngredient(name, null);
  }

  @Override
  public boolean test(ItemStack stack) {
    throw new UnsupportedOperationException();
  }

  @Override
  public List<ItemStack> getMatchingStacks() {
    // datagen-only; return the item if it happens to resolve so the ingredient is not considered empty
    Item item = BuiltInRegistries.ITEM.get(name);
    return item == Items.AIR ? List.of() : List.of(new ItemStack(item));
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
    if (!(obj instanceof NBTNameIngredient other)) {
      return false;
    }
    return name.equals(other.name) && Objects.equals(nbt, other.nbt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, nbt);
  }
}
