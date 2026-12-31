package slimeknights.mantle.command;

import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Either;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
//? if >=1.19.3
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
//? if >=26.4 {
/*import slimeknights.mantle.command.argument.ResourceOrTagKeyArgument;
*///?} else
//? if >=1.19.3
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.array.ArrayLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.data.predicate.item.ItemPredicate;
//? if >=1.21.2
/*import slimeknights.mantle.recipe.helper.RecipeHelper;*/
import slimeknights.mantle.util.JsonHelper;

import javax.annotation.Nullable;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Command to disable recipes based on various presets or by ID.
 * @see RemoveDataCommand
 */
public class RemoveRecipesCommand {
  // success
  /** Translation key for successfully removing recipes */
  private static final String KEY_SUCCESS = Mantle.makeDescriptionId("command", "remove_recipes");

  // failure
  /** Error on invalid item or tag ID */
  private static final DynamicCommandExceptionType ITEM_NOT_FOUND = new DynamicCommandExceptionType(id -> Mantle.makeComponent("command", "item.not_found", id));
  /** Error on invalid preset */
  private static final DynamicCommandExceptionType PRESET_NOT_FOUND = new DynamicCommandExceptionType(id -> Mantle.makeComponent("command", "remove_recipes.preset_not_found", id));

  // presets
  /** Loadable for saving a list of recipe types */
  public static final Loadable<List<RecipeType<?>>> RECIPE_TYPES = Loadables.RECIPE_TYPE.list(ArrayLoadable.COMPACT);
  /** Folder containing all preset JSONs */
  public static FileToIdConverter PRESETS = FileToIdConverter.json("mantle/remove_recipes");

  /** Suggestion builder for recipe IDs */
  private static final SuggestionProvider<CommandSourceStack> SUGGESTS_RECIPES = /*? if >=26.4 {*//*slimeknights.mantle.command.argument.SuggestionCompat.server(*//*?}*/(context, builder)
    -> SharedSuggestionProvider.suggestResource(/*? if >=26.4 {*//*context.getSource().server().getRecipeManager().getRecipes().stream().map(holder -> holder.id().location())*//*?} elif >=1.21.2 {*//*context.getSource().getServer().getRecipeManager().getRecipes().stream().map(holder -> holder.id().location())*//*?} else {*/context.getSource().getRecipeNames()/*?}*/, builder)/*? if >=26.4 {*//*)*//*?}*/;
  /** Suggests presets for the command */
  private static final SuggestionProvider<CommandSourceStack> SUGGEST_PRESETS = SourcesCommand.suggestFolder(PRESETS);

