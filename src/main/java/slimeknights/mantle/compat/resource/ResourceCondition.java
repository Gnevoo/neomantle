package slimeknights.mantle.compat.resource;

//? if <1.20.5 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ConditionJsonProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// 1.20.5+ Fabric ResourceCondition compatibility layer bridged to Fabric API 0.97.
public interface ResourceCondition extends ConditionJsonProvider {
  Codec<ResourceCondition> CODEC = new Codec<>() {
    @Override
    public <T> DataResult<Pair<ResourceCondition, T>> decode(DynamicOps<T> ops, T input) {
      JsonElement elem = ops == JsonOps.INSTANCE ? (JsonElement) input : ops.convertTo(JsonOps.INSTANCE, input);
      if (!elem.isJsonObject()) {
        return DataResult.error(() -> "Resource condition must be a JSON object: " + elem);
      }
      JsonObject obj = elem.getAsJsonObject();
      if (!obj.has(ResourceConditions.CONDITION_ID_KEY)) {
        return DataResult.error(() -> "Missing '" + ResourceConditions.CONDITION_ID_KEY + "' field in resource condition: " + obj);
      }
      ResourceLocation id = ResourceLocation.tryParse(obj.get(ResourceConditions.CONDITION_ID_KEY).getAsString());
      if (id == null) {
        return DataResult.error(() -> "Invalid resource condition id: " + obj.get(ResourceConditions.CONDITION_ID_KEY));
      }
      ResourceConditionType<?> type = ResourceConditions.getConditionType(id);
      if (type != null) {
        return type.codec().codec().parse(ops, input).map(c -> Pair.of((ResourceCondition) c, input));
      }
      Predicate<JsonObject> fabricPred = net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.get(id);
      if (fabricPred != null) {
        return DataResult.success(Pair.of(new RawCondition(id, obj.deepCopy(), fabricPred), input));
      }
      return DataResult.error(() -> "Unknown resource condition type: " + id);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> DataResult<T> encode(ResourceCondition value, DynamicOps<T> ops, T prefix) {
      if (value instanceof RawCondition raw) {
        T converted = ops == JsonOps.INSTANCE ? (T) raw.json.deepCopy() : JsonOps.INSTANCE.convertTo(ops, raw.json);
        return DataResult.success(converted);
      }
      ResourceConditionType<ResourceCondition> type = (ResourceConditionType<ResourceCondition>) value.getType();
      DataResult<JsonElement> encoded = type.codec().codec().encodeStart(JsonOps.INSTANCE, value);
      if (encoded.error().isPresent()) {
        return DataResult.error(() -> encoded.error().get().message());
      }
      JsonElement elem = encoded.result().get();
      JsonObject obj = elem.isJsonObject() ? elem.getAsJsonObject() : new JsonObject();
      obj.addProperty(ResourceConditions.CONDITION_ID_KEY, type.id().toString());
      T converted = ops == JsonOps.INSTANCE ? (T) obj : JsonOps.INSTANCE.convertTo(ops, obj);
      return DataResult.success(converted);
    }
  };

  Codec<List<ResourceCondition>> LIST_CODEC = CODEC.listOf();

  ResourceConditionType<?> getType();

  boolean test(@Nullable HolderLookup.Provider registryLookup);

  @Override
  default ResourceLocation getConditionId() {
    return getType().id();
  }

  @SuppressWarnings("unchecked")
  @Override
  default void writeParameters(JsonObject object) {
    ResourceConditionType<ResourceCondition> type = (ResourceConditionType<ResourceCondition>) getType();
    DataResult<JsonElement> encoded = type.codec().codec().encodeStart(JsonOps.INSTANCE, this);
    encoded.result().ifPresent(elem -> {
      if (elem.isJsonObject()) {
        for (Map.Entry<String, JsonElement> entry : elem.getAsJsonObject().entrySet()) {
          if (!ResourceConditions.CONDITION_ID_KEY.equals(entry.getKey())) {
            object.add(entry.getKey(), entry.getValue());
          }
        }
      }
    });
  }

  final class RawCondition implements ResourceCondition {
    private final ResourceLocation id;
    final JsonObject json;
    private final Predicate<JsonObject> predicate;

    RawCondition(ResourceLocation id, JsonObject json, Predicate<JsonObject> predicate) {
      this.id = id;
      this.json = json;
      this.predicate = predicate;
    }

    @Override
    public ResourceConditionType<?> getType() {
      return ResourceConditionType.create(id, MapCodec.unit(this));
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      return predicate.test(json);
    }

    @Override
    public ResourceLocation getConditionId() {
      return id;
    }

    @Override
    public void writeParameters(JsonObject object) {
      for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
        if (!ResourceConditions.CONDITION_ID_KEY.equals(entry.getKey())) {
          object.add(entry.getKey(), entry.getValue().deepCopy());
        }
      }
    }
  }
}
*///?}
