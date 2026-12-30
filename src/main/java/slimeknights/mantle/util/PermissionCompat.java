package slimeknights.mantle.util;

//? if >=26.1 {
/*import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSetSupplier;

/^* Checks permissions with the levels from before Minecraft had a permission system ^/
public class PermissionCompat {
  private PermissionCompat() {}

  /^* Checks if the source has the given level, from 0 to 4 ^/
  public static boolean hasPermission(PermissionSetSupplier source, int level) {
    return level <= 0 || source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
  }
}
*///?}
