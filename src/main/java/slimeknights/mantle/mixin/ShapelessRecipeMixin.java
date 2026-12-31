package slimeknights.mantle.mixin;

//? if <1.19 {
/*import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.compat.ingredient.VanillaIngredient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Vanilla only compares the items, so test the stacks when an ingredient needs it
@Mixin(ShapelessRecipe.class)
abstract class ShapelessRecipeMixin {
  @Shadow
  @Final
  NonNullList<Ingredient> ingredients;

  @Inject(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
  private void mantle$testStacks(CraftingContainer container, Level level, CallbackInfoReturnable<Boolean> cir) {
    if (this.ingredients.stream().noneMatch(VanillaIngredient::requiresTesting)) {
      return;
    }
    List<ItemStack> stacks = new ArrayList<>();
    for (int i = 0; i < container.getContainerSize(); i++) {
      if (!container.getItem(i).isEmpty()) {
        stacks.add(container.getItem(i));
      }
    }
    boolean matches = stacks.size() == this.ingredients.size();
    // stack of each ingredient
    int[] used = new int[this.ingredients.size()];
    Arrays.fill(used, -1);
    for (int i = 0; matches && i < stacks.size(); i++) {
      matches = mantle$assign(stacks, i, used, new boolean[used.length]);
    }
    cir.setReturnValue(matches);
  }

  // Finds an ingredient for the stack, moving the other stacks to another one if needed
  @Unique
  private boolean mantle$assign(List<ItemStack> stacks, int stack, int[] used, boolean[] tried) {
    for (int i = 0; i < used.length; i++) {
      if (!tried[i] && this.ingredients.get(i).test(stacks.get(stack))) {
        tried[i] = true;
        if (used[i] == -1 || mantle$assign(stacks, used[i], used, tried)) {
          used[i] = stack;
          return true;
        }
      }
    }
    return false;
  }
}
*///?}
