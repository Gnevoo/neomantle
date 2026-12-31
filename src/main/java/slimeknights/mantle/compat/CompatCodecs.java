package slimeknights.mantle.compat;

//? if <1.19.3 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;

import java.util.Optional;

// Codecs that the game has since 1.19.3
public final class CompatCodecs {
  private CompatCodecs() {}

  public static final Codec<JsonElement> JSON = Codec.PASSTHROUGH.xmap(
    dynamic -> dynamic.convert(JsonOps.INSTANCE).getValue(),
    json -> new Dynamic<>(JsonOps.INSTANCE, json));

  public static final Codec<Component> COMPONENT = JSON.flatXmap(json -> {
    try {
      Component component = Component.Serializer.fromJson(json);
      return component != null ? DataResult.success(component) : DataResult.error("Empty text component");
    } catch (JsonParseException e) {
      return DataResult.error(e.getMessage());
    }
  }, component -> DataResult.success(Component.Serializer.toJsonTree(component)));

  public static final Codec<DyeColor> DYE_COLOR = StringRepresentable.fromEnum(DyeColor::values);

  public static final Codec<GameProfile> GAME_PROFILE = RecordCodecBuilder.create(instance -> instance.group(
    UUIDUtil.CODEC.optionalFieldOf("id").forGetter(profile -> Optional.ofNullable(profile.getId())),
    Codec.STRING.optionalFieldOf("name").forGetter(profile -> Optional.ofNullable(profile.getName()))
  ).apply(instance, (id, name) -> new GameProfile(id.orElse(null), name.orElse(null))));
}
*///?}
