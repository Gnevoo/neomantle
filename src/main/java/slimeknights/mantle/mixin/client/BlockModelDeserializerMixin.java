package slimeknights.mantle.mixin.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.model.BlockModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.client.model.geometry.ModelExtension;

/** Reads the {@link ModelExtension} of the models */
@Mixin(BlockModel.Deserializer.class)
abstract class BlockModelDeserializerMixin {
  @ModifyReturnValue(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockModel;", at = @At("RETURN"))
  private BlockModel mantle$readExtension(BlockModel model, @Local(argsOnly = true) JsonElement json, @Local(argsOnly = true) JsonDeserializationContext context) {
    ((ModelExtension.Holder)(Object)model).mantle$setExtension(ModelExtension.read(json.getAsJsonObject(), context));
    return model;
  }
}
