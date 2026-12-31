package slimeknights.mantle.item;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import slimeknights.mantle.datagen.MantleTags;

/** Keeps soulbound items in the inventory of players that die */
public final class Soulbound {
  private Soulbound() {}

  /** Checks if an item stays with the player on death, for items that are soulbound depending on their contents */
  @FunctionalInterface
  public interface Check {
    Event<Check> EVENT = EventFactory.createArrayBacked(Check.class, listeners -> (player, stack) -> {
      for (Check listener : listeners) {
        if (listener.isSoulbound(player, stack)) {
          return true;
        }
      }
      return false;
    });

    boolean isSoulbound(Player player, ItemStack stack);
  }

  /** Checks if the stack must stay in the inventory instead of dropping when the player dies */
  public static boolean keepOnDeath(Player player, ItemStack stack) {
    return /*? if <1.19.4 {*//*(!(player instanceof net.minecraft.server.level.ServerPlayer) || player.getClass() == net.minecraft.server.level.ServerPlayer.class)*//*?} else {*/!(player instanceof FakePlayer)/*?}*/ && (stack.is(MantleTags.Items.SOULBOUND) || Check.EVENT.invoker().isSoulbound(player, stack));
  }

  /** Registers the event that gives the items back */
  public static void init() {
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
      // the game copies the inventory itself in the other cases
      if (!alive && !oldPlayer.isSpectator() && !newPlayer.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
        restore(oldPlayer.getInventory(), newPlayer);
      }
    });
  }

  /** Moves whatever stayed in the old inventory to the same slots of the new one */
  private static void restore(Inventory oldInventory, Player player) {
    Inventory inventory = player.getInventory();
    for (int i = 0; i < oldInventory.getContainerSize(); i++) {
      ItemStack stack = oldInventory.removeItemNoUpdate(i);
      if (stack.isEmpty()) {
        continue;
      }
      if (inventory.getItem(i).isEmpty()) {
        inventory.setItem(i, stack);
      } else if (!inventory.add(stack)) {
        player.drop(stack, false/*? if >=26.3 {*//*, net.minecraft.util.Prediction.SERVER_ONLY*//*?}*/);
      }
    }
  }
}
