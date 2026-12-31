package slimeknights.mantle.data.loadable.common;

import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.mapping.EnumMapLoadable;
import slimeknights.mantle.data.loadable.primitive.ResourceLocationLoadable;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.Map;

/**
 * Special loadable for display contexts. In 1.21 {@link ItemDisplayContext} is an extensible enum rather than a Forge
 * registry, so values are keyed by their serialized name in the {@code minecraft} namespace.
 */
public enum DisplayContextLoadable implements ResourceLocationLoadable<ItemDisplayContext> {
  INSTANCE;

  //? if <1.19.4 {
  /*/^* Gets the name that later versions give to the context, for example thirdperson_lefthand ^/
  public static String getSerializedName(TransformType context) {
    return context.name().toLowerCase(java.util.Locale.ROOT).replace("_person", "person").replace("_hand", "hand");
  }
  *///?}

  @Override
  public ItemDisplayContext fromKey(ResourceLocation name, String key, TypedMap context) {
    // values are keyed by their serialized name; vanilla contexts resolve to the minecraft namespace, addon contexts may be namespaced (e.g. tconstruct:melter)
    for (ItemDisplayContext value : ItemDisplayContext.values()) {
      if (ResourceLocation.parse(/*? if <1.19.4 {*//*getSerializedName(value)*//*?} else {*/value.getSerializedName()/*?}*/).equals(name)) {
        return value;
      }
    }
    throw new JsonSyntaxException("Unable to parse " + key + " as no ItemDisplayContext is named " + name);
  }

  @Override
  public ResourceLocation getKey(ItemDisplayContext object) {
    // parse handles both bare vanilla names (e.g. "fixed" -> minecraft:fixed) and namespaced addon names (e.g. "tconstruct:melter")
    return ResourceLocation.parse(/*? if <1.19.4 {*//*getSerializedName(object)*//*?} else {*/object.getSerializedName()/*?}*/);
  }

  @Override
  public ItemDisplayContext decode(FriendlyByteBuf buffer, TypedMap context) {
    return /*? if <1.19.4 {*//*buffer.readEnum(TransformType.class)*//*?} else {*/ItemDisplayContext.BY_ID.apply(buffer.readVarInt())/*?}*/;
  }

  @Override
  public void encode(FriendlyByteBuf buffer, ItemDisplayContext value) {
    /*? if <1.19.4 {*//*buffer.writeEnum(value)*//*?} else {*/buffer.writeVarInt(value.getId())/*?}*/;
  }

  @Override
  public <V> Loadable<Map<ItemDisplayContext,V>> mapWithValues(Loadable<V> valueLoadable, int minSize) {
    return new EnumMapLoadable<>(ItemDisplayContext.class, this, valueLoadable, minSize);
  }
}
