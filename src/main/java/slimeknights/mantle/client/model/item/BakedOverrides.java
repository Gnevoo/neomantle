package slimeknights.mantle.client.model.item;

//? if >=1.21.4 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/^* Models that replace another depending on the stack, vanilla does not have them since Minecraft 1.21.4 ^/
public class BakedOverrides {
  public static final BakedOverrides EMPTY = new BakedOverrides();

  private final List<Entry> entries;

  protected BakedOverrides() {
    this.entries = List.of();
  }

  public BakedOverrides(ModelBaker baker, List<ItemOverride> overrides) {
    // the last one that matches is used
    this.entries = overrides.reversed().stream()
      /^? if >=1.21.5 {^//^.map(override -> new Entry(override.predicates(), slimeknights.mantle.client.model.geometry.ModelBaking.bake(baker.getModel(override.model()), baker, BlockModelRotation.X0_Y0)))^//^?} else {^/.map(override -> new Entry(override.predicates(), baker.bake(override.model(), BlockModelRotation.X0_Y0)))/^?}^/
      .toList();
  }

  /^* Gets the model for the stack, null to keep the original ^/
  @Nullable
  public BakedModel findOverride(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    for (Entry entry : entries) {
      if (entry.matches(stack, level, entity, seed)) {
        return entry.model;
      }
    }
    return null;
  }

  /^* Gets the overrides of the model, {@link #EMPTY} if it has none ^/
  public static BakedOverrides of(BakedModel model) {
    return model instanceof Holder holder ? holder.overrides() : EMPTY;
  }

  /^* Model with overrides ^/
  public interface Holder {
    BakedOverrides overrides();
  }

  private record Entry(List<ItemOverride.Predicate> predicates, BakedModel model) {
    private boolean matches(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
      for (ItemOverride.Predicate predicate : predicates) {
        ItemPropertyFunction property = ItemProperties.getProperty(stack.getItem(), predicate.property());
        // properties that the item does not have are below any value
        if (property == null || property.call(stack, level, entity, seed) < predicate.value()) {
          return false;
        }
      }
      return true;
    }
  }
}
*///?}
