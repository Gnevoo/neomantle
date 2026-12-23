package slimeknights.mantle.command;

import com.google.gson.JsonArray;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.loot.LootModifierManager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Command to dump the IDs of the loaded loot modifiers, in the order they are applied */
public class DumpLootModifiers {
  /** Path for saving the loot modifiers */
  private static final String LOOT_MODIFIER_PATH = Mantle.modId + "/loot_modifiers.json";
  /** Message when dumping to the log */
  private static final Component LOOT_MODIFIER_SUCCESS_LOG = Component.translatable("command.mantle.dump_loot_modifiers.success_log");

  /**
   * Registers this sub command with the root command
   * @param subCommand  Command builder
   */
  public static void register(LiteralArgumentBuilder<CommandSourceStack> subCommand) {
    subCommand.requires(sender -> sender.hasPermission(MantleCommand.PERMISSION_EDIT_SPAWN))
              .then(Commands.literal("save").executes(source -> run(source, true)))
              .then(Commands.literal("log").executes(source -> run(source, false)));
  }


  /** Runs the command, dumping the loot modifiers */
  private static int run(CommandContext<CommandSourceStack> context, boolean saveFile) {
    Set<ResourceLocation> ids = LootModifierManager.getIds();
    JsonArray json = new JsonArray();
    for (ResourceLocation id : ids) {
      json.add(id.toString());
    }

    // if requested, save
    if (saveFile) {
      // save file
      File output = new File(DumpAllTagsCommand.getOutputFile(context), LOOT_MODIFIER_PATH);
      Path path = output.toPath();
      try {
        Files.createDirectories(path.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
          writer.write(DumpTagCommand.GSON.toJson(json));
        }
      } catch (IOException ex) {
        Mantle.logger.error("Couldn't save loot modifiers to {}", path, ex);
        context.getSource().sendFailure(Component.translatable("command.mantle.dump_loot_modifiers.save_error", path.toString()));
        return 0;
      }
      context.getSource().sendSuccess(() -> Component.translatable("command.mantle.dump_loot_modifiers.success_save", GeneratePackHelper.getOutputComponent(output)), true);
    } else {
      // print to console
      context.getSource().sendSuccess(() -> LOOT_MODIFIER_SUCCESS_LOG, true);
      Mantle.logger.info("Dump of loot modifiers:\n{}", DumpTagCommand.GSON.toJson(json));
    }
    // return a number to finish
    return ids.size();
  }
}
