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
    return new DoorBlock(properties, type);
  }

  public static TrapDoorBlock trapdoor(BlockSetType type, Properties properties) {
    return new TrapDoorBlock(properties, type);
  }

  public static FenceGateBlock fenceGate(WoodType type, Properties properties) {
    return new FenceGateBlock(properties, type);
  }

  public static PressurePlateBlock pressurePlate(BlockSetType type, Properties properties) {
    return new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, properties, type);
  }

  public static ButtonBlock button(BlockSetType type, int ticksToStayPressed, Properties properties) {
    return new ButtonBlock(properties, type, ticksToStayPressed, true);
  }
}
*///?}
