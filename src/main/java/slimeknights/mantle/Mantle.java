package slimeknights.mantle;

import net.fabricmc.api.ModInitializer;
//? if <26.4
//? if >=1.19
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.command.MantleCommand;
import slimeknights.mantle.command.argument.ResourceOrTagKeyArgument;
import slimeknights.mantle.config.Config;
import slimeknights.mantle.config.ConfigSync;
import slimeknights.mantle.data.predicate.MantlePredicates;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.mantle.fluid.transfer.FluidContainerTransferManager;
import slimeknights.mantle.item.LecternBookItem;
import slimeknights.mantle.item.Soulbound;
import slimeknights.mantle.loot.LootTableInjector;
import slimeknights.mantle.loot.MantleLoot;
import slimeknights.mantle.network.MantleNetwork;
import slimeknights.mantle.recipe.MantleRecipes;
//? if >=1.21.2
/*import slimeknights.mantle.recipe.helper.RecipeSync;*/
import slimeknights.mantle.recipe.condition.MantleConditions;
import slimeknights.mantle.recipe.helper.TagPreference;
import slimeknights.mantle.recipe.ingredient.MantleIngredients;
import slimeknights.mantle.registration.MantleRegistrations;
import slimeknights.mantle.registration.ModRegistrar;
import slimeknights.mantle.registration.RegistrationHelper;

/** Entry point of Mantle on both sides, see {@link slimeknights.mantle.client.MantleClient} for the client */
public class Mantle implements ModInitializer {
  public static final String modId = "mantle";
  public static final Logger logger = LogManager.getLogger("Mantle");

  /** Namespace of the tags shared between mods */
  public static final String COMMON = "c";

  @Override
  public void onInitialize() {
    //? if <1.20.5
    /*slimeknights.mantle.compat.component.DataComponentRegistry.trackServer();*/
    //? if <1.19.4
    /*slimeknights.mantle.compat.damage.DamageTypeManager.init();*/
    //? if >=1.17 <1.18.2
    /*slimeknights.mantle.compat.registry.Holders.addTagTypes();*/
    //? if <1.17 {
    /*ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> slimeknights.mantle.compat.tag.OldTags.send(player));
    *///?}
    //? if >=26.1
    /*slimeknights.mantle.util.RegistryCompat.trackServer();*/
    Config.init();
    ConfigSync.init();
    MantleNetwork.registerPackets();
    MantleTags.init();

    // objects
    MantleRegistrations.init();
    MantleRecipes.init();
    MantleLoot.init();
    //? if >=26.4 {
    /*net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.COMMAND_ARGUMENT_TYPE, getResource("resource_or_tag_key"), ResourceOrTagKeyArgument.TYPE);
    *///?} elif <1.19 {
    /*net.minecraft.commands.synchronization.ArgumentTypes.register(getResource("resource_or_tag_key").toString(), RegistrationHelper.genericArgumentType(ResourceOrTagKeyArgument.class), new ResourceOrTagKeyArgument.Info<>());
    // the types of ingredient that the Fabric API has since 1.19
    slimeknights.mantle.compat.ingredient.DefaultCustomIngredients.init();
    *///?} else
    ArgumentTypeRegistry.registerArgumentType(getResource("resource_or_tag_key"), RegistrationHelper.genericArgumentType(ResourceOrTagKeyArgument.class), new ResourceOrTagKeyArgument.Info<>());
    ModRegistrar.of(modId).registerAll();

    // JSON types
    MantleConditions.init();
    MantleIngredients.init();
    //? if >=1.21.2 {
    /*RecipeSync.init();
    net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> slimeknights.mantle.recipe.helper.IngredientHelper.invalidate());
    *///?}
    MantlePredicates.init();

    // data packs
    FluidContainerTransferManager.INSTANCE.init();
    LootTableInjector.init();
    TagPreference.init();

    // behavior
    MantleCommand.init();
    Soulbound.init();
    UseBlockCallback.EVENT.register(LecternBookItem::interactWithBlock);
  }

  /**
   * Gets a resource location for Mantle
   * @param name  Name
   * @return  Resource location instance
   */
  public static ResourceLocation getResource(String name) {
    return ResourceLocation.fromNamespaceAndPath(modId, name);
  }

  /**
   * Gets a resource location for the common namespace, shared between mods
   * @param name  Name
   * @return  Resource location instance
   */
  public static ResourceLocation commonResource(String name) {
    return ResourceLocation.fromNamespaceAndPath(COMMON, name);
  }

  /**
   * Makes a translation key for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static String makeDescriptionId(String base, String name) {
    return Util.makeDescriptionId(base, getResource(name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static MutableComponent makeComponent(String base, String name) {
    return Component.translatable(makeDescriptionId(base, name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @param args  Additional arguments to format strings
   * @return  Translation key
   */
  public static MutableComponent makeComponent(String base, String name, Object... args) {
    return Component.translatableEscape(makeDescriptionId(base, name), args);
  }
}
