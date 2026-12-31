package slimeknights.mantle.compat.registry;

//? if <1.19.3 {
/*import net.minecraft.core.DefaultedRegistry;
//? if >=1.19
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.StatType;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;

// The registries of the game, which were in Registry until 1.19.3
public final class BuiltInRegistries {
  private BuiltInRegistries() {}

  public static final Registry<Attribute> ATTRIBUTE = Registry.ATTRIBUTE;
//? if >=1.19
  public static final Registry<BannerPattern> BANNER_PATTERN = Registry.BANNER_PATTERN;
  public static final DefaultedRegistry<Block> BLOCK = Registry.BLOCK;
  public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = Registry.BLOCK_ENTITY_TYPE;
//? if >=1.19
  public static final Registry<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPE = Registry.COMMAND_ARGUMENT_TYPE;
  public static final Registry<ResourceLocation> CUSTOM_STAT = Registry.CUSTOM_STAT;
  public static final Registry<Enchantment> ENCHANTMENT = Registry.ENCHANTMENT;
  public static final DefaultedRegistry<EntityType<?>> ENTITY_TYPE = Registry.ENTITY_TYPE;
  public static final DefaultedRegistry<Fluid> FLUID = Registry.FLUID;
//? if >=1.19
  public static final Registry<Instrument> INSTRUMENT = Registry.INSTRUMENT;
  public static final DefaultedRegistry<Item> ITEM = Registry.ITEM;
  public static final Registry<MenuType<?>> MENU = Registry.MENU;
  public static final Registry<MobEffect> MOB_EFFECT = Registry.MOB_EFFECT;
  public static final Registry<ParticleType<?>> PARTICLE_TYPE = Registry.PARTICLE_TYPE;
  public static final DefaultedRegistry<Potion> POTION = Registry.POTION;
  public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER = Registry.RECIPE_SERIALIZER;
  public static final Registry<RecipeType<?>> RECIPE_TYPE = Registry.RECIPE_TYPE;
  public static final Registry<? extends Registry<?>> REGISTRY = Registry.REGISTRY;
  public static final Registry<SoundEvent> SOUND_EVENT = Registry.SOUND_EVENT;
  public static final Registry<StatType<?>> STAT_TYPE = Registry.STAT_TYPE;
}
*///?}
