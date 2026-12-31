package slimeknights.mantle.item;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.util.TranslationHelper;

import java.util.List;

public class ArmorTooltipItem extends ArmorItem {

  //? if >=1.20.5 {
  public ArmorTooltipItem(Holder<ArmorMaterial> armorMaterial, ArmorItem.Type type, Properties builder) {
    super(armorMaterial, type, builder);
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
    TranslationHelper.addOptionalTooltip(stack, tooltip);
    super.appendHoverText(stack, context, tooltip, flagIn);
  }
  //?} else {
  /*public ArmorTooltipItem(ArmorMaterial armorMaterial, ArmorItem.Type type, Properties builder) {
    super(armorMaterial, type, builder);
  }

  @Override
  public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flagIn) {
    TranslationHelper.addOptionalTooltip(stack, tooltip);
    super.appendHoverText(stack, level, tooltip, flagIn);
  }
  *///?}
}
