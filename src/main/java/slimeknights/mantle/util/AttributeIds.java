package slimeknights.mantle.util;

//? if <1.21 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/^* Attribute modifiers have a UUID instead of a name ^/
public final class AttributeIds {
  private AttributeIds() {}

  /^* Gets the UUID for a name, always the same one ^/
  public static UUID uuid(ResourceLocation id) {
    return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
  }

  /^* Creates a modifier from its name ^/
  public static AttributeModifier modifier(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
    return new AttributeModifier(uuid(id), id.toString(), amount, operation);
  }

  /^* Creates a modifier for one of the UUID that vanilla defines ^/
  public static AttributeModifier modifier(UUID id, double amount, AttributeModifier.Operation operation) {
    return new AttributeModifier(id, "Weapon modifier", amount, operation);
  }
}
*///?}
