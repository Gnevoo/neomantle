package slimeknights.mantle.compat.resource;

//? if <1.20.5 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

// 1.20.5+ Fabric ResourceConditionType compatibility interface.
public interface ResourceConditionType<T extends ResourceCondition> {
  static <T extends ResourceCondition> ResourceConditionType<T> create(ResourceLocation id, MapCodec<T> codec) {
    Objects.requireNonNull(id, "id cannot be null");
    Objects.requireNonNull(codec, "codec cannot be null");
    return new Impl<>(id, codec);
  }

  ResourceLocation id();

  MapCodec<T> codec();

  record Impl<T extends ResourceCondition>(ResourceLocation id, MapCodec<T> codec) implements ResourceConditionType<T> {}
}
*///?}
