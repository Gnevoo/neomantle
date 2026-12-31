package slimeknights.mantle.plugin.jei.entity;

import lombok.RequiredArgsConstructor;
//? if >=1.21 {
import mezz.jei.api.gui.builder.ITooltipBuilder;
//?}
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.render.EntityIconRenderer;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.recipe.ingredient.EntityIngredient;
import slimeknights.mantle.recipe.ingredient.EntityIngredient.EntityInput;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Renderer for entity type ingredients
 */
@RequiredArgsConstructor
public class EntityIngredientRenderer implements IIngredientRenderer<EntityIngredient.EntityInput> {
  /** Square size of the renderer in pixels */
  private final int size;

  @Override
  public int getWidth() {
    return size;
  }

  @Override
  public int getHeight() {
    return size;
  }

  @Override
  public void render(GuiGraphics graphics, @Nullable EntityIngredient.EntityInput input) {
    if (input != null) {
      EntityIconRenderer.render(graphics, input.type(), size);
    }
  }

  @SuppressWarnings("removal")
  @Override
  public List<Component> getTooltip(EntityIngredient.EntityInput ingredient, /*? if >=26.4 {*//*net.minecraft.world.item.Item.TooltipContext context, @Nullable net.minecraft.world.entity.player.Player player, *//*?}*/TooltipFlag flag) {
    EntityType<?> type = ingredient.type();
    List<Component> tooltip = new ArrayList<>();
    tooltip.add(type.getDescription());
    if (flag.isAdvanced()) {
      tooltip.add(Component.literal(Loadables.ENTITY_TYPE.getString(type)).withStyle(ChatFormatting.DARK_GRAY));
    }
    return tooltip;
  }

  //? if >=1.21 <26.4 {
  @SuppressWarnings("removal")
  @Override
  public void getTooltip(ITooltipBuilder tooltip, EntityInput ingredient, TooltipFlag flag) {
    EntityType<?> type = ingredient.type();
    tooltip.add(type.getDescription());
    if (flag.isAdvanced()) {
      tooltip.add(Component.literal(Loadables.ENTITY_TYPE.getString(type)).withStyle(ChatFormatting.DARK_GRAY));
    }
  }
  //?}
}
