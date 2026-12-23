package slimeknights.mantle.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Command to dump the harvest tier ordering.
 * <p>
 * Minecraft 1.21 removed the global tool tier ordering and the block tag mapping that this command used to list, so
 * there is no functional equivalent and the command only reports that the feature is unavailable.
 */
public class HarvestTiersCommand {
  /** Message shown since tier ordering no longer exists in 1.21 */
  private static final Component UNSUPPORTED = Component.translatable("command.mantle.harvest_tiers.unsupported");

  /**
   * Registers this sub command with the root command
   * @param subCommand  Command builder
   */
  public static void register(LiteralArgumentBuilder<CommandSourceStack> subCommand) {
    subCommand.requires(sender -> sender.hasPermission(MantleCommand.PERMISSION_EDIT_SPAWN))
              .then(Commands.literal("save").executes(HarvestTiersCommand::unsupported))
              .then(Commands.literal("log").executes(HarvestTiersCommand::unsupported))
              .then(Commands.literal("list").executes(HarvestTiersCommand::unsupported));
  }

  /** Reports that tier ordering is no longer supported */
  private static int unsupported(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
    context.getSource().sendSuccess(() -> UNSUPPORTED, true);
    return 0;
  }
}
