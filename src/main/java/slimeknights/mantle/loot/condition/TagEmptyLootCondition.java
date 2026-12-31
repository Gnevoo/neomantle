package slimeknights.mantle.loot.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.loot.MantleLoot;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Function;

/** Loot condition that matches when a tag is empty, for any registry. */
public class TagEmptyLootCondition<T> implements LootItemCondition {
  public static final MapCodec<TagEmptyLootCondition<?>> CODEC = makeCodec(TagEmptyLootCondition::new, TagEmptyLootCondition::getTag);

  @Getter
  private final TagKey<T> tag;
  @Nullable
  private Optional<Registry<T>> registry;

  public TagEmptyLootCondition(TagKey<T> tag) {
    this.tag = tag;
  }

  public TagEmptyLootCondition(ResourceKey<? extends Registry<T>> registry, ResourceLocation name) {
    this(TagKey.create(registry, name));
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition> codec() {
    return CODEC;
  }
  *///?} else {
  public LootItemConditionType getType() {
    return MantleLoot.TAG_EMPTY.get();
  }
  //?}

  //? if >=26.4 {
  /*@Override
  public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {}

  @javax.annotation.Nullable
  @Override
  public Boolean constantValue(ConstantConditionEvaluationContext context) {
    return null;
  }
  *///?}

  @Override
  public boolean test(LootContext context) {
    if (registry == null) {
      registry = resolveRegistry(tag, context, getClass());
    }
    Registry<T> resolved = registry.orElse(null);
    return resolved != null && !resolved.getTagOrEmpty(tag).iterator().hasNext();
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + "(\"" + tag + "\")";
  }

  /** Resolves the registry for the given tag from the loot context, logging an error if missing. */
  static <T> Optional<Registry<T>> resolveRegistry(TagKey<T> tag, LootContext context, Class<?> owner) {
    Optional<Registry<T>> found = context.getLevel().registryAccess().registry(tag.registry())/*? if <1.19.3 {*//*.map(registry -> (Registry<T>) registry)*//*?}*/;
    if (found.isEmpty()) {
      Mantle.logger.error("Failed to find registry for tag {} in {}, this indicates a broken resource or datapack.", tag, owner.getSimpleName());
    }
    return found;
  }

  /** Builds a codec reading optional "registry" (default item) and required "tag" into a {@link TagKey}. */
  static <C extends LootItemCondition> MapCodec<C> makeCodec(Function<TagKey<?>,C> constructor, Function<C,TagKey<?>> tagGetter) {
    return RecordCodecBuilder.mapCodec(builder -> builder
      .group(
        ResourceLocation.CODEC.optionalFieldOf("registry", Registries.ITEM.location()).forGetter(c -> tagGetter.apply(c).registry().location()),
        ResourceLocation.CODEC.fieldOf("tag").forGetter(c -> tagGetter.apply(c).location()))
      .apply(builder, (registry, tag) -> constructor.apply(TagKey.create(ResourceKey.createRegistryKey(registry), tag))));
  }
}
