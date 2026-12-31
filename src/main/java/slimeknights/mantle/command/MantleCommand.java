package slimeknights.mantle.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.GameRules;
import slimeknights.mantle.command.argument.TagSourceArgument;
import slimeknights.mantle.command.tags.ModifyTagCommand;

import java.util.function.Consumer;

/**
 * Root command for all commands in mantle
 */
public class MantleCommand {
  /** Permission level that allows a user to build in spawn protected areas */
  public static final int PERMISSION_EDIT_SPAWN = 1;
  /** Permission level that can run standard game commands, used by command blocks and functions */
  public static final int PERMISSION_GAME_COMMANDS = 2;
  /** Standard permission level for server operators */
  public static final int PERMISSION_PLAYER_COMMANDS = 3;
  /** Permission level for the server owner, server console, or the player in single player */
  public static final int PERMISSION_OWNER = 4;
  //? if >=1.21.11 <26.1 {
  /*
  /^* The permissions are a set since this version, which still knows the levels ^/
  public static boolean hasPermission(net.minecraft.commands.CommandSourceStack source, int level) {
    return source.permissions().hasPermission(new net.minecraft.server.permissions.Permission.HasCommandLevel(net.minecraft.server.permissions.PermissionLevel.byId(level)));
  }
  *///?}

  /** @deprecated use {@link RegistryArgument#TAG} or {@link TagSourceArgument#TAG} */
  @Deprecated(forRemoval = true)
  public static SuggestionProvider<CommandSourceStack> VALID_TAGS;
  /** @deprecated use {@link RegistryArgument#VALUE} or {@link TagSourceArgument#VALUE} */
  @Deprecated(forRemoval = true)
  public static SuggestionProvider<CommandSourceStack> REGISTRY_VALUES;
  /** @deprecated use {@link RegistryArgument#REGISTRY} or {@link TagSourceArgument#SOURCE} */
  @Deprecated(forRemoval = true)
  public static SuggestionProvider<CommandSourceStack> REGISTRY;

  /** Registers all Mantle command related content */
  public static void init() {
    RegistryArgument.registerSuggestions();
    VALID_TAGS = RegistryArgument.TAG;
    REGISTRY_VALUES = RegistryArgument.VALUE;
    REGISTRY = RegistryArgument.REGISTRY;
    TagSourceArgument.registerSuggestions();

    // register interesting sources
    //? if >=1.20.5 {
    SourcesCommand.register(Registries.LOOT_TABLE.location().getPath(), (context, builder)
      -> SharedSuggestionProvider.suggestResource(context.getSource()./*? if >=26.4 {*//*server()*//*?} else {*/getServer()/*?}*/.reloadableRegistries()/*? if >=1.21.6 {*//*.lookup().lookupOrThrow(Registries.LOOT_TABLE).listElementIds().map(net.minecraft.resources.ResourceKey::location)*//*?} else {*/.getKeys(Registries.LOOT_TABLE)/*?}*/, builder));
    //?} elif <1.20 {
    /*SourcesCommand.register("loot_tables", (context, builder)
      -> SharedSuggestionProvider.suggestResource(context.getSource().getServer().getLootTables().getIds(), builder));
    *///?} else {
    /*SourcesCommand.register("loot_tables", (context, builder)
      -> SharedSuggestionProvider.suggestResource(context.getSource().getServer().getLootData().getKeys(net.minecraft.world.level.storage.loot.LootDataType.TABLE), builder));
    *///?}
    //? if >=1.21 {
    // 1.21 recipes live in the singular "recipe" folder, keep "recipes" as the argument name
    SourcesCommand.register("recipes", Registries.elementsDirPath(Registries.RECIPE), ".json", (context, builder)
    //?} else {
    /*SourcesCommand.register("recipes", "recipes", ".json", (context, builder)
    *///?}
      -> SharedSuggestionProvider.suggestResource(/*? if >=26.4 {*//*context.getSource().server().getRecipeManager().getRecipes().stream().map(holder -> holder.id().location())*//*?} elif >=1.21.2 {*//*context.getSource().getServer().getRecipeManager().getRecipes().stream().map(holder -> holder.id().location())*//*?} else {*/context.getSource().getRecipeNames()/*?}*/, builder));

    // add command listener
    //? if <1.19 {
    /*CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> registerCommand(dispatcher, CommandBuildContext.INSTANCE));
    *///?} else {
    CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> registerCommand(dispatcher, buildContext));
    //?}
  }

  /** Registers a sub command for the root Mantle command */
  private static void register(LiteralArgumentBuilder<CommandSourceStack> root, String name, Consumer<LiteralArgumentBuilder<CommandSourceStack>> consumer) {
    LiteralArgumentBuilder<CommandSourceStack> subCommand = Commands.literal(name);
    consumer.accept(subCommand);
    root.then(subCommand);
  }

  /** Registers the Mantle command */
  private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
    LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("mantle");

    // sub commands
    register(builder, "tags", b -> {
      register(b, "view", ViewTagCommand::register);
      register(b, "entries", DumpTagCommand::register);
      register(b, "dump", DumpAllTagsCommand::register);
      register(b, "for", TagsForCommand::register);
      register(b, "preference", TagPreferenceCommand::register);
      ModifyTagCommand.register(b);
    });
    register(builder, "dump_loot_modifiers", DumpLootModifiers::register);
    register(builder, "harvest_tiers", HarvestTiersCommand::register);
    register(builder, "remove", b -> {
      b = b.requires(sender -> sender.hasPermission(MantleCommand.PERMISSION_GAME_COMMANDS));
      register(b, "recipes", b2 -> RemoveRecipesCommand.register(b2, context));
      //? if >=1.18.2
      RemoveDataCommand.register(b);
    });
    // sources assets is registered as a client command
    register(builder, "sources", b -> {
      register(b, "data", SourcesCommand::register);
    });
    register(builder, "hunger", HungerCommand::register);

    // register final command
    dispatcher.register(builder);
  }

  /* Helpers */

  /**
   * Returns true if the source either does not have reduced debug info or they have the proper level
   * Allows limiting a command that prints debug info to not work in reduced debug info
   * @param source             Command source
   * @param reducedDebugLevel  Level to use when reduced debug info is true
   * @return  True if the command can be run
   */
  public static boolean requiresDebugInfoOrOp(CommandSourceStack source, int reducedDebugLevel) {
    // the level is missing while the command tree is sent to a player that has not joined it yet
    return source.getLevel() != null && !source.getLevel().getGameRules().getBoolean(GameRules.RULE_REDUCEDDEBUGINFO) || source.hasPermission(reducedDebugLevel);
  }
}
