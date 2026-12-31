package slimeknights.mantle.client.hud;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.block.GaugeBlock;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.mantle.fluid.tooltip.FluidTooltipHandler;
import slimeknights.mantle.util.RegistryHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Shows the contents of the tank behind a gauge when looking at it */
public final class GaugeTooltip {
  private GaugeTooltip() {}

  /** Renders the tooltip when targeting the gauge block */
  public static void render(GuiGraphics graphics) {
    // must have the GUI shown and not be in a screen, though chat is fine
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.options.hideGui || minecraft.screen != null && minecraft.screen.getClass() != ChatScreen.class) {
      return;
    }
    // must have a hit result
    if (minecraft.level == null || minecraft.hitResult == null || minecraft.hitResult.getType() != HitResult.Type.BLOCK) {
      return;
    }
    BlockHitResult blockHit = (BlockHitResult) minecraft.hitResult;
    BlockPos pos = blockHit.getBlockPos();

    // must be targeting a gauge
    BlockState targeted = minecraft.level.getBlockState(blockHit.getBlockPos());
    if (!targeted.is(MantleTags.Blocks.GAUGES)) {
      return;
    }
    BlockEntity gaugeContainer;
    BlockPos gaugePos;
    Direction side = blockHit.getDirection();
    if (targeted.is(MantleTags.Blocks.ATTACHED_GAUGES)) {
      // the tag is data driven, so a tagged block may lack the facing property
      if (targeted.hasProperty(BlockStateProperties.FACING)) {
        side = targeted.getValue(BlockStateProperties.FACING);
      }
      gaugePos = pos.relative(side.getOpposite());
    } else {
      gaugePos = pos;
    }
    gaugeContainer = minecraft.level.getBlockEntity(gaugePos);
    // must have a block entity behind the gauge that is not blacklisted
    if (gaugeContainer == null || RegistryHelper.contains(BuiltInRegistries.BLOCK_ENTITY_TYPE, MantleTags.BlockEntities.GAUGE_BLACKLIST, gaugeContainer.getType())) {
      return;
    }
    // block entity must have a tank, only shows the first
    Storage<FluidVariant> storage = FluidStorage.SIDED.find(minecraft.level, gaugePos, side);
    if (storage == null || !/*? if <1.19 {*//*slimeknights.mantle.compat.CompatUtil.views(storage).iterator()*//*?} else {*/storage.iterator()/*?}*/.hasNext()) {
      return;
    }
    StorageView<FluidVariant> tank = /*? if <1.19 {*//*slimeknights.mantle.compat.CompatUtil.views(storage).iterator()*//*?} else {*/storage.iterator()/*?}*/.next();
    FluidStack fluid = FluidStack.of(tank.getResource(), FluidStack.fromDroplets(tank.getAmount()));
    int capacity = FluidStack.fromDroplets(tank.getCapacity());
    // if the fluid is empty, just render the capacity
    List<Component> tooltip;
    if (fluid.isEmpty()) {
      tooltip = List.of(GaugeBlock.formatCapacity(capacity));
    } else if (RegistryHelper.contains(BuiltInRegistries.BLOCK_ENTITY_TYPE, MantleTags.BlockEntities.HIDES_GAUGE_AMOUNT, gaugeContainer.getType())) {
      // in the tag, don't show capacity
      ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
      tooltip = new ArrayList<>(3);
      tooltip.add(fluid.getHoverName());
      FluidTooltipHandler.appendAdvanced(id, tooltip);
      tooltip.add(GaugeBlock.formatCapacity(capacity).withStyle(ChatFormatting.GRAY));
      tooltip.add(FluidTooltipHandler.formatModName(id));
    } else {
      // render full fluid tooltip
      tooltip = FluidTooltipHandler.getFluidTooltip(fluid);
    }

    graphics.renderTooltip(minecraft.font, tooltip, Optional.empty(), graphics.guiWidth() / 2, graphics.guiHeight() / 2);
  }
}
