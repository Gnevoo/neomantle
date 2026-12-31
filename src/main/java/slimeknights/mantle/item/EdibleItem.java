package slimeknights.mantle.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import slimeknights.mantle.util.TranslationHelper;

import java.util.List;

public class EdibleItem extends Item {
  private final UseAnim useAnim;
  public EdibleItem(FoodProperties foodIn) {
    this(new Properties().food(foodIn));
  }

  public EdibleItem(UseAnim useAnim, Item.Properties properties) {
    super(/*? if >=1.21.2 {*//*ContainerFoodItem.withAnimation(properties, useAnim)*//*?} else {*/properties/*?}*/);
    this.useAnim = useAnim;
    // items do not know their components until the registries are complete since 26.1
    //? if <26.1 {
    if (!this.components().has(DataComponents.FOOD)) {
      throw new IllegalArgumentException("Must set food to make an EdibleItem");
    }
    //?}
  }

  public EdibleItem(Item.Properties properties) {
    this(UseAnim.EAT, properties);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return useAnim;
  }

  //? if >=1.21.5 {
  /*@Override
  public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flagIn) {
    TranslationHelper.addOptionalTooltip(stack, tooltip);
    var food = stack.get(DataComponents.CONSUMABLE);
    if (food != null) {
      ContainerFoodItem.addEffectTooltip(food, tooltip);
    }
  }
  *///?} elif >=1.21.2 {
  /*@Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
    TranslationHelper.addOptionalTooltip(stack, tooltip);
    var food = stack.get(DataComponents.CONSUMABLE);
    if (food != null) {
      ContainerFoodItem.addEffectTooltip(food, tooltip);
    }
  }
  *///?} else {
  @Override
  //? if >=1.20.5 {
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
  //?} else {
  /*public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flagIn) {
  *///?}
    TranslationHelper.addOptionalTooltip(stack, tooltip);
    FoodProperties food = stack.get(DataComponents.FOOD);
    if (food != null) {
      ContainerFoodItem.addEffectTooltip(food, tooltip);
    }
  }
  //?}
}
