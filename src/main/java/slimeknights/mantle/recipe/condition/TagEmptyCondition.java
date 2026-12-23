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

/** Condition that checks when a tag is empty, for any registry. */
public class TagEmptyCondition<T> extends TagCondition<T> {
  public static final ResourceLocation ID = Mantle.getResource("tag_empty");
  public static final MapCodec<TagEmptyCondition<?>> CODEC = TagCondition.makeCodec(TagEmptyCondition::new);
  public static final ResourceConditionType<TagEmptyCondition<?>> TYPE = ResourceConditionType.create(ID, CODEC);

  public TagEmptyCondition(TagKey<T> tag) {
    super(tag);
  }

  public TagEmptyCondition(ResourceKey<? extends Registry<T>> registry, ResourceLocation name) {
    this(TagKey.create(registry, name));
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  @Override
  public boolean test(@Nullable HolderLookup.Provider registryLookup) {
    return LoadedTags.get(tag).isEmpty();
  }
}
