package slimeknights.mantle.recipe.ingredient;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.recipe.helper.LoadableIngredientSerializer;
import slimeknights.mantle.registration.object.FluidObject;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

/** Ingredient that matches a container of fluid */
@SuppressWarnings("unused")  // API
public class FluidContainerIngredient implements /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.IngredientHelper.StackIngredient*//*?} else {*/CustomIngredient/*?}*/ {
  public static final ResourceLocation ID = Mantle.getResource("fluid_container");
  /** Loadable for parsing and serializing this ingredient */
  public static final RecordLoadable<FluidContainerIngredient> LOADABLE = RecordLoadable.create(
    FluidIngredient.LOADABLE.requiredField("fluid", i -> i.fluidIngredient),
    IngredientLoadable.ALLOW_EMPTY.nullableField("display", i -> i.display),
    FluidContainerIngredient::new);
  /** Ingredient serializer instance, registered by {@link MantleIngredients} */
  public static final CustomIngredientSerializer<FluidContainerIngredient> SERIALIZER = new LoadableIngredientSerializer<>(ID, LOADABLE);

  /** Ingredient to use for matching */
  private final FluidIngredient fluidIngredient;
  /** Internal ingredient to display the ingredient recipe viewers */
  @Nullable
  private final Ingredient display;

  protected FluidContainerIngredient(FluidIngredient fluidIngredient, @Nullable Ingredient display) {
    this.fluidIngredient = fluidIngredient;
    this.display = display;
  }

  /** Creates an instance from a fluid ingredient with a display container */
  public static FluidContainerIngredient fromIngredient(FluidIngredient ingredient, Ingredient display) {
    return new FluidContainerIngredient(ingredient, display);
  }

  /** Creates an instance from a fluid ingredient with no display, not recommended */
  public static FluidContainerIngredient fromIngredient(FluidIngredient ingredient) {
    return new FluidContainerIngredient(ingredient, null);
  }

  /** Creates an instance from a fluid ingredient with a display container */
  public static FluidContainerIngredient fromFluid(FluidObject<?> fluid) {
    return fromIngredient(fluid.ingredient(FluidStack.BUCKET), Ingredient.of(fluid.asItem()));
  }

  @Override
  public boolean test(@Nullable ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return false;
    }
    Storage<FluidVariant> storage = ContainerItemContext./*? if <1.19.3 {*//*withInitial*//*?} else {*/withConstant/*?}*/(stack.copyWithCount(1)).find(FluidStorage.ITEM);
    if (storage == null) {
      return false;
    }
    FluidStack contained = null;
    for (StorageView<FluidVariant> view : /*? if <1.19.4 {*//*slimeknights.mantle.compat.CompatUtil.nonEmptyViews(storage)*//*?} else {*/storage.nonEmptyViews()/*?}*/) {
      if (contained != null) {
        return false;
      }
      contained = FluidStack.of(view.getResource(), FluidStack.fromDroplets(view.getAmount()));
    }
    if (contained == null || contained.isEmpty()) {
      return false;
    }
    return fluidIngredient.getAmount(contained.getFluid()) == contained.getAmount() && fluidIngredient.test(contained.getFluid());
  }

  @Override
  public List<ItemStack> getMatchingStacks() {
    // no container? unfortunately hard to display this recipe so show nothing
    if (display == null) {
      return List.of();
    }
    return Arrays.asList(display.getItems());
  }

  @Override
  public boolean requiresTesting() {
    return true;
  }

  @Override
  public CustomIngredientSerializer<?> getSerializer() {
    return SERIALIZER;
  }
}
