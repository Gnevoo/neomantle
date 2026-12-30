package slimeknights.mantle.data.loadable.mapping;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.network.FriendlyByteBuf;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.registry.GenericLoaderRegistry;
import slimeknights.mantle.data.registry.GenericLoaderRegistry.IHaveLoader;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Loadable allowing a load time condition check to change which object is used.
 * Automatically used in {@link GenericLoaderRegistry} for all types, though you will have to manually provide datagen using {@link ConditionalObject}.
 * @param registry  Loader registry to fetch nested objects.
 * @param defaultIfFalse  Value to use if the condition fails and no false object is provided, typically should be an empty object. If null, a false object must be specified.
 */
public record ConditionalLoadable<T extends IHaveLoader>(GenericLoaderRegistry<T> registry, @Nullable T defaultIfFalse) implements RecordLoadable<T> {
  @Override
  public T deserialize(JsonObject json, TypedMap context) {
    // if the condition matches, use the true value
    if (conditionsMatch(json)) {
      return registry.getIfPresent(json, "if_true");
    }
    // loader can define a default instance for false if they have one. Otherwise false is required.
    if (defaultIfFalse != null) {
      return registry.getOrDefault(json, "if_false", defaultIfFalse, context);
    }
    return registry.getIfPresent(json, "if_false", context);
  }

  @SuppressWarnings("unchecked") // loader is invalid if not
  @Override
  public void serialize(T object, JsonObject json) {
    ConditionalObject<T> conditional = (ConditionalObject<T>) object;
    //? if >=1.20.5 {
    json.add("conditions", ResourceCondition.LIST_CODEC.encodeStart(JsonOps.INSTANCE, List.of(conditional.conditions()))
                                                       .getOrThrow(msg -> new IllegalStateException("Failed to serialize conditions: " + msg)));
    //?} else {
    /*json.add("conditions", net.minecraft.Util.getOrThrow(ResourceCondition.LIST_CODEC.encodeStart(JsonOps.INSTANCE, List.of(conditional.conditions())),
                                                       msg -> new IllegalStateException("Failed to serialize conditions: " + msg)));
    *///?}
    json.add("if_true", registry.serialize(conditional.ifTrue()));
    T ifFalse = conditional.ifFalse();
    if (ifFalse != defaultIfFalse) {
      json.add("if_false", registry.serialize(ifFalse));
    }
  }

  @Override
  public T decode(FriendlyByteBuf buffer, TypedMap context) {
    throw new UnsupportedOperationException("Conditional loadable should always resolve to a specific instance. This should never happen.");
  }

  @Override
  public void encode(FriendlyByteBuf buffer, T value) {
    throw new UnsupportedOperationException("Conditional loadable should always resolve to a specific instance. This should never happen.");
  }

  /** Checks if all conditions under the {@code conditions} key match. Returns true if the key is absent. */
  private static boolean conditionsMatch(JsonObject json) {
    JsonElement element = json.get("conditions");
    if (element == null) {
      return true;
    }
    //? if >=1.20.5 {
    List<ResourceCondition> conditions = ResourceCondition.LIST_CODEC.parse(JsonOps.INSTANCE, element)
                                                                     .getOrThrow(msg -> new JsonSyntaxException("Failed to parse conditions: " + msg));
    //?} else {
    /*List<ResourceCondition> conditions = net.minecraft.Util.getOrThrow(ResourceCondition.LIST_CODEC.parse(JsonOps.INSTANCE, element),
                                                                     msg -> new JsonSyntaxException("Failed to parse conditions: " + msg));
    *///?}
    for (ResourceCondition condition : conditions) {
      if (!condition.test(null)) {
        return false;
      }
    }
    return true;
  }

  /** Interface for the serializable version of {@link ConditionalLoadable} */
  public interface ConditionalObject<T> extends IHaveLoader {
    /** Conditions on the object */
    ResourceCondition[] conditions();

    /** Object to use when conditions are true */
    T ifTrue();

    /** Object to use when conditions are false */
    T ifFalse();
  }
}
