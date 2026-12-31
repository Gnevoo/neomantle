package slimeknights.mantle.mixin;

//? if >=1.21.2 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.data.LoadedTags;

/^* Lets {@link LoadedTags} read tags before they are applied ^/
@Mixin(MappedRegistry.class)
abstract class MappedRegistryMixin<T> {
  @ModifyReturnValue(method = "prepareTagReload", at = @At("RETURN"))
  private Registry.PendingTags<T> mantle$savePending(Registry.PendingTags<T> pending, @Local(argsOnly = true) TagLoader.LoadResult<T> result) {
    LoadedTags.addPending(pending, result);
    return pending;
  }
}
*///?}
