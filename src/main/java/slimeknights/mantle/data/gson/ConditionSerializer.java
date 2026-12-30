package slimeknights.mantle.data.gson;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;

import java.lang.reflect.Type;

/** Serializer for a resource condition. */
public class ConditionSerializer implements JsonDeserializer<ResourceCondition>, JsonSerializer<ResourceCondition> {
  public static final ConditionSerializer INSTANCE = new ConditionSerializer();

  private ConditionSerializer() {}

  @Override
  public ResourceCondition deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
    //? if >=1.20.5 {
    return ResourceCondition.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
    //?} else {
    /*return net.minecraft.Util.getOrThrow(ResourceCondition.CODEC.parse(JsonOps.INSTANCE, json), JsonParseException::new);
    *///?}
  }

  @Override
  public JsonElement serialize(ResourceCondition condition, Type type, JsonSerializationContext context) {
    //? if >=1.20.5 {
    return ResourceCondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).getOrThrow(JsonParseException::new);
    //?} else {
    /*return net.minecraft.Util.getOrThrow(ResourceCondition.CODEC.encodeStart(JsonOps.INSTANCE, condition), JsonParseException::new);
    *///?}
  }
}
