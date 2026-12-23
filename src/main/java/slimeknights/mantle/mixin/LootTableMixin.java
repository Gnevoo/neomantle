package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.loot.LootModifierManager;
import slimeknights.mantle.loot.RootLootTable;

import java.util.function.Consumer;

/** Applies loaded {@link LootModifierManager} modifiers once at the outermost {@link LootTable} roll. */
@Mixin(LootTable.class)
public abstract class LootTableMixin {
  @WrapMethod(method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V")
  private void mantle$modifyLoot(LootContext context, Consumer<ItemStack> output, Operation<Void> original) {
    if (!LootModifierManager.hasModifiers()) {
      original.call(context, output);
      return;
    }
    RootLootTable root = (RootLootTable) context;
    if (root.mantle$isRolling()) {
      original.call(context, output);
      return;
    }
    LootTable previous = root.mantle$getRootTable();
    root.mantle$setRootTable((LootTable) (Object) this);
    try {
      ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
      original.call(context, (Consumer<ItemStack>) loot::add);
      for (ItemStack stack : LootModifierManager.modify(loot, context)) {
        output.accept(stack);
      }
    } finally {
      root.mantle$setRootTable(previous);
    }
  }
}
