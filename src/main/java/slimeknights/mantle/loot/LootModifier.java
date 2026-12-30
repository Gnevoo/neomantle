package slimeknights.mantle.loot;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Base class for loot modifiers loaded from {@code data/<namespace>/mantle/loot_modifiers/<name>.json}.
 * Each registered modifier type is dispatched by its {@code type} field.
 */
public abstract class LootModifier {
  private static final Map<ResourceLocation, MapCodec<? extends LootModifier>> TYPES = new ConcurrentHashMap<>();
  private static final Map<MapCodec<? extends LootModifier>, ResourceLocation> IDS = new ConcurrentHashMap<>();

  private static final Codec<MapCodec<? extends LootModifier>> TYPE_CODEC = ResourceLocation.CODEC.comapFlatMap(
    id -> {
      MapCodec<? extends LootModifier> codec = TYPES.get(id);
      return codec != null ? DataResult.success(codec) : DataResult.error(() -> "Unknown loot modifier type: " + id);
    },
    codec -> {
      ResourceLocation id = IDS.get(codec);
      if (id == null) {
        throw new IllegalArgumentException("Unregistered loot modifier codec: " + codec);
      }
      return id;
    }
  );

  /** Codec dispatching on the {@code type} field across all registered loot modifier types */
  public static final Codec<LootModifier> CODEC = TYPE_CODEC.dispatch("type", LootModifier::codec, /*? if >=1.20.5 {*/Function.identity()/*?} else {*//*MapCodec::codec*//*?}*/);

  protected final List<LootItemCondition> conditions;

  protected LootModifier(List<LootItemCondition> conditions) {
    this.conditions = List.copyOf(conditions);
  }

  /** Registers a loot modifier codec under the given ID; throws if either the ID or codec is already registered */
  public static synchronized void register(ResourceLocation id, MapCodec<? extends LootModifier> codec) {
    if (TYPES.containsKey(id)) {
      throw new IllegalArgumentException("Duplicate loot modifier id: " + id);
    }
    if (IDS.containsKey(codec)) {
      throw new IllegalArgumentException("Duplicate loot modifier codec for id " + id + " (already registered as " + IDS.get(codec) + ")");
    }
    TYPES.put(id, codec);
    IDS.put(codec, id);
  }

  /** Helper to declare the standard {@code conditions} field in subclass codecs */
  protected static <T extends LootModifier> Products.P1<RecordCodecBuilder.Mu<T>, List<LootItemCondition>> codecStart(RecordCodecBuilder.Instance<T> instance) {
    return instance.group(LootItemCondition.DIRECT_CODEC.listOf().fieldOf("conditions").forGetter(m -> m.conditions));
  }

  /** Applies this modifier if all of its conditions pass, otherwise returns the loot unchanged */
  public final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> loot, LootContext context) {
    for (LootItemCondition condition : conditions) {
      if (!condition.test(context)) {
        return loot;
      }
    }
    return doApply(loot, context);
  }

  /** Modifies the generated loot list after all conditions have passed */
  protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context);

  /** Returns the registered codec for this modifier type */
  public abstract MapCodec<? extends LootModifier> codec();
}
