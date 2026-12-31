package slimeknights.mantle.compat.registry;

//? if <1.19.3 {
/*import net.minecraft.core.Registry;
//? if >=1.19
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.MenuType;
//? if >=1.19
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
//? if >=1.19
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
//? if >=1.18.2
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
//? if >=1.19
import net.minecraft.world.level.levelgen.presets.WorldPreset;
//? if >=1.19
import net.minecraft.world.level.levelgen.structure.Structure;
//? if >=1.18.2
import net.minecraft.world.level.levelgen.structure.StructureSet;
//? if >=1.19
import net.minecraft.world.level.levelgen.structure.StructureType;
//? if >=1.18.2
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

// The keys of the registries, which were in Registry until 1.19.3
public final class Registries {
  private Registries() {}

  public static final ResourceKey<Registry<Attribute>> ATTRIBUTE = Registry.ATTRIBUTE_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<BannerPattern>> BANNER_PATTERN = Registry.BANNER_PATTERN_REGISTRY;
  public static final ResourceKey<Registry<Biome>> BIOME = Registry.BIOME_REGISTRY;
  public static final ResourceKey<Registry<Block>> BLOCK = Registry.BLOCK_REGISTRY;
  public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE = Registry.BLOCK_ENTITY_TYPE_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<ArgumentTypeInfo<?, ?>>> COMMAND_ARGUMENT_TYPE = Registry.COMMAND_ARGUMENT_TYPE_REGISTRY;
  public static final ResourceKey<Registry<ConfiguredFeature<?, ?>>> CONFIGURED_FEATURE = Registry.CONFIGURED_FEATURE_REGISTRY;
  public static final ResourceKey<Registry<Level>> DIMENSION = Registry.DIMENSION_REGISTRY;
  public static final ResourceKey<Registry<DimensionType>> DIMENSION_TYPE = Registry.DIMENSION_TYPE_REGISTRY;
  public static final ResourceKey<Registry<Enchantment>> ENCHANTMENT = Registry.ENCHANTMENT_REGISTRY;
  public static final ResourceKey<Registry<EntityType<?>>> ENTITY_TYPE = Registry.ENTITY_TYPE_REGISTRY;
  public static final ResourceKey<Registry<Feature<?>>> FEATURE = Registry.FEATURE_REGISTRY;
  public static final ResourceKey<Registry<Fluid>> FLUID = Registry.FLUID_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<Instrument>> INSTRUMENT = Registry.INSTRUMENT_REGISTRY;
  public static final ResourceKey<Registry<Item>> ITEM = Registry.ITEM_REGISTRY;
  public static final ResourceKey<Registry<LootItemConditionType>> LOOT_CONDITION_TYPE = Registry.LOOT_ITEM_REGISTRY;
  public static final ResourceKey<Registry<LootItemFunctionType>> LOOT_FUNCTION_TYPE = Registry.LOOT_FUNCTION_REGISTRY;
  public static final ResourceKey<Registry<LootPoolEntryType>> LOOT_POOL_ENTRY_TYPE = Registry.LOOT_ENTRY_REGISTRY;
  public static final ResourceKey<Registry<MenuType<?>>> MENU = Registry.MENU_REGISTRY;
  public static final ResourceKey<Registry<MobEffect>> MOB_EFFECT = Registry.MOB_EFFECT_REGISTRY;
  public static final ResourceKey<Registry<ParticleType<?>>> PARTICLE_TYPE = Registry.PARTICLE_TYPE_REGISTRY;
//? if >=1.18.2
  public static final ResourceKey<Registry<PlacedFeature>> PLACED_FEATURE = Registry.PLACED_FEATURE_REGISTRY;
  public static final ResourceKey<Registry<Potion>> POTION = Registry.POTION_REGISTRY;
  public static final ResourceKey<Registry<RecipeSerializer<?>>> RECIPE_SERIALIZER = Registry.RECIPE_SERIALIZER_REGISTRY;
  public static final ResourceKey<Registry<RecipeType<?>>> RECIPE_TYPE = Registry.RECIPE_TYPE_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<RootPlacerType<?>>> ROOT_PLACER_TYPE = Registry.ROOT_PLACER_TYPE_REGISTRY;
  public static final ResourceKey<Registry<SoundEvent>> SOUND_EVENT = Registry.SOUND_EVENT_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<Structure>> STRUCTURE = Registry.STRUCTURE_REGISTRY;
//? if >=1.18.2
  public static final ResourceKey<Registry<StructurePieceType>> STRUCTURE_PIECE = Registry.STRUCTURE_PIECE_REGISTRY;
//? if >=1.18.2
  public static final ResourceKey<Registry<StructureSet>> STRUCTURE_SET = Registry.STRUCTURE_SET_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<StructureType<?>>> STRUCTURE_TYPE = Registry.STRUCTURE_TYPE_REGISTRY;
  public static final ResourceKey<Registry<TreeDecoratorType<?>>> TREE_DECORATOR_TYPE = Registry.TREE_DECORATOR_TYPE_REGISTRY;
//? if >=1.19
  public static final ResourceKey<Registry<WorldPreset>> WORLD_PRESET = Registry.WORLD_PRESET_REGISTRY;
  public static final ResourceKey<Registry<net.minecraft.world.level.storage.loot.LootTable>> LOOT_TABLE = ResourceKey.createRegistryKey(new net.minecraft.resources.ResourceLocation("loot_table"));
  public static final ResourceKey<Registry<net.minecraft.world.item.crafting.Recipe<?>>> RECIPE = ResourceKey.createRegistryKey(new net.minecraft.resources.ResourceLocation("recipe"));
}
*///?}
