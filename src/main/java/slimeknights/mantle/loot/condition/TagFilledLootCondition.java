package slimeknights.mantle.loot.condition;

import com.mojang.serialization.MapCodec;
import lombok.Getter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.loot.MantleLoot;

import javax.annotation.Nullable;
import java.util.Optional;

/** Loot condition that matches when a tag has at least one entry, for any registry. */
public class TagFilledLootCondition<T> implements LootItemCondition {
  public static final MapCodec<TagFilledLootCondition<?>> CODEC = TagEmptyLootCondition.makeCodec(TagFilledLootCondition::new, TagFilledLootCondition::getTag);

  @Getter
  private final TagKey<T> tag;
  @Nullable
  private Optional<Registry<T>> registry;

  public TagFilledLootCondition(TagKey<T> tag) {
    this.tag = tag;
  }

  public TagFilledLootCondition(ResourceKey<? extends Registry<T>> registry, ResourceLocation name) {
    this(TagKey.create(registry, name));
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition> codec() {
    return CODEC;
  }
  *///?} else {
  public LootItemConditionType getType() {
    return MantleLoot.TAG_FILLED.get();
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
      registry = TagEmptyLootCondition.resolveRegistry(tag, context, getClass());
    }
    Registry<T> resolved = registry.orElse(null);
    return resolved != null && resolved.getTagOrEmpty(tag).iterator().hasNext();
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + "(\"" + tag + "\")";
  }
}
