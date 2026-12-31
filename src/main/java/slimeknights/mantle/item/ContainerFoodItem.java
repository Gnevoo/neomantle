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
//? if >=1.20.5 <1.21.2
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
//? if >=1.21.2 {
/*import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
*///?}
import slimeknights.mantle.fluid.FluidStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Food item with a container that is returned when the item is consumed. Supports eating stackable items with containers.
 * Technically also works for items with no container.
 */
@SuppressWarnings("unused") // API
public class ContainerFoodItem extends Item {
  private final UseAnim useAnim;
  public ContainerFoodItem(Properties props, UseAnim useAnim) {
    super(/*? if >=1.21.2 {*//*withAnimation(props, useAnim)*//*?} else {*/props/*?}*/);
    this.useAnim = useAnim;
  }

  public ContainerFoodItem(Properties props) {
    this(props, UseAnim.DRINK);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack pStack) {
    return useAnim;
  }

  //? if >=1.21.2 {
  /*/^* Makes the item be consumed with the given animation, keeping its effects ^/
  public static Properties withAnimation(Properties props, UseAnim useAnim) {
    //? if >=26.1 {
    /^// components are not known until the registries are loaded
    props.componentInitializer = props.componentInitializer.andThen((builder, registries, key) -> {
      if (builder.map.get(DataComponents.CONSUMABLE) instanceof Consumable consumable && consumable.animation() != useAnim) {
        boolean drink = useAnim == UseAnim.DRINK;
        builder.set(DataComponents.CONSUMABLE, new Consumable(consumable.consumeSeconds(), useAnim, drink ? /^¹? if >=26.4 {¹^//^¹java.util.Optional.of(SoundEvents.GENERIC_DRINK)¹^//^¹?} else {¹^/SoundEvents.GENERIC_DRINK/^¹?}¹^/ : consumable.sound(), !drink, consumable.onConsumeEffects()));
      }
    });
    ^///?} else {
    if (props.components.map.get(DataComponents.CONSUMABLE) instanceof Consumable consumable && consumable.animation() != useAnim) {
      boolean drink = useAnim == UseAnim.DRINK;
      props.component(DataComponents.CONSUMABLE, new Consumable(consumable.consumeSeconds(), useAnim, drink ? SoundEvents.GENERIC_DRINK : consumable.sound(), !drink, consumable.onConsumeEffects()));
    }
    //?}
    return props;
  }

  /^* Adds effects to the tooltip ^/
  public static void addEffectTooltip(Consumable food, List<Component> tooltip) {
    addEffectTooltip(food, (Consumer<Component>) tooltip::add);
  }

  /^* Adds effects to the tooltip ^/
  public static void addEffectTooltip(Consumable food, Consumer<Component> tooltip) {
    for (ConsumeEffect effect : food.onConsumeEffects()) {
      if (effect instanceof ApplyStatusEffectsConsumeEffect status) {
        status.effects().forEach(instance -> addEffectTooltip(instance, tooltip));
      }
    }
  }
  *///?} else {
  /** Adds effects to the tooltip */
  public static void addEffectTooltip(FoodProperties food, List<Component> tooltip) {
    addEffectTooltip(food, (Consumer<Component>) tooltip::add);
  }

  /** Adds effects to the tooltip */
  public static void addEffectTooltip(FoodProperties food, Consumer<Component> tooltip) {
    // add effects to the tooltip, code based on potion items
    //? if >=1.20.5 {
    for (PossibleEffect possible : food.effects()) {
      addEffectTooltip(possible.effect(), tooltip);
    }
    //?} else {
    /*for (com.mojang.datafixers.util.Pair<MobEffectInstance, Float> possible : food.getEffects()) {
      addEffectTooltip(possible.getFirst(), tooltip);
    }
    *///?}
  }
  //?}

  /** Adds an effect to the tooltip */
  private static void addEffectTooltip(MobEffectInstance effect, Consumer<Component> tooltip) {
    MutableComponent mutable = Component.translatable(effect.getDescriptionId());
    if (effect.getAmplifier() > 0) {
      mutable = Component.translatable("potion.withAmplifier", mutable, Component.translatable("potion.potency." + effect.getAmplifier()));
    }
    if (effect.getDuration() > 20) {
      mutable = Component.translatable("potion.withDuration", mutable, MobEffectUtil.formatDuration(effect, 1.0f/*? if >=1.20.3 {*/, 20.0f/*?}*/));
    }
    tooltip.accept(mutable.withStyle(effect.getEffect()/*? if >=1.20.5 {*/.value()/*?}*/.getCategory().getTooltipFormatting()));
  }

  //? if >=1.21.5 {
  /*@Override
  public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
    Consumable food = stack.get(DataComponents.CONSUMABLE);
    if (food != null) {
      addEffectTooltip(food, tooltip);
    }
  }
  *///?} elif >=1.21.2 {
  /*@Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
    Consumable food = stack.get(DataComponents.CONSUMABLE);
    if (food != null) {
      addEffectTooltip(food, tooltip);
    }
  }
  *///?} else {
  @Override
  //? if >=1.20.5 {
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
  //?} else {
  /*public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flagIn) {
  *///?}
    FoodProperties food = stack.get(DataComponents.FOOD);
    if (food != null) {
      addEffectTooltip(food, tooltip);
    }
  }
  //?}

  //? if >=1.21.2 {
  /*/^* Checks if crafting with the item leaves a container ^/
  public static boolean hasRemainder(Item item) {
    //? if >=26.1 {
    /^return item.getCraftingRemainder() != null;
    ^///?} else
    return !item.getCraftingRemainder().isEmpty();
  }
  *///?}

  /** Gets the container left by the given stack, empty if there is none */
  public static ItemStack getRemainder(ItemStack stack) {
    //? if >=26.1 {
    /*net.minecraft.world.item.ItemStackTemplate remainder = stack.getCraftingRemainder();
    return remainder == null ? ItemStack.EMPTY : remainder.create();
    *///?} elif >=1.19 <1.19.3 {
    /*return slimeknights.mantle.compat.item.Remainders.get(stack);
    *///?} elif <1.18.2 {
    /*return stack.getItem().hasCraftingRemainingItem() ? new ItemStack(stack.getItem().getCraftingRemainingItem()) : ItemStack.EMPTY;
    *///?} else
    return stack.getRecipeRemainder();
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
    ItemStack container = getRemainder(stack);
    ItemStack result = super.finishUsingItem(stack, level, living);
    Player player = living instanceof Player p ? p : null;
    if (!container.isEmpty() && (player == null || !player.getAbilities().instabuild)) {
      container = container.copy();
      if (result.isEmpty()) {
        return container;
      }
      if (player != null) {
        if (!player.getInventory().add(container)) {
          player.drop(container, false/*? if >=26.3 {*//*, net.minecraft.util.Prediction.PREDICTED*//*?}*/);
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
      ItemVariant emptied = ItemVariant.of(getRemainder(context.getItemVariant().toStack()));
      return new FullItemFluidStorage(context, full -> emptied, contents.toVariant(), FluidStack.toDroplets(contents.getAmount()));
    }
  }
}
