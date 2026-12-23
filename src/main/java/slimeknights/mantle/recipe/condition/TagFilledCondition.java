package slimeknights.mantle.recipe.condition;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.LoadedTags;

/** Inverted form of {@link TagEmptyCondition} as filled is way more common a desire than empty. */
public class TagFilledCondition<T> extends TagCondition<T> {
  public static final ResourceLocation ID = Mantle.getResource("tag_filled");
  public static final MapCodec<TagFilledCondition<?>> CODEC = TagCondition.makeCodec(TagFilledCondition::new);
  public static final ResourceConditionType<TagFilledCondition<?>> TYPE = ResourceConditionType.create(ID, CODEC);

  public TagFilledCondition(TagKey<T> tag) {
    super(tag);
  }

  public TagFilledCondition(ResourceKey<? extends Registry<T>> registry, ResourceLocation name) {
    this(TagKey.create(registry, name));
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  @Override
  public boolean test(@Nullable HolderLookup.Provider registryLookup) {
    return !LoadedTags.get(tag).isEmpty();
  }
}
