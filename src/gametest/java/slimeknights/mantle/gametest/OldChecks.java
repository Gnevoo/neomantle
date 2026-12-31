package slimeknights.mantle.gametest;

//? if <1.19.3 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;

// Methods that the test helper of Minecraft has since 1.19.3
final class OldChecks {
  private OldChecks() {}

  static void assertTrue(GameTestHelper helper, boolean value, String message) {
    if (!value) {
      helper.fail(message);
    }
  }

  static ItemEntity spawnItem(GameTestHelper helper, Item item, BlockPos pos) {
    return helper.spawnItem(item, pos.getX(), pos.getY(), pos.getZ());
  }
}
*///?}
