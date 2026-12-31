package slimeknights.mantle.compat;

//? if <1.19.4 {
/*import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;

// Pieces of armor, which are only the slot before 1.19.4
public enum ArmorType implements StringRepresentable {
  HELMET(EquipmentSlot.HEAD, "helmet"),
  CHESTPLATE(EquipmentSlot.CHEST, "chestplate"),
  LEGGINGS(EquipmentSlot.LEGS, "leggings"),
  BOOTS(EquipmentSlot.FEET, "boots");

  private final EquipmentSlot slot;
  private final String name;

  ArmorType(EquipmentSlot slot, String name) {
    this.slot = slot;
    this.name = name;
  }

  public EquipmentSlot getSlot() {
    return this.slot;
  }

  public String getName() {
    return this.name;
  }

  @Override
  public String getSerializedName() {
    return this.name;
  }
}
*///?}
