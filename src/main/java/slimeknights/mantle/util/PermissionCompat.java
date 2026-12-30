package slimeknights.mantle.util;

//? if >=26.1 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSetSupplier;

/^* Checks permissions with the levels from before Minecraft had a permission system ^/
public class PermissionCompat {
  private PermissionCompat() {}

  /^* Checks if the source has the given level, from 0 to 4 ^/
  public static boolean hasPermission(PermissionSetSupplier source, int level) {
    return level <= 0 || source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
  }

  //? if >=26.4 {
  /^/^¹* Requirement for a command that needs the given level ¹^/
  public static <T extends PermissionSetSupplier> net.minecraft.server.permissions.PermissionProviderCheck<T> requires(int level) {
    return new net.minecraft.server.permissions.PermissionProviderCheck<>(new net.minecraft.server.permissions.PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(level))));
  }

  /^¹* Requirement for a command that needs the given level only if the debug info is reduced ¹^/
  public static <T extends PermissionSetSupplier> net.minecraft.server.permissions.PermissionProviderCheck<T> requiresDebugInfoOr(int level) {
    return new net.minecraft.server.permissions.PermissionProviderCheck<>(new DebugInfoCheck(new net.minecraft.server.permissions.PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.byId(level)))));
  }

  /^¹* Passes for everyone unless the server has reduced debug info. Never saved, so it has no codec of its own ¹^/
  private record DebugInfoCheck(net.minecraft.server.permissions.PermissionCheck.Require level) implements net.minecraft.server.permissions.PermissionCheck {
    @Override
    public boolean check(net.minecraft.server.permissions.PermissionSet permissions) {
      net.minecraft.server.MinecraftServer server = RegistryCompat.getServer();
      return server != null && !server.overworld().getGameRules().get(net.minecraft.world.level.gamerules.GameRules.REDUCED_DEBUG_INFO) || level.check(permissions);
    }

    @Override
    public com.mojang.serialization.MapCodec<? extends net.minecraft.server.permissions.PermissionCheck> codec() {
      return level.codec();
    }
  }
  ^///?}
}
*///?}
