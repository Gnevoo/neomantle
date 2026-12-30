package slimeknights.mantle.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.mantle.loot.MantleLoot;

import java.util.List;

/**
 * Loot function to set the fluid on a dropped item
 */
public class SetFluidLootFunction extends LootItemConditionalFunction {
  /** Codec for this function */
  //? if >=1.20.2 {
  public static final MapCodec<SetFluidLootFunction> CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(
    FluidStack.CODEC.fieldOf("fluid").forGetter(f -> f.fluid)
  ).apply(inst, SetFluidLootFunction::new));
  //?} else {
  /*public static final MapCodec<SetFluidLootFunction> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    slimeknights.mantle.compat.loot.LootCompat.LOOT_CONDITION_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(f -> List.of(f.predicates)),
    FluidStack.CODEC.fieldOf("fluid").forGetter(f -> f.fluid)
  ).apply(inst, SetFluidLootFunction::new));
  *///?}

  /** Fluid to add to the item */
  private final FluidStack fluid;

  protected SetFluidLootFunction(/*? if >=26.3 {*//*java.util.Optional<net.minecraft.core.Holder<LootItemCondition>>*//*?} else {*/List<LootItemCondition>/*?}*/ conditionsIn, FluidStack fluid) {
    //? if >=1.20.2 {
    super(conditionsIn);
    //?} else {
    /*super(conditionsIn.toArray(new LootItemCondition[0]));
    *///?}
    this.fluid = fluid;
  }

  //? if >=26.4 {
  /*@Override
  protected void validateCustom(net.minecraft.world.level.storage.loot.ValidationContext context) {}
  *///?}

  @Override
  protected ItemStack run(ItemStack stack, LootContext context) {
    SimpleContainer slot = new SimpleContainer(stack.copyWithCount(1));
    Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(InventoryStorage.of(slot, null).getSlot(0)).find(FluidStorage.ITEM);
    if (storage != null) {
      FluidTransferHelper.fill(storage, fluid, null);
      return slot.getItem(0);
    }
    return stack;
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction> codec() {
    return CODEC;
  }
  *///?} else {
  public LootItemFunctionType/*? if >=1.20.5 {*/<SetFluidLootFunction>/*?}*/ getType() {
    return MantleLoot.SET_FLUID_FUNCTION.get();
  }
  //?}

  /**
   * Creates a new builder with the given fluid
   * @param fluid  Fluid to set
   * @return  Builder instance
   */
  public static Builder<?> builder(FluidStack fluid) {
    //? if >=1.20.2 {
    return simpleBuilder(conditions -> new SetFluidLootFunction(conditions, fluid));
    //?} else {
    /*return simpleBuilder(conditions -> new SetFluidLootFunction(List.of(conditions), fluid));
    *///?}
  }
}
