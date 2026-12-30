package slimeknights.mantle.util;

//? if >=1.21.6 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import javax.annotation.Nullable;

/^* Components as JSON text, same as {@code Component.Serializer} before 1.21.6 ^/
public final class ComponentCompat {
  private ComponentCompat() {}

  public static String toJson(Component component, HolderLookup.Provider registries) {
    return ComponentSerialization.CODEC.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), component).getOrThrow(JsonParseException::new).toString();
  }

  @Nullable
  public static Component fromJson(String text, HolderLookup.Provider registries) {
    JsonElement json = JsonParser.parseString(text);
    return json.isJsonNull() ? null : ComponentSerialization.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), json).getOrThrow(JsonParseException::new);
  }
}
*///?}
