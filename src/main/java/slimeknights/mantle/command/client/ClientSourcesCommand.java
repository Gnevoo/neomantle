package slimeknights.mantle.command.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.command.SourcesCommand;
import slimeknights.mantle.command.SourcesCommand.SourceFolder;

import java.util.ArrayList;
import java.util.List;

/** Command to list all sources for a file in a resource pack */
public class ClientSourcesCommand {
  /** List of subcommands to add */
  private static final List<SourceFolder<FabricClientCommandSource>> FOLDERS = new ArrayList<>();

  /** Registers this command with the builder */
  public static void register(LiteralArgumentBuilder<FabricClientCommandSource> subCommand) {
    subCommand.then(ClientCommandManager.literal("path")
      .then(ClientCommandManager.argument("path", ResourceLocationArgument.id())
        .executes(context -> run(context, context.getArgument("path", ResourceLocation.class)))));
    for (SourceFolder<FabricClientCommandSource> source : FOLDERS) {
      subCommand.then(ClientCommandManager.literal(source.argument())
        .then(ClientCommandManager.argument("id", ResourceLocationArgument.id()).suggests(source.suggestionProvider())
          .executes(context -> run(context, source.folder(), context.getArgument("id", ResourceLocation.class), source.extension()))));
    }
  }

  /** Lists the resource packs with the file */
  private static int run(CommandContext<FabricClientCommandSource> context, ResourceLocation path) throws CommandSyntaxException {
    List<String> packs = SourcesCommand.findPacks(context.getSource().getClient().getResourceManager(), path);
    context.getSource().sendFeedback(SourcesCommand.formatPacks(path, packs));
    return packs.size();
  }

  /** Runs the command for a specific folder */
  private static int run(CommandContext<FabricClientCommandSource> context, String folder, ResourceLocation id, String extension) throws CommandSyntaxException {
    return run(context, id.withPath(folder + '/' + id.getPath() + extension));
  }


  /* Registering interesting folders */

  /** Suggests values using the passed suggestion provider */
  public static void register(String argument, String folder, String extension, SuggestionProvider<FabricClientCommandSource> suggestionProvider) {
    FOLDERS.add(new SourceFolder<>(argument, folder, extension, suggestionProvider));
  }

  public static void registerMinecraft(String folder, SuggestionProvider<FabricClientCommandSource> suggestionProvider) {
    register(folder, folder, ".json", suggestionProvider);
  }
}
