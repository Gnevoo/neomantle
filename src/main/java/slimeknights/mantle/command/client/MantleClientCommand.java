package slimeknights.mantle.command.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
//? if <26.4
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.book.BookLoader;

import java.util.function.Consumer;

/**
 * Root command for all commands in mantle
 */
public class MantleClientCommand {
  /**
   * Name of the root command. Must differ from the server command: the client does not send a command to the server when it knows its root.
   */
  private static final String ROOT = "mantle-client";
  /** Suggestion provider that lists registered book ids */
  public static SuggestionProvider<FabricClientCommandSource> REGISTERED_BOOKS;
  /** Suggestion provider that lists registered book domains */
  public static SuggestionProvider<FabricClientCommandSource> REGISTERED_BOOK_DOMAINS;


  /** Registers all Mantle client command related content */
  @SuppressWarnings("deprecation")
  public static void init() {
    // register arguments
    REGISTERED_BOOKS = /*? if <26.4 {*/SuggestionProviders.register(Mantle.getResource("registered_books"), /*?}*/(context, builder) ->
      SharedSuggestionProvider.suggestResource(BookLoader.getAllBooks(), builder)/*? if <26.4 {*/)/*?}*/;
    REGISTERED_BOOK_DOMAINS = /*? if <26.4 {*/SuggestionProviders.register(Mantle.getResource("registered_book_domains"), /*?}*/(context, builder) ->
      SharedSuggestionProvider.suggest(BookLoader.getAllBooks().stream().map(ResourceLocation::getNamespace).distinct(), builder)/*? if <26.4 {*/)/*?}*/;

    // source command suggestions
    //? if >=1.21.9 {
    /*ClientSourcesCommand.registerMinecraft("atlases", (context, builder)
      -> SharedSuggestionProvider.suggestResource(slimeknights.mantle.client.AtlasCompat.atlasIds(), builder));
    *///?} else {
    FileToIdConverter atlases = new FileToIdConverter("textures/atlas", ".png");
    ClientSourcesCommand.registerMinecraft("atlases", (context, builder)
      -> SharedSuggestionProvider.suggestResource(Minecraft.getInstance().getModelManager().atlases.atlases.keySet().stream().map(atlases::fileToId), builder));
    //?}
    ClientSourcesCommand.registerMinecraft("blockstates", (context, builder)
      -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.BLOCK.keySet(), builder));
    ClientSourcesCommand.register("item_models", "models/item", ".json", (context, builder)
      -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(), builder));

    // add command listener
    //? if <1.19 {
    /*registerCommand(ClientCommandManager.DISPATCHER, CommandBuildContext.INSTANCE);
    *///?} else {
    ClientCommandRegistrationCallback.EVENT.register(MantleClientCommand::registerCommand);
    //?}
  }

  /** Registers a sub command for the root Mantle client command */
  private static void register(LiteralArgumentBuilder<FabricClientCommandSource> root, String name, Consumer<LiteralArgumentBuilder<FabricClientCommandSource>> consumer) {
    LiteralArgumentBuilder<FabricClientCommandSource> subCommand = ClientCommandManager.literal(name);
    consumer.accept(subCommand);
    root.then(subCommand);
  }

  /** Registers the Mantle client command */
  private static void registerCommand(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext buildContext) {
    LiteralArgumentBuilder<FabricClientCommandSource> builder = ClientCommandManager.literal(ROOT);

    // sub commands
    register(builder, "book", BookCommand::register);
    register(builder, "clear_book_cache", ClearBookCacheCommand::register);
    register(builder, "sources", ClientSourcesCommand::register);

    // register final command
    dispatcher.register(builder);
  }
}
