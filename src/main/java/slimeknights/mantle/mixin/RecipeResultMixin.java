package slimeknights.mantle.mixin;

//? if <1.20.2 {
/*import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.compat.recipe.RecipeResults;

// Reads the NBT of the results of crafting recipes
@Mixin(ShapedRecipe.class)
abstract class RecipeResultMixin {
  @ModifyReturnValue(method = /^? if <1.17 {^//^"itemFromJson"^//^?} else {^/"itemStackFromJson"/^?}^/, at = @At("RETURN"))
  private static ItemStack mantle$readNbt(ItemStack original, JsonObject json) {
    return json.has(RecipeResults.NBT_KEY) ? RecipeResults.setNbt(original, GsonHelper.getAsString(json, RecipeResults.NBT_KEY)) : original;
  }
}
*///?} elif <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.compat.recipe.RecipeResults;

// Reads the NBT of the results of crafting recipes
@Mixin(/^? if >=1.20.3 {^/ItemStack.class/^?} else {^//^net.minecraft.world.item.crafting.CraftingRecipeCodecs.class^//^?}^/)
abstract class RecipeResultMixin {
  @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;", remap = false, ordinal = /^? if >=1.20.3 {^/2/^?} else {^//^0^//^?}^/))
  private static Codec<ItemStack> mantle$readNbt(Codec<ItemStack> original) {
    return RecipeResults.withNbt(original);
  }
}
*///?}
