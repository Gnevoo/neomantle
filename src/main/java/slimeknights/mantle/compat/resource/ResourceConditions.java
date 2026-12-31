package slimeknights.mantle.compat.resource;

//? if <1.20.5 {
/*import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 1.20.5+ Fabric ResourceConditions compatibility layer bridged to Fabric API 0.97.
public final class ResourceConditions {
  private ResourceConditions() {}

  public static final String CONDITIONS_KEY = net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.CONDITIONS_KEY;
  public static final String CONDITION_ID_KEY = net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.CONDITION_ID_KEY;

  private static final Map<ResourceLocation, ResourceConditionType<?>> TYPES = new ConcurrentHashMap<>();

  public static final ResourceConditionType<TrueCondition> TRUE = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "true"), MapCodec.unit(TrueCondition.INSTANCE))
  );
  public static final ResourceConditionType<NotCondition> NOT = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "not"),
      RecordCodecBuilder.mapCodec(i -> i.group(ResourceCondition.CODEC.fieldOf("value").forGetter(NotCondition::value)).apply(i, NotCondition::new)))
  );
  public static final ResourceConditionType<AndCondition> AND = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "and"),
      RecordCodecBuilder.mapCodec(i -> i.group(ResourceCondition.LIST_CODEC.fieldOf("values").forGetter(AndCondition::values)).apply(i, AndCondition::new)))
  );
  public static final ResourceConditionType<OrCondition> OR = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "or"),
      RecordCodecBuilder.mapCodec(i -> i.group(ResourceCondition.LIST_CODEC.fieldOf("values").forGetter(OrCondition::values)).apply(i, OrCondition::new)))
  );
  public static final ResourceConditionType<AllModsLoadedCondition> ALL_MODS_LOADED = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "all_mods_loaded"),
      RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.listOf().fieldOf("values").forGetter(AllModsLoadedCondition::modIds)).apply(i, AllModsLoadedCondition::new)))
  );
  public static final ResourceConditionType<AnyModLoadedCondition> ANY_MOD_LOADED = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "any_mod_loaded"),
      RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.listOf().fieldOf("values").forGetter(AnyModLoadedCondition::modIds)).apply(i, AnyModLoadedCondition::new)))
  );
  public static final ResourceConditionType<RegistryContainsCondition> REGISTRY_CONTAINS = registerInternal(
    ResourceConditionType.create(new ResourceLocation("fabric", "registry_contains"),
      RecordCodecBuilder.mapCodec(i -> i.group(
        ResourceLocation.CODEC.optionalFieldOf("registry", new ResourceLocation("minecraft", "item")).forGetter(RegistryContainsCondition::registry),
        ResourceLocation.CODEC.listOf().fieldOf("values").forGetter(RegistryContainsCondition::values)
      ).apply(i, RegistryContainsCondition::new)))
  );

  private static <T extends ResourceCondition> ResourceConditionType<T> registerInternal(ResourceConditionType<T> type) {
    register(type);
    return type;
  }

  public static void register(ResourceConditionType<?> type) {
    TYPES.put(type.id(), type);
    if (net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.get(type.id()) == null) {
      net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.register(type.id(), json -> {
        DataResult<? extends ResourceCondition> res = type.codec().codec().parse(JsonOps.INSTANCE, json);
        return res.result().map(c -> c.test(null)).orElse(false);
      });
    }
  }

  @Nullable
  public static ResourceConditionType<?> getConditionType(ResourceLocation id) {
    return TYPES.get(id);
  }

  public static ResourceCondition alwaysTrue() {
    return TrueCondition.INSTANCE;
  }

  public static ResourceCondition not(ResourceCondition value) {
    return new NotCondition(value);
  }

  public static ResourceCondition and(ResourceCondition... values) {
    return new AndCondition(List.of(values));
  }

  public static ResourceCondition or(ResourceCondition... values) {
    return new OrCondition(List.of(values));
  }

  public static ResourceCondition allModsLoaded(String... modIds) {
    return new AllModsLoadedCondition(List.of(modIds));
  }

  public static ResourceCondition anyModLoaded(String... modIds) {
    return new AnyModLoadedCondition(List.of(modIds));
  }

  @SafeVarargs
  public static <T> ResourceCondition registryContains(ResourceKey<T>... keys) {
    if (keys.length == 0) {
      return alwaysTrue();
    }
    ResourceLocation reg = /^? if <1.18.2 {^//^keys[0].registryName^//^?} else {^/keys[0].registry()/^?}^/;
    List<ResourceLocation> ids = Arrays.stream(keys).map(ResourceKey::location).toList();
    return new RegistryContainsCondition(reg, ids);
  }

  public static <T> ResourceCondition registryContains(ResourceKey<? extends Registry<T>> registry, ResourceLocation... ids) {
    return new RegistryContainsCondition(registry.location(), List.of(ids));
  }

  public static boolean objectMatchesConditions(JsonObject object) {
    return net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.objectMatchesConditions(object);
  }

  public record TrueCondition() implements ResourceCondition {
    static final TrueCondition INSTANCE = new TrueCondition();

    @Override
    public ResourceConditionType<?> getType() {
      return TRUE;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      return true;
    }
  }

  public record NotCondition(ResourceCondition value) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return NOT;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      return !value.test(registryLookup);
    }
  }

  public record AndCondition(List<ResourceCondition> values) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return AND;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      for (ResourceCondition c : values) {
        if (!c.test(registryLookup)) {
          return false;
        }
      }
      return true;
    }
  }

  public record OrCondition(List<ResourceCondition> values) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return OR;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      for (ResourceCondition c : values) {
        if (c.test(registryLookup)) {
          return true;
        }
      }
      return false;
    }
  }

  public record AllModsLoadedCondition(List<String> modIds) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return ALL_MODS_LOADED;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      FabricLoader loader = FabricLoader.getInstance();
      for (String id : modIds) {
        if (!loader.isModLoaded(id)) {
          return false;
        }
      }
      return true;
    }
  }

  public record AnyModLoadedCondition(List<String> modIds) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return ANY_MOD_LOADED;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      FabricLoader loader = FabricLoader.getInstance();
      for (String id : modIds) {
        if (loader.isModLoaded(id)) {
          return true;
        }
      }
      return false;
    }
  }

  public record RegistryContainsCondition(ResourceLocation registry, List<ResourceLocation> values) implements ResourceCondition {
    @Override
    public ResourceConditionType<?> getType() {
      return REGISTRY_CONTAINS;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registryLookup) {
      Registry<?> reg = BuiltInRegistries.REGISTRY.get(registry);
      if (reg == null) {
        return false;
      }
      for (ResourceLocation id : values) {
        if (!reg.containsKey(id)) {
          return false;
        }
      }
      return true;
    }
  }
}
*///?}
