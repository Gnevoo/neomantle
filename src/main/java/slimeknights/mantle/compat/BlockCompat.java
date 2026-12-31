package slimeknights.mantle.compat;

//? if <1.20.3 {
/*import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

// Constructors of wood blocks with the parameter order of 1.20.3.
public final class BlockCompat {
  private BlockCompat() {}

  public static DoorBlock door(BlockSetType type, Properties properties) {
    return new DoorBlock(properties/^? if <1.19.3 {^//^^//^?} elif <1.19.4 {^//^, type.doorClose(), type.doorOpen()^//^?} else {^/, type/^?}^/);
  }

  public static TrapDoorBlock trapdoor(BlockSetType type, Properties properties) {
    return new TrapDoorBlock(properties/^? if <1.19.3 {^//^^//^?} elif <1.19.4 {^//^, type.trapdoorClose(), type.trapdoorOpen()^//^?} else {^/, type/^?}^/);
  }

  public static FenceGateBlock fenceGate(WoodType type, Properties properties) {
    return new FenceGateBlock(properties/^? if <1.19.3 {^//^^//^?} elif <1.19.4 {^//^, net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN^//^?} else {^/, type/^?}^/);
  }

  public static PressurePlateBlock pressurePlate(BlockSetType type, Properties properties) {
    return new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, properties/^? if <1.19.3 {^//^^//^?} elif <1.19.4 {^//^, type.pressurePlateClickOff(), type.pressurePlateClickOn()^//^?} else {^/, type/^?}^/);
  }

  public static ButtonBlock button(BlockSetType type, int ticksToStayPressed, Properties properties) {
    return new /^? if <1.19.3 {^//^net.minecraft.world.level.block.WoodButtonBlock(properties^//^?} elif <1.19.4 {^//^ButtonBlock(properties, ticksToStayPressed, true, type.buttonClickOff(), type.buttonClickOn()^//^?} else {^/ButtonBlock(properties, type, ticksToStayPressed, true/^?}^/);
  }
}
*///?}