  /**
   * Registers this sub command with the root command
   *
   * @param subCommand Command builder
   * @param context    Context to fetch the recipe type argument
   */
  public static void register(LiteralArgumentBuilder<CommandSourceStack> subCommand, CommandBuildContext context) {
    subCommand
      .then(Commands.literal("preset")
        .then(Commands.argument("preset", ResourceLocationArgument.id()).suggests(SUGGEST_PRESETS)
          .executes(RemoveRecipesCommand::runPreset)))
      .then(Commands.literal("result")
        .then(Commands.argument("recipe_type", /*? if <1.18.2 {*//*ResourceLocationArgument.id()).suggests((source, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggestResource(net.minecraft.core.Registry.RECIPE_TYPE.keySet(), builder)*//*?} elif <1.19.3 {*//*net.minecraft.commands.arguments.ResourceKeyArgument.key(Registries.RECIPE_TYPE)*//*?} elif >=26.4 {*//*ResourceArgument.resource(Registries.RECIPE_TYPE)*//*?} else {*/ResourceArgument.resource(context, Registries.RECIPE_TYPE)/*?}*/)
          .then(Commands.argument("result", /*? if <1.19 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate()*//*?} elif <1.19.3 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate(context)*//*?} elif >=26.4 {*//*ResourceOrTagKeyArgument.registry(Registries.ITEM)*//*?} else {*/ResourceOrTagKeyArgument.resourceOrTagKey(Registries.ITEM)/*?}*/)
            .executes(RemoveRecipesCommand::runByResult)
            .then(Commands.argument("input", /*? if <1.19 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate()*//*?} elif <1.19.3 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate(context)*//*?} elif >=26.4 {*//*ResourceOrTagKeyArgument.registry(Registries.ITEM)*//*?} else {*/ResourceOrTagKeyArgument.resourceOrTagKey(Registries.ITEM)/*?}*/)
              .executes(RemoveRecipesCommand::runResultInput)))))
      .then(Commands.literal("input")
        .then(Commands.argument("recipe_type", /*? if <1.18.2 {*//*ResourceLocationArgument.id()).suggests((source, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggestResource(net.minecraft.core.Registry.RECIPE_TYPE.keySet(), builder)*//*?} elif <1.19.3 {*//*net.minecraft.commands.arguments.ResourceKeyArgument.key(Registries.RECIPE_TYPE)*//*?} elif >=26.4 {*//*ResourceArgument.resource(Registries.RECIPE_TYPE)*//*?} else {*/ResourceArgument.resource(context, Registries.RECIPE_TYPE)/*?}*/)
          .then(Commands.argument("input", /*? if <1.19 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate()*//*?} elif <1.19.3 {*//*net.minecraft.commands.arguments.item.ItemPredicateArgument.itemPredicate(context)*//*?} elif >=26.4 {*//*ResourceOrTagKeyArgument.registry(Registries.ITEM)*//*?} else {*/ResourceOrTagKeyArgument.resourceOrTagKey(Registries.ITEM)/*?}*/)
            .executes(RemoveRecipesCommand::runByInput))))
      .then(Commands.literal("id")
        .then(Commands.argument("recipe", ResourceLocationArgument.id()).suggests(SUGGESTS_RECIPES)
          .executes(RemoveRecipesCommand::byId)));
  }

  /** Gets the item predicate */
  @SuppressWarnings("deprecation")
  private static Predicate<Item> getPredicate(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
    //? if <1.19.3 {
    /*Predicate<net.minecraft.world.item.ItemStack> predicate = net.minecraft.commands.arguments.item.ItemPredicateArgument.getItemPredicate(context, name);
    return item -> predicate.test(new net.minecraft.world.item.ItemStack(item));
    *///?} elif >=26.4 {
    /*ResourceOrTagKeyArgument.Result result = ResourceOrTagKeyArgument.get(context, name);
    Either<ResourceKey<Item>, TagKey<Item>> items = result.isTag() ? Either.right(result.tag(Registries.ITEM)) : Either.left(ResourceKey.create(Registries.ITEM, result.location()));
    return items.map(
      key -> item -> item.builtInRegistryHolder().is(key),
      tag -> item -> item.builtInRegistryHolder().is(tag));
    *///?} else {
    Either<ResourceKey<Item>, TagKey<Item>> items = ResourceOrTagKeyArgument.getResourceOrTagKey(context, name, Registries.ITEM, ITEM_NOT_FOUND).unwrap();
    return items.map(
      key -> item -> item.builtInRegistryHolder().is(key),
      tag -> item -> item.builtInRegistryHolder().is(tag));
    //?}
  }

  /** Gets the recipe type */
  private static RecipeType<?> getRecipeType(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    //? if <1.19.3 {
    /*ResourceLocation name = context.getArgument("recipe_type", /^? if <1.18.2 {^//^ResourceLocation.class)^//^?} else {^/ResourceKey.class).location()/^?}^/;
    return net.minecraft.core.Registry.RECIPE_TYPE.getOptional(name).orElseThrow(() -> new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(Component.literal("Unknown recipe type " + name)).create());
    *///?} else
    return ResourceArgument.getResource(context, "recipe_type", Registries.RECIPE_TYPE).value();
  }

  /** Runs the command for provided arguments */
  private static int runByResult(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    long startTime = System.nanoTime();
    return run(context, List.of(getRecipeType(context)), getPredicate(context, "result"), null, startTime);
  }

  /** Runs the command for provided arguments */
  private static int runByInput(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    long startTime = System.nanoTime();
    return run(context, List.of(getRecipeType(context)), null, getPredicate(context, "input"), startTime);
  }

