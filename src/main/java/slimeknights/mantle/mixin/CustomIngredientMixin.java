package slimeknights.mantle.mixin;

//? if <1.19 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.compat.ingredient.VanillaIngredient;

// Reads the custom ingredients, which the Fabric API does since 1.19
@Mixin(Ingredient.class)
abstract class CustomIngredientMixin {
  @Inject(method = "fromJson", at = @At("HEAD"), cancellable = true)
  private static void mantle$readJson(JsonElement json, CallbackInfoReturnable<Ingredient> cir) {
    if (json != null && json.isJsonObject() && json.getAsJsonObject().has(VanillaIngredient.TYPE_KEY)) {
      cir.setReturnValue(VanillaIngredient.read(json.getAsJsonObject()));
    }
  }

  @Inject(method = "valueFromJson", at = @At("HEAD"))
  private static void mantle$checkValue(JsonObject json, CallbackInfoReturnable<?> cir) {
    if (json.has(VanillaIngredient.TYPE_KEY)) {
      throw new IllegalArgumentException("Custom ingredient cannot be used inside an array ingredient. You can replace the array by a fabric:any ingredient.");
    }
  }

  @Inject(method = "fromNetwork", at = @At("HEAD"), cancellable = true)
  private static void mantle$readBuffer(FriendlyByteBuf buffer, CallbackInfoReturnable<Ingredient> cir) {
    int index = buffer.readerIndex();
    if (buffer.readVarInt() == VanillaIngredient.PACKET_MARKER) {
      cir.setReturnValue(VanillaIngredient.read(buffer));
    } else {
      buffer.readerIndex(index);
    }
  }
}
*///?}
