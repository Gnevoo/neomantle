package slimeknights.mantle.block.entity;

import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extension of tile entity to make it namable
 */
public abstract class NameableBlockEntity extends MantleBlockEntity implements INameableMenuProvider, ExtendedScreenHandlerFactory/*? if >=1.20.5 {*/<BlockPos>/*?}*/ {
	private static final String TAG_CUSTOM_NAME = "CustomName";

	/** Default title for this tile entity */
	@Getter
	private final Component defaultName;
	/** Title set to this tile entity */
	@Getter @Setter
	private Component customName;

	public NameableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Component defaultTitle) {
		super(type, pos, state);
		this.defaultName = defaultTitle;
	}

	/** The client finds the block entity of the menu using its position */
	//? if >=1.20.5 {
	@Override
	public BlockPos getScreenOpeningData(ServerPlayer player) {
		return getBlockPos();
	}
	//?} else {
	/*@Override
	public void writeScreenOpeningData(ServerPlayer player, net.minecraft.network.FriendlyByteBuf buf) {
		buf.writeBlockPos(getBlockPos());
	}
	*///?}

	@Override
	public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
		super.loadAdditional(tags, registries);
		if (tags.contains(TAG_CUSTOM_NAME, Tag.TAG_STRING)) {
			//? if >=1.20.5 {
			this.customName = Component.Serializer.fromJson(tags.getString(TAG_CUSTOM_NAME), registries);
			//?} else {
			/*this.customName = Component.Serializer.fromJson(tags.getString(TAG_CUSTOM_NAME));
			*///?}
		}
	}

	@Override
	public void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
		super.saveSynced(tags, registries);
		if (this.hasCustomName()) {
			//? if >=1.20.5 {
			tags.putString(TAG_CUSTOM_NAME, Component.Serializer.toJson(this.customName, registries));
			//?} else {
			/*tags.putString(TAG_CUSTOM_NAME, Component.Serializer.toJson(this.customName));
			*///?}
		}
	}
}
