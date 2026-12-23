package slimeknights.mantle.recipe.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

import java.util.function.Function;

/** Common logic for {@link TagEmptyCondition} and {@link TagFilledCondition} */
@RequiredArgsConstructor
public abstract class TagCondition<T> implements ResourceCondition {
  @Getter
  protected final TagKey<T> tag;

  @Override
  public String toString() {
    return getClass().getSimpleName() + "(\"" + tag + "\")";
  }

  /**
   * Builds a {@link MapCodec} for a tag condition. Reads an optional "registry" (defaulting to the item registry) and a
   * required "tag", combining them into a {@link TagKey} passed to the given constructor.
   * @param constructor  Constructor taking the parsed tag key
   * @param <C>  Condition type
   * @return  Map codec for the condition
   */
  protected static <C extends TagCondition<?>> MapCodec<C> makeCodec(Function<TagKey<?>,C> constructor) {
    return RecordCodecBuilder.mapCodec(builder -> builder
      .group(
        // save some space in JSON by not setting registry if item (most common)
        ResourceLocation.CODEC.optionalFieldOf("registry", Registries.ITEM.location()).forGetter(c -> c.getTag().registry().location()),
        ResourceLocation.CODEC.fieldOf("tag").forGetter(c -> c.getTag().location()))
      .apply(builder, (registry, tag) -> constructor.apply(TagKey.create(ResourceKey.createRegistryKey(registry), tag))));
  }
}
