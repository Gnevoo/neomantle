package slimeknights.mantle.compat.damage;

//? if <1.19.4 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.damagesource.DamageSource;
import slimeknights.mantle.Mantle;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Reads the damage types and their tags from the datapacks, as 1.19.4 does, and knows the type of the sources of the game
public final class DamageTypeManager implements SimpleSynchronousResourceReloadListener {
  private static final FileToIdConverter FILES = FileToIdConverter.json("damage_type");
  // Types of the sources of the game by message. Those that share the message are in typeKey
  private static final Map<String,ResourceKey<DamageType>> VANILLA = Map.ofEntries(
    Map.entry("inFire", DamageTypes.IN_FIRE),
    Map.entry("lightningBolt", DamageTypes.LIGHTNING_BOLT),
    Map.entry("lava", DamageTypes.LAVA),
    Map.entry("hotFloor", DamageTypes.HOT_FLOOR),
    Map.entry("inWall", DamageTypes.IN_WALL),
    Map.entry("cramming", DamageTypes.CRAMMING),
    Map.entry("drown", DamageTypes.DROWN),
    Map.entry("starve", DamageTypes.STARVE),
    Map.entry("cactus", DamageTypes.CACTUS),
    Map.entry("fall", DamageTypes.FALL),
    Map.entry("flyIntoWall", DamageTypes.FLY_INTO_WALL),
    Map.entry("outOfWorld", DamageTypes.OUT_OF_WORLD),
    Map.entry("generic", DamageTypes.GENERIC),
    Map.entry("magic", DamageTypes.MAGIC),
    Map.entry("wither", DamageTypes.WITHER),
    Map.entry("dragonBreath", DamageTypes.DRAGON_BREATH),
    Map.entry("dryout", DamageTypes.DRY_OUT),
    Map.entry("sweetBerryBush", DamageTypes.SWEET_BERRY_BUSH),
    Map.entry("freeze", DamageTypes.FREEZE),
    Map.entry("stalagmite", DamageTypes.STALAGMITE),
    Map.entry("fallingBlock", DamageTypes.FALLING_BLOCK),
    Map.entry("anvil", DamageTypes.FALLING_ANVIL),
    Map.entry("fallingStalactite", DamageTypes.FALLING_STALACTITE),
    Map.entry("sting", DamageTypes.STING),
    Map.entry("player", DamageTypes.PLAYER_ATTACK),
    Map.entry("arrow", DamageTypes.ARROW),
    Map.entry("trident", DamageTypes.TRIDENT),
    Map.entry("fireworks", DamageTypes.FIREWORKS),
    Map.entry("fireball", DamageTypes.FIREBALL),
    Map.entry("witherSkull", DamageTypes.WITHER_SKULL),
    Map.entry("thrown", DamageTypes.THROWN),
    Map.entry("indirectMagic", DamageTypes.INDIRECT_MAGIC),
    Map.entry("thorns", DamageTypes.THORNS),
    Map.entry("explosion", DamageTypes.EXPLOSION),
    Map.entry("explosion.player", DamageTypes.PLAYER_EXPLOSION),
    Map.entry("sonic_boom", DamageTypes.SONIC_BOOM),
    Map.entry("badRespawnPoint", DamageTypes.BAD_RESPAWN_POINT));
  // Tags of the game in 1.19.4
  private static final Map<String,List<String>> VANILLA_TAGS = vanillaTags();
  // Sources from other mods only have the properties of 1.19.3
  private static final Map<TagKey<DamageType>,Predicate<DamageSource>> PROPERTIES = Map.ofEntries(
    Map.entry(DamageTypeTags.IS_PROJECTILE, DamageSource::isProjectile),
    Map.entry(DamageTypeTags.IS_EXPLOSION, DamageSource::isExplosion),
    Map.entry(DamageTypeTags.BYPASSES_ARMOR, DamageSource::isBypassArmor),
    Map.entry(DamageTypeTags.BYPASSES_SHIELD, DamageSource::isBypassArmor),
    Map.entry(DamageTypeTags.DAMAGES_HELMET, /^? if <1.17 {^//^source -> source == DamageSource.ANVIL || source == DamageSource.FALLING_BLOCK^//^?} else {^/DamageSource::isDamageHelmet/^?}^/),
    Map.entry(DamageTypeTags.BYPASSES_INVULNERABILITY, DamageSource::isBypassInvul),
    Map.entry(DamageTypeTags.BYPASSES_RESISTANCE, DamageSource::isBypassMagic),
    Map.entry(DamageTypeTags.BYPASSES_EFFECTS, DamageSource::isBypassMagic),
    //? if >=1.19
    Map.entry(DamageTypeTags.BYPASSES_ENCHANTMENTS, DamageSource::isBypassEnchantments),
    Map.entry(DamageTypeTags.IS_FIRE, DamageSource::isFire),
    Map.entry(DamageTypeTags.NO_ANGER, /^? if <1.17 {^//^source -> false^//^?} else {^/DamageSource::isNoAggro/^?}^/),
    Map.entry(DamageTypeTags.WITCH_RESISTANT_TO, DamageSource::isMagic),
    Map.entry(DamageTypeTags.IS_FALL, /^? if <1.17 {^//^source -> source == DamageSource.FALL^//^?} else {^/DamageSource::isFall/^?}^/));

  private static volatile Map<ResourceKey<DamageType>,DamageType> types = Map.of();
  private static volatile Map<ResourceLocation,Set<ResourceKey<DamageType>>> tags = Map.of();

  private DamageTypeManager() {}

  // Starts to read the damage types
  public static void init() {
    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new DamageTypeManager());
  }

  // Gets the type with the given name
  public static DamageType get(ResourceKey<DamageType> key) {
    DamageType type = types.get(key);
    return type != null ? type : new DamageType(key.location().getPath(), 0.1f);
  }

  // Checks if a type is in a tag
  public static boolean is(ResourceKey<DamageType> key, TagKey<DamageType> tag) {
    return tags.getOrDefault(tag.location(), Set.of()).contains(key);
  }

  // Gets the type of a source, or null if it comes from a mod without types
  @javax.annotation.Nullable
  public static ResourceKey<DamageType> typeKey(DamageSource source) {
    if (source instanceof TypedDamageSource typed) {
      return typed.typeKey();
    }
    return switch (source.getMsgId()) {
      case "mob" -> /^? if <1.17 {^//^^//^?} else {^/source.isNoAggro() ? DamageTypes.MOB_ATTACK_NO_AGGRO : /^?}^/source instanceof net.minecraft.world.damagesource.IndirectEntityDamageSource ? DamageTypes.MOB_PROJECTILE : DamageTypes.MOB_ATTACK;
      case "onFire" -> source.isProjectile() ? DamageTypes.UNATTRIBUTED_FIREBALL : DamageTypes.ON_FIRE;
      default -> VANILLA.get(source.getMsgId());
    };
  }

  // Replaces DamageSource.is of 1.19.4
  public static boolean is(DamageSource source, ResourceKey<DamageType> type) {
    return type.equals(typeKey(source));
  }

  // Replaces DamageSource.is of 1.19.4
  public static boolean is(DamageSource source, TagKey<DamageType> tag) {
    ResourceKey<DamageType> key = typeKey(source);
    // the client does not receive the tags
    if (key != null && !tags.isEmpty()) {
      return is(key, tag);
    }
    Predicate<DamageSource> property = PROPERTIES.get(tag);
    return property != null && property.test(source);
  }

  @Override
  public ResourceLocation getFabricId() {
    return Mantle.getResource("damage_types");
  }

  @Override
  public void onResourceManagerReload(ResourceManager manager) {
    Map<ResourceKey<DamageType>,DamageType> types = new HashMap<>();
    for (Map.Entry<ResourceLocation,Resource> entry : FILES.listMatchingResources(manager).entrySet()) {
      ResourceLocation id = FILES.fileToId(entry.getKey());
      try (Reader reader = entry.getValue().openAsReader()) {
        JsonElement json = JsonParser.parseReader(reader);
        types.put(ResourceKey.create(DamageType.REGISTRY, id), DamageType.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {}));
      } catch (Exception e) {
        Mantle.logger.error("Failed to load the damage type {}", id, e);
      }
    }
    DamageTypeManager.types = types;

    Set<ResourceLocation> vanilla = Set.of(
      new ResourceLocation("in_fire"),
      new ResourceLocation("lightning_bolt"),
      new ResourceLocation("on_fire"),
      new ResourceLocation("lava"),
      new ResourceLocation("hot_floor"),
      new ResourceLocation("in_wall"),
      new ResourceLocation("cramming"),
      new ResourceLocation("drown"),
      new ResourceLocation("starve"),
      new ResourceLocation("cactus"),
      new ResourceLocation("fall"),
      new ResourceLocation("fly_into_wall"),
      new ResourceLocation("out_of_world"),
      new ResourceLocation("generic"),
      new ResourceLocation("magic"),
      new ResourceLocation("wither"),
      new ResourceLocation("dragon_breath"),
      new ResourceLocation("dry_out"),
      new ResourceLocation("sweet_berry_bush"),
      new ResourceLocation("freeze"),
      new ResourceLocation("stalagmite"),
      new ResourceLocation("falling_block"),
      new ResourceLocation("falling_anvil"),
      new ResourceLocation("falling_stalactite"),
      new ResourceLocation("sting"),
      new ResourceLocation("mob_attack"),
      new ResourceLocation("mob_attack_no_aggro"),
      new ResourceLocation("player_attack"),
      new ResourceLocation("arrow"),
      new ResourceLocation("trident"),
      new ResourceLocation("mob_projectile"),
      new ResourceLocation("fireworks"),
      new ResourceLocation("fireball"),
      new ResourceLocation("unattributed_fireball"),
      new ResourceLocation("wither_skull"),
      new ResourceLocation("thrown"),
      new ResourceLocation("indirect_magic"),
      new ResourceLocation("thorns"),
      new ResourceLocation("explosion"),
      new ResourceLocation("player_explosion"),
      new ResourceLocation("sonic_boom"),
      new ResourceLocation("bad_respawn_point"));
    TagLoader<ResourceKey<DamageType>> loader = new TagLoader<>(id -> {
      ResourceKey<DamageType> key = ResourceKey.create(DamageType.REGISTRY, id);
      return vanilla.contains(id) || types.containsKey(key) ? Optional.of(key) : Optional.empty();
    }, "tags/damage_type");
    Map<ResourceLocation,List<TagLoader.EntryWithSource>> entries = loader.load(manager);
    VANILLA_TAGS.forEach((name, values) -> {
      List<TagLoader.EntryWithSource> list = new ArrayList<>();
      for (String value : values) {
        list.add(new TagLoader.EntryWithSource(value.startsWith("#") ? TagEntry.tag(new ResourceLocation(value.substring(1))) : TagEntry.element(new ResourceLocation(value)), "vanilla"));
      }
      entries.merge(new ResourceLocation(name), list, (loaded, base) -> {
        base.addAll(loaded);
        return base;
      });
    });
    DamageTypeManager.tags = loader.build(entries).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
  }

  private static Map<String,List<String>> vanillaTags() {
    Map<String,List<String>> vanilla = new LinkedHashMap<>();
    vanilla.put("always_hurts_ender_dragons", List.of("#is_explosion"));
    vanilla.put("always_most_significant_fall", List.of("out_of_world"));
    vanilla.put("always_triggers_silverfish", List.of("magic"));
    vanilla.put("avoids_guardian_thorns", List.of("magic", "thorns", "#is_explosion"));
    vanilla.put("burns_armor_stands", List.of("on_fire"));
    // the fire block only stopped at the armor since 1.19.4
    vanilla.put("bypasses_armor", List.of("in_fire", "on_fire", "in_wall", "cramming", "drown", "fly_into_wall", "generic", "wither", "dragon_breath", "starve", "fall", "freeze", "stalagmite", "magic", "indirect_magic", "out_of_world", "sonic_boom"));
    vanilla.put("bypasses_effects", List.of("starve"));
    vanilla.put("bypasses_enchantments", List.of("sonic_boom"));
    vanilla.put("bypasses_invulnerability", List.of("out_of_world"));
    vanilla.put("bypasses_resistance", List.of("out_of_world"));
    vanilla.put("bypasses_shield", List.of("#bypasses_armor", "falling_anvil", "falling_stalactite"));
    vanilla.put("damages_helmet", List.of("falling_anvil", "falling_block", "falling_stalactite"));
    vanilla.put("ignites_armor_stands", List.of("in_fire"));
    vanilla.put("is_drowning", List.of("drown"));
    vanilla.put("is_explosion", List.of("fireworks", "explosion", "player_explosion", "bad_respawn_point"));
    vanilla.put("is_fall", List.of("fall", "stalagmite"));
    vanilla.put("is_fire", List.of("in_fire", "on_fire", "lava", "hot_floor", "unattributed_fireball", "fireball"));
    vanilla.put("is_freezing", List.of("freeze"));
    vanilla.put("is_lightning", List.of("lightning_bolt"));
    vanilla.put("is_projectile", List.of("arrow", "trident", "mob_projectile", "unattributed_fireball", "fireball", "wither_skull", "thrown"));
    vanilla.put("no_anger", List.of("mob_attack_no_aggro"));
    vanilla.put("no_impact", List.of("drown"));
    vanilla.put("witch_resistant_to", List.of("magic", "indirect_magic", "sonic_boom", "thorns"));
    vanilla.put("wither_immune_to", List.of("drown"));
    return vanilla;
  }
}
*///?}
