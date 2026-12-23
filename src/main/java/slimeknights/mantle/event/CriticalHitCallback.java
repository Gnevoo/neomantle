package slimeknights.mantle.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Changes whether a melee attack of a player is a critical hit and how much it hurts */
@FunctionalInterface
public interface CriticalHitCallback {
  Event<CriticalHitCallback> EVENT = EventFactory.createArrayBacked(CriticalHitCallback.class, listeners -> (player, target, multiplier) -> {
    for (CriticalHitCallback listener : listeners) {
      multiplier = listener.getMultiplier(player, target, multiplier);
    }
    return multiplier;
  });

  /**
   * Gets the multiplier for the damage of the attack
   * @param player      Attacker
   * @param target      Attacked entity
   * @param multiplier  Current multiplier, above 1 if the attack is a critical hit
   * @return  New multiplier. The attack is a critical hit if it is above 1.
   */
  float getMultiplier(Player player, Entity target, float multiplier);
}