  /** Runs the command for provided arguments */
  private static int runResultInput(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    long startTime = System.nanoTime();
    return run(context, List.of(getRecipeType(context)), getPredicate(context, "result"), getPredicate(context, "input"), startTime);
  }

  /** Runs the command using a JSON preset */
  private static int runPreset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    long startTime = System.nanoTime();
    ResourceLocation preset = ResourceLocationArgument.getId(context, "preset");

    // load in the preset JSON
    ResourceLocation presetLocation = PRESETS.idToFile(preset);
    ServerLevel level = context.getSource().getLevel();
    Optional<Resource> resource = /*? if <1.17 {*//*slimeknights.mantle.compat.resource.Resources.get(level.getServer().resources.getResourceManager(), *//*?} else {*/level.getServer().getResourceManager().getResource(/*?}*/presetLocation);
    if (resource.isPresent()) {
      JsonObject json = JsonHelper.getJson(resource.get(), presetLocation);
      if (json != null) {
        try {
          // parse the preset
          IJsonPredicate<Item> remove = ItemPredicate.LOADER.getOrDefault(json, "result");
          IJsonPredicate<Item> input = ItemPredicate.LOADER.getOrDefault(json, "input");
          List<RecipeType<?>> recipeTypes = RECIPE_TYPES.getIfPresent(json, "recipe_type");

          // run command
          return run(context, recipeTypes,
            // map any to null to allow quick evaluation
            remove == ItemPredicate.ANY ? null : remove::matches,
            input == ItemPredicate.ANY ? null : input::matches,
            startTime);
        } catch (RuntimeException e) {
          Mantle.logger.error("Failed to parse preset {} from {} in pack '{}'", preset, presetLocation, resource.get().sourcePackId(), e);
        }
      }
    } else {
      Mantle.logger.error("Failed to locate preset {} from {}", preset, presetLocation);
    }
    throw PRESET_NOT_FOUND.create(preset);
  }

  /** Finds all advancements relevant to the given list of recipes and places their IDs in {@code advancements}. */
  private static void findAdvancements(ServerLevel level, List<ResourceLocation> recipes, List<ResourceLocation> advancements) {
    Set<ResourceLocation> isRelevant = new HashSet<>(recipes);
    //? if >=1.20.2 {
    for (AdvancementHolder advancement : level.getServer().getAdvancements().getAllAdvancements()) {
      for (/*? if >=1.21.2 {*//*var*//*?} else {*/ResourceLocation/*?}*/ reward : advancement.value().rewards().recipes()) {
        if (isRelevant.contains(reward/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?} else {*//*?}*/)) {
          advancements.add(advancement.id());
        }
      }
    }
    //?} else {
    /*for (net.minecraft.advancements.Advancement advancement : level.getServer().getAdvancements().getAllAdvancements()) {
      for (ResourceLocation reward : /^? if <1.17 {^//^advancement.getRewards().recipes^//^?} else {^/advancement.getRewards().getRecipes()/^?}^/) {
        if (isRelevant.contains(reward)) {
          advancements.add(advancement.getId());
        }
      }
    }
    *///?}
  }

  /** Saves the JSON that removes a recipe or advancement at the given ID */
  private static boolean saveJson(Path data, String folder, ResourceLocation id, JsonObject json) {
    Path path = data.resolve(id.getNamespace() + '/' + folder + '/' + id.getPath() + ".json");
    return GeneratePackHelper.saveJson(json, path);
  }

  /** Saves the JSON that removes a recipe or advancement at each of the given IDs */
  private static int saveJsons(Path data, String folder, List<ResourceLocation> ids, JsonObject json) {
    int successes = 0;
    for (ResourceLocation id : ids) {
      if (saveJson(data, folder, id, json)) {
        successes += 1;
      }
    }
    return successes;
  }


  /** Runs the command */
  @SuppressWarnings("unchecked")  // not like we are using the generics at all
  private static <I extends RecipeInput, T extends Recipe<I>> int run(CommandContext<CommandSourceStack> context, List<RecipeType<?>> recipeTypes, @Nullable Predicate<Item> removeResult, @Nullable Predicate<Item> removeInput, long startTime) {
    // iterate all recipes for the type storing recipes that craft the tag
    ServerLevel level = context.getSource().getLevel();
    RegistryAccess access = level.registryAccess();
    List<ResourceLocation> recipes = new ArrayList<>();
    for (RecipeType<?> recipeType : recipeTypes) {
      for (RecipeHolder<T> holder : /*? if >=1.21.2 {*//*level.getRecipeManager().byType((RecipeType<T>) recipeType)*//*?} elif >=1.20.2 {*/level.getRecipeManager().getAllRecipesFor((RecipeType<T>) recipeType)/*?} else {*//*RecipeHolder.getAllRecipesFor(level.getRecipeManager(), (RecipeType<T>) recipeType)*//*?}*/) {
        Recipe<I> recipe = holder.value();
        // result must match or not be requested
        if (removeResult == null || removeResult.test(/*? if >=1.21.2 {*//*RecipeHelper.getResultItem(recipe, access)*//*?} elif <1.19.4 {*//*recipe.getResultItem()*//*?} else {*/recipe.getResultItem(access)/*?}*/.getItem())) {
          // no input predicate? we are done
          if (removeInput == null) {
            recipes.add(holder.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?} else {*//*?}*/);
          } else {
            // at least one ingredient must match the ingredient predicate
            ingredientLoop:
            for (Ingredient ingredient : /*? if >=1.21.2 {*//*RecipeHelper.getIngredients(recipe)*//*?} else {*/recipe.getIngredients()/*?}*/) {
              for (ItemStack stack : ingredient.getItems()) {
                if (removeInput.test(stack.getItem())) {
                  recipes.add(holder.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?} else {*//*?}*/);
                  break ingredientLoop;
                }
              }
            }
          }
        }
      }
    }

    // find advancements that grant those recipes
    List<ResourceLocation> advancements = new ArrayList<>();
    findAdvancements(level, recipes, advancements);

    // determine the path for the resulting datapack
    Path pack = GeneratePackHelper.getDatapackPath(level.getServer());
    GeneratePackHelper.saveMcmeta(pack);

    // create the object for removing recipes
    JsonObject removeJson = GeneratePackHelper.makeConditionRemoveJson();

    // save all the removals
    Path data = pack.resolve(PackType.SERVER_DATA.getDirectory());
    int recipeSuccesses = saveJsons(data, "recipe", recipes, removeJson);
    int advancementSuccesses = saveJsons(data, "advancement", advancements, removeJson);

    // send success
    float time = (System.nanoTime() - startTime) / 1000000f;
    context.getSource().sendSuccess(() -> Component.translatable(KEY_SUCCESS, recipeSuccesses, time, GeneratePackHelper.getOutputComponent(pack)), true);
    return recipeSuccesses + advancementSuccesses;
  }

  /** Removes a recipe by ID */
  private static int byId(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    long startTime = System.nanoTime();
    ResourceLocation id = ResourceLocationArgument.getId(context, "recipe");

    // determine the path for the resulting datapack
    Path pack = GeneratePackHelper.getDatapackPath(context.getSource().getServer());
    GeneratePackHelper.saveMcmeta(pack);

    // find advancements that grant those recipes
    List<ResourceLocation> advancements = new ArrayList<>();
    findAdvancements(context.getSource().getLevel(), List.of(id), advancements);

    // create the object for removing recipes
    Path data = pack.resolve(PackType.SERVER_DATA.getDirectory());
    Path path = data.resolve(id.getNamespace() + "/recipe/" + id.getPath() + ".json");
    if (!GeneratePackHelper.saveConditionRemove(path)) {
      throw GeneratePackHelper.FAILED_SAVE.create(id);
    }

    // create the object for removing advancements
    int advancementSuccesses = saveJsons(data, "advancement", advancements, GeneratePackHelper.makeConditionRemoveJson());

    // send success
    float time = (System.nanoTime() - startTime) / 1000000f;
    context.getSource().sendSuccess(() -> Component.translatable(KEY_SUCCESS, 1, time, GeneratePackHelper.getOutputComponent(pack)), true);
    return 1 + advancementSuccesses;
  }
}
