package slimeknights.mantle.client.model;

//? if >=1.21.2 {
/*import net.minecraft.client.multiplayer.ClientLevel;
/^? if >=1.21.4 {^//^import slimeknights.mantle.client.model.item.BakedOverrides;^//^?} else {^/import net.minecraft.client.renderer.block.model.BakedOverrides;/^?}^/
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/^* Overrides that choose the model in code, as all of them could before Minecraft 1.21.2 ^/
public abstract class DynamicOverrides extends BakedOverrides {
  /^*
   * Gets the model for the stack
   * @param original  Model returned when the stack does not change it, null when vanilla will use the original on null
   ^/
  @Nullable
  public abstract BakedModel resolve(@Nullable BakedModel original, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);

  @Nullable
  @Override
  public BakedModel findOverride(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    return resolve(null, stack, level, entity, seed);
  }

  /^* Gets the model for the stack from any overrides ^/
  @Nullable
  public static BakedModel resolve(BakedOverrides overrides, @Nullable BakedModel original, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    BakedModel model = overrides.findOverride(stack, level, entity, seed);
    return model == null ? original : model;
  }
}
*///?}
