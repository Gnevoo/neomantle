package slimeknights.mantle.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.block.entity.IRetexturedBlockEntity;
import slimeknights.mantle.loot.MantleLoot;
import slimeknights.mantle.util.RetexturedHelper;

import java.util.List;
import java.util.Set;

/**
 * Applies the data for a retextured block to the dropped item. No configuration needed.
 */
@SuppressWarnings("WeakerAccess")
public class RetexturedLootFunction extends LootItemConditionalFunction/*? if >=26.4 {*//*.ContextUser*//*?}*/ {
  /** Codec for this function */
  //? if >=1.20.2 {
  public static final MapCodec<RetexturedLootFunction> CODEC = RecordCodecBuilder.mapCodec(inst ->
    commonFields(inst).apply(inst, RetexturedLootFunction::new));
  //?} else {
  /*public static final MapCodec<RetexturedLootFunction> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    slimeknights.mantle.compat.loot.LootCompat.LOOT_CONDITION_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(f -> List.of(f.predicates))
  ).apply(inst, RetexturedLootFunction::new));
  *///?}

  /**
   * Creates a new instance from the given conditions
   * @param conditions Conditions list
   */
  public RetexturedLootFunction(/*? if >=26.3 {*//*java.util.Optional<net.minecraft.core.Holder<LootItemCondition>>*//*?} else {*/List<LootItemCondition>/*?}*/ conditions) {
    //? if >=1.20.2 {
    super(conditions);
    //?} else {
    /*super(conditions.toArray(new LootItemCondition[0]));
    *///?}
  }

  /** Creates a new instance with no conditions */
  public RetexturedLootFunction() {
    //? if >=1.20.2 {
    super(/*? if >=26.3 {*//*java.util.Optional.empty()*//*?} else {*/List.of()/*?}*/);
    //?} else {
    /*super(new LootItemCondition[0]);
    *///?}
  }

  @Override
  public Set<LootContextParam<?>> /*? if >=26.4 {*//*getRequiredParams*//*?} else {*/getReferencedContextParams/*?}*/() {
    return Set.of(LootContextParams.BLOCK_ENTITY);
  }

  @Override
  protected ItemStack run(ItemStack stack, LootContext context) {
    BlockEntity te = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
    if (te instanceof IRetexturedBlockEntity retextured) {
      RetexturedHelper.setTexture(stack, retextured.getTextureName());
    } else {
      String name = te == null ? "null" : te.getClass().getName();
      Mantle.logger.warn("Found wrong tile entity for loot function, expected IRetexturedTileEntity, found {}", name);
    }
    return stack;
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<RetexturedLootFunction> codec() {
    return CODEC;
  }
  *///?} else {
  public LootItemFunctionType/*? if >=1.20.5 {*/<RetexturedLootFunction>/*?}*/ getType() {
    return MantleLoot.RETEXTURED_FUNCTION.get();
  }
  //?}
}
