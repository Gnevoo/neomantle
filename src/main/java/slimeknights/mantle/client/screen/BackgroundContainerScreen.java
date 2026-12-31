package slimeknights.mantle.client.screen;

import lombok.RequiredArgsConstructor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Generic container screen that simply draws the given background
 * @param <T> Container type
 */
@SuppressWarnings("WeakerAccess")
public class BackgroundContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
	/**
	 * Background drawn for this screen
	 */
	protected final ResourceLocation background;

	/**
	 * Creates a new screen instance
	 * @param container  Container class
	 * @param inventory  Player inventory
	 * @param name       Container name
	 * @param background Container background
	 */
	public BackgroundContainerScreen(T container, Inventory inventory, Component name, int height, ResourceLocation background) {
		super(container, inventory, name);
		this.background = background;
		this.imageHeight = height;
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

//? if <1.20 {
	/*@Override
	public void render(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
		this.render(new GuiGraphics(poseStack), mouseX, mouseY, partialTicks);
	}
	*///?}

//? if <1.20 {
	/*@Override
	protected void renderBg(com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
		this.renderBg(new GuiGraphics(poseStack), partialTicks, mouseX, mouseY);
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
		// 1.21: super.render() already calls renderBackground (dim overlay + renderBg). Manual call here double-dimmed.
		/*? if <1.20 {*//*this.renderBackground(graphics.pose());*//*?} elif <1.20.2 {*//*this.renderBackground(graphics);*//*?}*/
		//? if >=26.4 {
		/*super.extractRenderState(graphics);
		*///?} elif >=1.20 {
		super.render(graphics, mouseX, mouseY, partialTicks);
		//?} else {
		/*super.render(graphics.pose(), mouseX, mouseY, partialTicks);
		*///?}
		/*? if <1.20 {*//*this.renderTooltip(graphics.pose(), mouseX, mouseY);*//*?} elif <26.1 {*/this.renderTooltip(graphics, mouseX, mouseY);/*?}*/
	}

	//? if >=26.4 {
	/*@Override
	public void extractBackground(GuiGraphics graphics) {
		super.extractBackground(graphics);
		this.renderBg(graphics, graphics.partialTicks(), graphics.mouseX(), graphics.mouseY());
	}
	*///?} elif >=26.1 {
	/*@Override
	public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(graphics, mouseX, mouseY, partialTicks);
		this.renderBg(graphics, partialTicks, mouseX, mouseY);
	}
	*///?}

	/*? if >=1.20 <26.1 {*/@Override/*?}*/
	protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		graphics.blit(this.background, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
	}

	@RequiredArgsConstructor(staticName = "of")
	public static class Factory<T extends AbstractContainerMenu> implements ScreenConstructor<T,BackgroundContainerScreen<T>> {
		private final ResourceLocation background;
		private final int height;

		/**
		 * Creates a factory from the container name
		 * @param height Screen height
		 * @param name   Name of this container
		 */
		public static <T extends AbstractContainerMenu> Factory<T> ofName(int height, ResourceLocation name) {
			return of(ResourceLocation.fromNamespaceAndPath(name.getNamespace(), String.format("textures/gui/%s.png", name.getPath())), height);
		}

    @Override
    public BackgroundContainerScreen<T> create(T menu, Inventory inventory, Component title) {
      return new BackgroundContainerScreen<>(menu, inventory, title, height, background);
    }
	}
}
