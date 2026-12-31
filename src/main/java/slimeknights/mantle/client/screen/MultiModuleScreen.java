package slimeknights.mantle.client.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
*///?}
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import slimeknights.mantle.inventory.MultiModuleContainerMenu;
import slimeknights.mantle.inventory.WrapperSlot;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MultiModuleScreen<CONTAINER extends MultiModuleContainerMenu<?>> extends AbstractContainerScreen<CONTAINER> {

  protected List<ModuleScreen<?,?>> modules = Lists.newArrayList();

  public int cornerX;
  public int cornerY;
  public int realWidth;
  public int realHeight;

  public MultiModuleScreen(CONTAINER container, Inventory playerInventory, Component title) {
    super(container, playerInventory, title);

    this.realWidth = -1;
    this.realHeight = -1;
//    this.passEvents = true;  // TODO: needed?
  }

  protected void addModule(ModuleScreen<?,?> module) {
    this.modules.add(module);
  }

  public List<Rect2i> getModuleAreas() {
    List<Rect2i> areas = new ArrayList<>(this.modules.size());
    for (ModuleScreen<?,?> module : this.modules) {
      areas.add(module.getArea());
    }
    return areas;
  }

  @Override
  protected void init() {
    if (this.realWidth > -1) {
      // has to be reset before calling initGui so the position is getting retained
      this.imageWidth = this.realWidth;
      this.imageHeight = this.realHeight;
    }

    super.init();

    this.cornerX = this.leftPos;
    this.cornerY = this.topPos;
    this.realWidth = this.imageWidth;
    this.realHeight = this.imageHeight;

    assert this.minecraft != null;
    for (ModuleScreen<?,?> module : this.modules) {
      this.updateSubmodule(module);
    }
    // TODO: this is a small ordering change, does it need another hook?
    for (ModuleScreen<?,?> module : this.modules) {
      module.init(/*? if <1.21.11 {*/this.minecraft, /*?}*/width, height);
      this.updateSubmodule(module);
    }
  }

//  @Override
//  public void init(Minecraft mc, int width, int height) {
//    super.init(mc, width, height);
//
//    for (ModuleScreen<?,?> module : this.modules) {
//      module.init(mc, width, height);
//      this.updateSubmodule(module);
//    }
//  }

  //? if <1.20 {
  /*@Override
  protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
    this.renderBg(new GuiGraphics(poseStack), partialTicks, mouseX, mouseY);
  }
  *///?}

  //? if >=26.1 {
  /*@Override
  public void extractBackground(GuiGraphics graphics/^? if <26.4 {^/, int mouseX, int mouseY, float partialTicks/^?}^/) {
    super.extractBackground(graphics/^? if <26.4 {^/, mouseX, mouseY, partialTicks/^?}^/);
    // called before the screen itself, so it has to set the bounds on its own
    int oldX = this.leftPos;
    int oldY = this.topPos;
    int oldW = this.imageWidth;
    int oldH = this.imageHeight;
    this.leftPos = this.cornerX;
    this.topPos = this.cornerY;
    this.imageWidth = this.realWidth;
    this.imageHeight = this.realHeight;
    this.renderBg(graphics, /^? if >=26.4 {^//^graphics.partialTicks(), graphics.mouseX(), graphics.mouseY()^//^?} else {^/partialTicks, mouseX, mouseY/^?}^/);
    this.leftPos = oldX;
    this.topPos = oldY;
    this.imageWidth = oldW;
    this.imageHeight = oldH;
  }
  *///?}

  /*? if >=1.20 <26.1 {*/@Override/*?}*/
  protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    for (ModuleScreen<?,?> module : this.modules) {
      module.handleDrawGuiContainerBackgroundLayer(graphics, partialTicks, mouseX, mouseY);
    }
  }

  //? if <1.20 {
  /*@Override
  protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
    this.renderLabels(new GuiGraphics(poseStack), mouseX, mouseY);
  }
  *///?}

  //? if >=26.4 {
  /*@Override
  protected void extractLabels(GuiGraphics graphics) {
    this.extractLabels(graphics, graphics.mouseX(), graphics.mouseY());
  }
  *///?}

  /*? if >=1.20 <26.4 {*/@Override/*?}*/
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    this.drawContainerName(graphics);
    this.drawPlayerInventoryName(graphics);

    PoseStack poses = graphics.pose();
    for (ModuleScreen<?,?> module : this.modules) {
      // set correct state for the module
      poses.pushPose();
      poses.translate(module.leftPos - this.leftPos, module.topPos - this.topPos, 0.0F);
      module.handleDrawGuiContainerForegroundLayer(graphics, mouseX, mouseY);
      poses.popPose();
    }
  }

  //? if <1.20 {
  /*@Override
  protected void renderTooltip(PoseStack poseStack, int mouseX, int mouseY) {
    this.renderTooltip(new GuiGraphics(poseStack), mouseX, mouseY);
  }
  *///?}

  /*? if >=1.20 <26.4 {*/@Override/*?}*/
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    /*? if <1.20 {*//*super.renderTooltip(graphics.pose(), mouseX, mouseY);*//*?} elif <26.4 {*/super.renderTooltip(graphics, mouseX, mouseY);/*?}*/

    for (ModuleScreen<?,?> module : this.modules) {
      module.handleRenderHoveredTooltip(graphics, mouseX, mouseY);
    }
  }

  protected void drawBackground(GuiGraphics graphics, ResourceLocation background) {
    graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    graphics.blit(background, this.cornerX, this.cornerY, 0, 0, this.realWidth, this.realHeight);
  }

  protected void drawContainerName(GuiGraphics graphics) {
    graphics.drawString(this.font, this.getTitle().getVisualOrderText(), 8, 6, 0xFF404040, false);
  }

  protected void drawPlayerInventoryName(GuiGraphics graphics) {
    assert Minecraft.getInstance().player != null;
    Component localizedName = Minecraft.getInstance().player.getInventory().getDisplayName();
    graphics.drawString(this.font, localizedName.getVisualOrderText(), 8, this.imageHeight - 96 + 2, 0xFF404040, false);
  }

  @Override
  public void resize(/*? if <1.21.11 {*/Minecraft mc, /*?}*/int width, int height) {
    super.resize(/*? if <1.21.11 {*/mc, /*?}*/width, height);

    for (ModuleScreen<?,?> module : this.modules) {
      module.resize(/*? if <1.21.11 {*/mc, /*?}*/width, height);
      this.updateSubmodule(module);
    }
  }

  //? if <1.20 {
  /*@Override
  public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
    this.render(new GuiGraphics(poseStack), mouseX, mouseY, partialTicks);
  }
  *///?}

  //? if >=1.21.6 <26.1 {
  /*@Override
  public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    // the background is no longer drawn by render(), so it needs the bounds of the main screen too
    int oldX = this.leftPos;
    int oldY = this.topPos;
    int oldW = this.imageWidth;
    int oldH = this.imageHeight;

    this.leftPos = this.cornerX;
    this.topPos = this.cornerY;
    this.imageWidth = this.realWidth;
    this.imageHeight = this.realHeight;
    super.renderBackground(graphics, mouseX, mouseY, partialTicks);
    this.leftPos = oldX;
    this.topPos = oldY;
    this.imageWidth = oldW;
    this.imageHeight = oldH;
  }
  *///?}

  //? if >=26.4 {
  /*@Override
  public void extractRenderState(GuiGraphics graphics) {
    this.extractRenderState(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
  }
  *///?}

  /*? if >=1.20 <26.4 {*/@Override/*?}*/
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    // 1.21: do NOT call renderBackground() here. Screen.render() now invokes it itself, and
    // AbstractContainerScreen.renderBackground draws BOTH the dimming overlay AND renderBg (the GUI
    // texture + our fluid tanks). Calling it manually like 1.20.1 did made everything render twice at
    // two different leftPos values: a doubled (too dark) background panel and a duplicated fluid band.
    // We set the multi-module bounds first so the single renderBackground inside super.render uses them.
    int oldX = this.leftPos;
    int oldY = this.topPos;
    int oldW = this.imageWidth;
    int oldH = this.imageHeight;

    this.leftPos = this.cornerX;
    this.topPos = this.cornerY;
    this.imageWidth = this.realWidth;
    this.imageHeight = this.realHeight;
    /*? if <1.20 {*//*this.renderBackground(graphics.pose());*//*?} elif <1.20.2 {*//*this.renderBackground(graphics);*//*?}*/
    //? if >=26.4 {
    /*super.extractRenderState(graphics);
    this.renderTooltip(graphics, mouseX, mouseY);
    *///?} elif >=1.20 {
    super.render(graphics, mouseX, mouseY, partialTicks);
    //?} else {
    /*super.render(graphics.pose(), mouseX, mouseY, partialTicks);
    *///?}
    /*? if <26.1 {*/this.renderTooltip(graphics, mouseX, mouseY);/*?}*/
    this.leftPos = oldX;
    this.topPos = oldY;
    this.imageWidth = oldW;
    this.imageHeight = oldH;
  }

  // needed to get the correct slot on clicking
  @Override
  protected boolean isHovering(int left, int top, int width, int height, double pointX, double pointY) {
    pointX -= this.cornerX;
    pointY -= this.cornerY;
    return pointX >= left - 1 && pointX < left + width + 1 && pointY >= top - 1 && pointY < top + height + 1;
  }

  protected void updateSubmodule(ModuleScreen<?,?> module) {
    module.updatePosition(this.cornerX, this.cornerY, this.realWidth, this.realHeight);

    if (module.leftPos < this.leftPos) {
      this.imageWidth += this.leftPos - module.leftPos;
      this.leftPos = module.leftPos;
    }

    if (module.topPos < this.topPos) {
      this.imageHeight += this.topPos - module.topPos;
      this.topPos = module.topPos;
    }

    if (module.guiRight() > this.leftPos + this.imageWidth) {
      this.imageWidth = module.guiRight() - this.leftPos;
    }

    if (module.guiBottom() > this.topPos + this.imageHeight) {
      this.imageHeight = module.guiBottom() - this.topPos;
    }
  }

  //? if <1.20 {
  /*@Override
  public void renderSlot(PoseStack poseStack, Slot slotIn) {
    this.renderSlot(new GuiGraphics(poseStack), slotIn);
  }
  *///?}

  //? if >=26.4 {
  /*@Override
  protected void updateSlotWidgets() {
    java.util.List<net.minecraft.client.gui.components.inventory.SlotWidget> widgets = new java.util.ArrayList<>(this.menu.slots.size());
    for (Slot slot : this.menu.slots) {
      widgets.add(new ModuleSlotWidget(slot));
    }
    this.setSlotWidgets(widgets);
  }

  /^* Checks if the slot is drawn and can be used, those of a module depend on it ^/
  protected boolean shouldDrawSlot(Slot slot) {
    ModuleScreen<?,?> module = this.getModuleForSlot(slot.index);
    return module == null || module.shouldDrawSlot(slot instanceof WrapperSlot wrapper ? wrapper.parent : slot);
  }

  /^* Checks if the mouse is over the slot ^/
  public boolean isHovering(Slot slot, double mouseX, double mouseY) {
    return this.shouldDrawSlot(slot) && this.isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY);
  }

  /^* Widget of a slot, which moves when its module moves the slot ^/
  private class ModuleSlotWidget extends net.minecraft.client.gui.components.inventory.SlotWidget {
    private ModuleSlotWidget(Slot slot) {
      super(slot, MultiModuleScreen.this.minecraft, MultiModuleScreen.this.realWidth > -1 ? MultiModuleScreen.this.realWidth : MultiModuleScreen.this.imageWidth, MultiModuleScreen.this.cornerX, MultiModuleScreen.this.cornerY, defaultTooltip(MultiModuleScreen.this.minecraft));
      this.updatePosition();
    }

    private void updatePosition() {
      Slot slot = this.slot();
      if (slot instanceof WrapperSlot wrapper) {
        slot.x = wrapper.parent.x;
        slot.y = wrapper.parent.y;
      }
      this.setX(slot.x + MultiModuleScreen.this.cornerX - 1);
      this.setY(slot.y + MultiModuleScreen.this.cornerY - 1);
    }

    @Override
    public void updateX(int leftPos) {
      this.updatePosition();
    }

    @Override
    public boolean isActive() {
      return MultiModuleScreen.this.shouldDrawSlot(this.slot()) && super.isActive();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
      this.updatePosition();
      return MultiModuleScreen.this.shouldDrawSlot(this.slot()) && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphics graphics) {
      this.updatePosition();
      if (MultiModuleScreen.this.shouldDrawSlot(this.slot())) {
        super.extractWidgetRenderState(graphics);
      }
    }
  }
  *///?} else {
  /*? if >=1.20 {*/@Override/*?}*/
  public void /*? if >=26.1 {*//*extractSlot*//*?} else {*/renderSlot/*?}*/(GuiGraphics graphics, Slot slotIn/*? if >=1.21.11 {*//*, int mouseX, int mouseY*//*?}*/) {
    ModuleScreen<?,?> module = this.getModuleForSlot(slotIn.index);

    if (module != null) {
      Slot slot = slotIn;
      // unwrap for the call to the module
      if (slotIn instanceof WrapperSlot) {
        slot = ((WrapperSlot) slotIn).parent;
      }

      if (!module.shouldDrawSlot(slot)) {
        return;
      }
    }

    // Sync the wrapper to its parent's CURRENT position. Module screens reposition their real slots
    // in updateSlots(), but the menu renders these wrapper copies, whose x/y were captured at
    // construction. Without this, side-inventory items render at stale positions and only appear
    // after a reopen. Slot.x/y are mutable public fields (updateSlots writes them), so this is safe.
    if (slotIn instanceof WrapperSlot wrapper) {
      slotIn.x = wrapper.parent.x;
      slotIn.y = wrapper.parent.y;
    }

    super./*? if >=26.1 {*//*extractSlot*//*?} else {*/renderSlot/*?}*/(/*? if <1.20 {*//*graphics.pose()*//*?} else {*/graphics/*?}*/, slotIn/*? if >=1.21.11 {*//*, mouseX, mouseY*//*?}*/);
  }

  @Override
  public boolean isHovering(Slot slotIn, double mouseX, double mouseY) {
    ModuleScreen<?,?> module = this.getModuleForSlot(slotIn.index);

    // mouse inside the module of the slot?
    if (module != null) {
      Slot slot = slotIn;
      // unwrap for the call to the module
      if (slotIn instanceof WrapperSlot) {
        slot = ((WrapperSlot) slotIn).parent;
      }

      if (!module.shouldDrawSlot(slot)) {
        return false;
      }
    }

    return super.isHovering(slotIn, mouseX, mouseY);
  }
  //?}

  //? if >=1.21.9 {
  /*@Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    return this.mouseClicked(event.x(), event.y(), event.button());
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
    ModuleScreen<?,?> module = this.getModuleForPoint(mouseX, mouseY);

    if (module != null) {
      if (module.handleMouseClicked(mouseX, mouseY, mouseButton)) {
        return false;
      }
    }

    //? if >=1.21.9 {
    /*return super.mouseClicked(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(mouseButton, 0)), false);
    *///?} else {
    return super.mouseClicked(mouseX, mouseY, mouseButton);
    //?}
  }

  //? if >=1.21.9 {
  /*@Override
  public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
    return this.mouseDragged(event.x(), event.y(), event.button(), dragX, dragY);
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int clickedMouseButton, double timeSinceLastClick, double unkowwn) {
    ModuleScreen<?,?> module = this.getModuleForPoint(mouseX, mouseY);

    if (module != null) {
      if (module.handleMouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick)) {
        return false;
      }
    }

    //? if >=1.21.9 {
    /*return super.mouseDragged(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(clickedMouseButton, 0)), timeSinceLastClick, unkowwn);
    *///?} else {
    return super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick, unkowwn);
    //?}
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, /*? if >=1.20.2 {*/double scrollX, /*?}*/double scrollY) {
    ModuleScreen<?,?> module = this.getModuleForPoint(mouseX, mouseY);

    if (module != null) {
      if (module.handleMouseScrolled(mouseX, mouseY, scrollY)) {
        return false;
      }
    }

    return super.mouseScrolled(mouseX, mouseY, /*? if >=1.20.2 {*/scrollX, /*?}*/scrollY);
  }

  //? if >=1.21.9 {
  /*@Override
  public boolean mouseReleased(MouseButtonEvent event) {
    return this.mouseReleased(event.x(), event.y(), event.button());
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int state) {
    // every module gets the release, even ones the cursor has left; a module tracking a drag needs the button up to stop tracking
    // the default implementation still bounds checks before running the module's own handler, so only modules that opt in see releases outside their area
    boolean handled = false;
    for (ModuleScreen<?,?> module : this.modules) {
      if (module.handleMouseReleased(mouseX, mouseY, state)) {
        handled = true;
      }
    }

    if (handled) {
      return false;
    }

    //? if >=1.21.9 {
    /*return super.mouseReleased(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(state, 0)));
    *///?} else {
    return super.mouseReleased(mouseX, mouseY, state);
    //?}
  }

  @Nullable
  protected ModuleScreen<?,?> getModuleForPoint(double x, double y) {
    for (ModuleScreen<?,?> module : this.modules) {
      if (this.isHovering(module.leftPos, module.topPos, module.imageWidth, module.imageHeight, x + this.cornerX, y + this.cornerY)) {
        return module;
      }
    }

    return null;
  }

  @Nullable
  protected ModuleScreen<?,?> getModuleForSlot(int slotNumber) {
    return this.getModuleForContainer(this.getMenu().getSlotContainer(slotNumber));
  }

  @Nullable
  protected ModuleScreen<?,?> getModuleForContainer(AbstractContainerMenu container) {
    for (ModuleScreen<?,?> module : this.modules) {
      if (module.getMenu() == container) {
        return module;
      }
    }

    return null;
  }

  @Override
  public CONTAINER getMenu() {
    return this.menu;
  }
}
