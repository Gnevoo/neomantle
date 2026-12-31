package slimeknights.mantle.registration;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.Mantle;
//? if >=1.19.3
import slimeknights.mantle.block.MantleCeilingHangingSignBlock;
import slimeknights.mantle.block.MantleStandingSignBlock;
//? if >=1.19.3
import slimeknights.mantle.block.MantleWallHangingSignBlock;
import slimeknights.mantle.block.MantleWallSignBlock;
//? if >=1.19.3
import slimeknights.mantle.block.entity.MantleHangingSignBlockEntity;
import slimeknights.mantle.block.entity.MantleSignBlockEntity;

import java.util.Set;
import java.util.function.Predicate;

/** Various objects registered under Mantle */
public final class MantleRegistrations {
  private MantleRegistrations() {}

  private static final ModRegistrar REGISTRAR = ModRegistrar.of(Mantle.modId);

  /** Block entity of all signs added through Mantle */
  public static final RegistryEntry<BlockEntityType<?>,BlockEntityType<MantleSignBlockEntity>> SIGN = REGISTRAR.register(Registries.BLOCK_ENTITY_TYPE, "sign",
    () -> new OpenBlockEntityType<>(MantleSignBlockEntity::new, block -> block instanceof MantleStandingSignBlock || block instanceof MantleWallSignBlock));

  //? if >=1.19.3 {
  /** Block entity of all hanging signs added through Mantle */
  public static final RegistryEntry<BlockEntityType<?>,BlockEntityType<MantleHangingSignBlockEntity>> HANGING_SIGN = REGISTRAR.register(Registries.BLOCK_ENTITY_TYPE, "hanging_sign",
    () -> new OpenBlockEntityType<>(MantleHangingSignBlockEntity::new, block -> block instanceof MantleCeilingHangingSignBlock || block instanceof MantleWallHangingSignBlock));
  //?}

  /** Loads the class, which adds the objects to the registrar */
  public static void init() {}

  /** Block entity type for any block that matches, so mods that load later are able to add theirs */
  private static class OpenBlockEntityType<T extends BlockEntity> extends BlockEntityType<T> {
    private final Predicate<Block> validBlocks;

    @SuppressWarnings("DataFlowIssue")  // data fixers are never needed for mods
    private OpenBlockEntityType(BlockEntitySupplier<? extends T> factory, Predicate<Block> validBlocks) {
      super(/*? if <1.17 {*//*slimeknights.mantle.compat.block.BlockEntityCreation.supplier(factory, Set.of())*//*?} else {*/factory/*?}*/, Set.of()/*? if <1.21.2 {*/, null/*?}*/);
      this.validBlocks = validBlocks;
    }

    @Override
    //? if <1.17 {
    /*public boolean isValid(Block block) {
      return validBlocks.test(block);
    *///?} else {
    public boolean isValid(BlockState state) {
      return validBlocks.test(state.getBlock());
    //?}
    }
  }
}
