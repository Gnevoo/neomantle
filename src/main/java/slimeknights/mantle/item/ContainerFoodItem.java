package slimeknights.mantle.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import slimeknights.mantle.fluid.FluidStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * Food item with a container that is returned when the item is consumed. Supports eating stackable items with containers.
 * Technically also works for items with no container.
 */
@SuppressWarnings("unused") // API
public class ContainerFoodItem extends Item {
  private final UseAnim useAnim;
  public ContainerFoodItem(Properties props, UseAnim useAnim) {
    super(props);
    this.useAnim = useAnim;
  }

  public ContainerFoodItem(Properties props) {
    this(props, UseAnim.DRINK);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack pStack) {
    return useAnim;
  }

  /** Adds effects to the tooltip */
  public static void addEffectTooltip(FoodProperties food, List<Component> tooltip) {
    // add effects to the tooltip, code based on potion items
    for (PossibleEffect possible : food.effects()) {
      MobEffectInstance effect = possible.effect();
      MutableComponent mutable = Component.translatable(effect.getDescriptionId());
      if (effect.getAmplifier() > 0) {
        mutable = Component.translatable("potion.withAmplifier", mutable, Component.translatable("potion.potency." + effect.getAmplifier()));
      }
      if (effect.getDuration() > 20) {
        mutable = Component.translatable("potion.withDuration", mutable, MobEffectUtil.formatDuration(effect, 1.0f, 20.0f));
      }
      tooltip.add(mutable.withStyle(effect.getEffect().value().getCategory().getTooltipFormatting()));
    }
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
    FoodProperties food = stack.get(DataComponents.FOOD);
    if (food != null) {
      addEffectTooltip(food, tooltip);
    }
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
    ItemStack container = stack.getRecipeRemainder();
    ItemStack result = super.finishUsingItem(stack, level, living);
    Player player = living instanceof Player p ? p : null;
    if (!container.isEmpty() && (player == null || !player.getAbilities().instabuild)) {
      container = container.copy();
      if (result.isEmpty()) {
        return container;
      }
      if (player != null) {
        if (!player.getInventory().add(container)) {
          player.drop(container, false);
        }
      }
    }
    return result;
  }

  /**
   * Fluid containing variant of {@link ContainerFoodItem}.
   * <p>
   * In NeoForge 1.21.1 item capabilities are no longer provided via {@code initCapabilities}; instead the owning mod must
   * register the fluid handler for this item in {@code RegisterCapabilitiesEvent} via
   * {@code event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> item.getFluidHandler(stack), item)}.
   * {@link #getFluidHandler(ItemStack)} builds the handler for that registration.
   */
  public static class FluidContainerFoodItem extends ContainerFoodItem {
    private final Supplier<FluidStack> fluid;
    public FluidContainerFoodItem(Properties props, Supplier<FluidStack> fluid) {
      super(props);
      this.fluid = fluid;
      FluidStorage.combinedItemApiProvider(this).register(this::getFluidStorage);
    }

    /** Creates the storage that empties this item at once, leaving its container */
    @Nullable
    private Storage<FluidVariant> getFluidStorage(ContainerItemContext context) {
      FluidStack contents = fluid.get();
      if (contents.isEmpty()) {
        return null;
      }
      ItemVariant emptied = ItemVariant.of(context.getItemVariant().toStack().getRecipeRemainder());
      return new FullItemFluidStorage(context, full -> emptied, contents.toVariant(), FluidStack.toDroplets(contents.getAmount()));
    }
  }
}
