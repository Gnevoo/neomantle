package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

// Minimal 1.20.5+ ItemAttributeModifiers compatibility record.
public record ItemAttributeModifiers(List<Entry> modifiers, boolean showInTooltip) {
  public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of(), true);
  public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = net.minecraft.Util.make(
    new DecimalFormat("#.##"),
    format -> format.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
  );

  public static final Codec<ItemAttributeModifiers> CODEC = RecordCodecBuilder.create(instance -> instance.group(
    Entry.CODEC.listOf().fieldOf("modifiers").forGetter(ItemAttributeModifiers::modifiers),
    Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(ItemAttributeModifiers::showInTooltip)
  ).apply(instance, ItemAttributeModifiers::new));

  public static final StreamCodec<RegistryFriendlyByteBuf, ItemAttributeModifiers> STREAM_CODEC =
    ByteBufCodecs.fromCodecWithRegistries(CODEC);

  public static Builder builder() {
    return new Builder();
  }

  public void forEach(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
    for (Entry entry : modifiers) {
      if (entry.slot().test(slot)) {
        consumer.accept(entry.attribute(), entry.modifier());
      }
    }
  }

  public record Entry(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
*///?}
//? if >=1.20.3 <1.20.5 {
/*    private static final Codec<AttributeModifier> MODIFIER_CODEC = AttributeModifier.CODEC;
*///?} elif >=1.20.2 <1.20.3 {
/*    private static final Codec<AttributeModifier> MODIFIER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
      net.minecraft.core.UUIDUtil.CODEC.fieldOf("UUID").forGetter(AttributeModifier::getId),
      Codec.STRING.fieldOf("Name").forGetter(AttributeModifier::getName),
      Codec.DOUBLE.fieldOf("Amount").forGetter(AttributeModifier::getAmount),
      AttributeModifier.Operation.CODEC.fieldOf("Operation").forGetter(AttributeModifier::getOperation)
    ).apply(instance, AttributeModifier::new));
*///?} elif <1.20.2 {
/*    private static final Codec<AttributeModifier.Operation> OPERATION_CODEC = Codec.STRING.comapFlatMap(name -> switch (name) {
      case "addition" -> com.mojang.serialization.DataResult.success(AttributeModifier.Operation.ADDITION);
      case "multiply_base" -> com.mojang.serialization.DataResult.success(AttributeModifier.Operation.MULTIPLY_BASE);
      case "multiply_total" -> com.mojang.serialization.DataResult.success(AttributeModifier.Operation.MULTIPLY_TOTAL);
      default -> com.mojang.serialization.DataResult.error(() -> "Unknown attribute operation: " + name);
    }, op -> switch (op) {
      case ADDITION -> "addition";
      case MULTIPLY_BASE -> "multiply_base";
      case MULTIPLY_TOTAL -> "multiply_total";
    });
    private static final Codec<AttributeModifier> MODIFIER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
      net.minecraft.core.UUIDUtil.CODEC.fieldOf("UUID").forGetter(AttributeModifier::getId),
      Codec.STRING.fieldOf("Name").forGetter(AttributeModifier::getName),
      Codec.DOUBLE.fieldOf("Amount").forGetter(AttributeModifier::getAmount),
      OPERATION_CODEC.fieldOf("Operation").forGetter(AttributeModifier::getOperation)
    ).apply(instance, AttributeModifier::new));
*///?}
//? if <1.20.5 {
/*    public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("type").forGetter(Entry::attribute),
      MODIFIER_CODEC.fieldOf("modifier").forGetter(Entry::modifier),
      EquipmentSlotGroup.CODEC.optionalFieldOf("slot", EquipmentSlotGroup.ANY).forGetter(Entry::slot)
    ).apply(instance, Entry::new));
  }

  public enum EquipmentSlotGroup implements StringRepresentable, Predicate<EquipmentSlot> {
    ANY("any", slot -> true),
    MAINHAND("mainhand", slot -> slot == EquipmentSlot.MAINHAND),
    OFFHAND("offhand", slot -> slot == EquipmentSlot.OFFHAND),
    HAND("hand", slot -> slot.getType() == EquipmentSlot.Type.HAND),
    FEET("feet", slot -> slot == EquipmentSlot.FEET),
    LEGS("legs", slot -> slot == EquipmentSlot.LEGS),
    CHEST("chest", slot -> slot == EquipmentSlot.CHEST),
    HEAD("head", slot -> slot == EquipmentSlot.HEAD),
    ARMOR("armor", slot -> slot.getType() == EquipmentSlot.Type.ARMOR);

    public static final Codec<EquipmentSlotGroup> CODEC = StringRepresentable.fromEnum(EquipmentSlotGroup::values);

    private final String name;
    private final Predicate<EquipmentSlot> predicate;

    EquipmentSlotGroup(String name, Predicate<EquipmentSlot> predicate) {
      this.name = name;
      this.predicate = predicate;
    }

    public static EquipmentSlotGroup bySlot(EquipmentSlot slot) {
      switch (slot) {
        case MAINHAND: return MAINHAND;
        case OFFHAND: return OFFHAND;
        case FEET: return FEET;
        case LEGS: return LEGS;
        case CHEST: return CHEST;
        case HEAD: return HEAD;
        default: return ANY;
      }
    }

    @Override
    public boolean test(EquipmentSlot slot) {
      return predicate.test(slot);
    }

    @Override
    public String getSerializedName() {
      return name;
    }
  }

  public static class Builder {
    private final List<Entry> entries = new ArrayList<>();

    Builder() {}

    public Builder add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      entries.add(new Entry(attribute, modifier, slot));
      return this;
    }

    public Builder add(Attribute attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      return add(BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute), modifier, slot);
    }

    public ItemAttributeModifiers build() {
      return entries.isEmpty() ? EMPTY : new ItemAttributeModifiers(List.copyOf(entries), true);
    }
  }
}
*///?}
