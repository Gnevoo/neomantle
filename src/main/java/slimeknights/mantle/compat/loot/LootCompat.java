package slimeknights.mantle.compat.loot;

//? if <1.20.2 {
/*import com.google.gson.Gson;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Map;

// Bridges 1.20.2+ loot codecs to 1.20.1 Gson serializers.
public final class LootCompat {
  private LootCompat() {}

  public static final Gson LOOT_GSON = Deserializers.createLootTableSerializer().create();

  public static final Codec<LootTable> LOOT_TABLE_CODEC = gsonCodec(LootTable.class);
  public static final Codec<LootPoolEntryContainer> LOOT_ENTRY_CODEC = gsonCodec(LootPoolEntryContainer.class);
  public static final Codec<LootItemFunction> LOOT_FUNCTION_CODEC = gsonCodec(LootItemFunction.class);
  public static final Codec<LootItemCondition> LOOT_CONDITION_CODEC = gsonCodec(LootItemCondition.class);

  public static final Codec<StatePropertiesPredicate> STATE_PROPERTIES_CODEC = ExtraCodecs.JSON.comapFlatMap(json -> {
    try {
      return DataResult.success(StatePropertiesPredicate.fromJson(json));
    } catch (RuntimeException e) {
      return DataResult.error(e::getMessage);
    }
  }, StatePropertiesPredicate::serializeToJson);

  public static final Codec<LootContextParamSet> PARAM_SET_CODEC = ResourceLocation.CODEC.comapFlatMap(id -> {
    LootContextParamSet set = LootContextParamSets.get(id);
    return set != null ? DataResult.success(set) : DataResult.error(() -> "Unknown loot context param set: " + id);
  }, set -> {
    ResourceLocation id = LootContextParamSets.getKey(set);
    if (id == null) {
      throw new IllegalArgumentException("Unregistered loot context param set: " + set);
    }
    return id;
  });

  private static <T> Codec<T> gsonCodec(Class<T> clazz) {
    return ExtraCodecs.JSON.comapFlatMap(json -> {
      try {
        T value = LOOT_GSON.fromJson(json, clazz);
        return value != null ? DataResult.success(value) : DataResult.error(() -> "Failed to deserialize " + clazz.getSimpleName());
      } catch (RuntimeException e) {
        return DataResult.error(e::getMessage);
      }
    }, LOOT_GSON::toJsonTree);
  }

  public static <T> Serializer<T> codecSerializer(Codec<T> codec) {
    return new Serializer<>() {
      @Override
      public void serialize(JsonObject json, T value, JsonSerializationContext context) {
        JsonElement encoded = codec.encodeStart(JsonOps.INSTANCE, value)
          .getOrThrow(false, msg -> { throw new JsonParseException(msg); });
        if (encoded.isJsonObject()) {
          for (Map.Entry<String, JsonElement> entry : encoded.getAsJsonObject().entrySet()) {
            json.add(entry.getKey(), entry.getValue());
          }
        }
      }

      @Override
      public T deserialize(JsonObject json, JsonDeserializationContext context) {
        return codec.parse(JsonOps.INSTANCE, json)
          .getOrThrow(false, msg -> { throw new JsonParseException(msg); });
      }
    };
  }
}
*///?}
