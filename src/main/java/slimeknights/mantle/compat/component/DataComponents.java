package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.EnchantedBookItem;
//? if >=1.19
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
//? if >=1.19.4
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.StreamCodec;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// Vanilla 1.20.5+ DataComponents mapped to real vanilla 1.20.4 ItemStack NBT keys.
public final class DataComponents {
  private DataComponents() {}

  private static final String TAG_UNBREAKABLE = "Unbreakable";
  private static final String TAG_ATTRIBUTE_MODIFIERS = "AttributeModifiers";
  private static final String TAG_MAP = "map";
  private static final String TAG_REPAIR_COST = "RepairCost";
  private static final String TAG_CUSTOM_MODEL_DATA = "CustomModelData";
  private static final String TAG_INSTRUMENT = "instrument";
  private static final String TAG_ITEMS = "Items";

  // Root ItemStack NBT keys owned by specific vanilla components or custom registered components.
  private static final Set<String> RESERVED_KEYS = Set.of(
    ItemStack.TAG_DISPLAY,
    ItemStack.TAG_DAMAGE,
    ItemStack.TAG_ENCH,
    EnchantedBookItem.TAG_STORED_ENCHANTMENTS,
    PotionUtils.TAG_POTION,
    PotionUtils.TAG_CUSTOM_POTION_COLOR,
    PotionUtils.TAG_CUSTOM_POTION_EFFECTS,
    BlockItem.BLOCK_ENTITY_TAG,
    EntityType.ENTITY_TAG,
    "Trim",
    TAG_ATTRIBUTE_MODIFIERS,
    TAG_UNBREAKABLE,
    TAG_MAP,
    PlayerHeadItem.TAG_SKULL_OWNER,
    TAG_REPAIR_COST,
    TAG_CUSTOM_MODEL_DATA,
    TAG_INSTRUMENT,
    TAG_ITEMS,
    DataComponentType.CUSTOM_COMPONENTS_KEY
  );

  public static final DataComponentType<CustomData> CUSTOM_DATA = register("custom_data",
    DataComponentType.<CustomData>builder()
      .persistent(CustomData.CODEC)
      .networkSynchronized(CustomData.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public CustomData read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null || tag.isEmpty()) {
            return null;
          }
          boolean hasReserved = false;
          boolean hasCustom = false;
          for (String key : tag.getAllKeys()) {
            if (RESERVED_KEYS.contains(key)) {
              hasReserved = true;
            } else {
              hasCustom = true;
            }
          }
          if (!hasCustom) {
            return null;
          }
          if (!hasReserved) {
            return CustomData.of(tag);
          }
          CompoundTag filtered = new CompoundTag();
          for (String key : tag.getAllKeys()) {
            if (!RESERVED_KEYS.contains(key)) {
              Tag val = tag.get(key);
              if (val != null) {
                filtered.put(key, val.copy());
              }
            }
          }
          return filtered.isEmpty() ? null : CustomData.ofUnsafe(filtered);
        }

        @Override
        public void write(ItemStack stack, @Nullable CustomData value) {
          CompoundTag tag = stack.getTag();
          if (tag != null) {
            List<String> toRemove = new ArrayList<>();
            for (String key : tag.getAllKeys()) {
              if (!RESERVED_KEYS.contains(key)) {
                toRemove.add(key);
              }
            }
            for (String key : toRemove) {
              tag.remove(key);
            }
          }
          if (value != null && !value.isEmpty()) {
            CompoundTag target = stack.getOrCreateTag();
            CompoundTag src = value.getUnsafe();
            for (String key : src.getAllKeys()) {
              if (!RESERVED_KEYS.contains(key)) {
                Tag val = src.get(key);
                if (val != null) {
                  target.put(key, val.copy());
                }
              }
            }
          }
          cleanEmptyTag(stack);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null || tag.isEmpty()) {
            return false;
          }
          for (String key : tag.getAllKeys()) {
            if (!RESERVED_KEYS.contains(key)) {
              return true;
            }
          }
          return false;
        }
      })
      .build());

  public static final DataComponentType<Component> CUSTOM_NAME = register("custom_name",
    DataComponentType.<Component>builder()
      .persistent(ComponentSerialization.CODEC)
      .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(ComponentSerialization.CODEC))
      .nbtBridge(new DataComponentType.NbtBridge<Component>() {
        @Nullable
        @Override
        public Component read(ItemStack stack) {
          return stack.hasCustomHoverName() ? stack.getHoverName() : null;
        }

        @Override
        public void write(ItemStack stack, @Nullable Component value) {
          if (value == null) {
            stack.resetHoverName();
          } else {
            stack.setHoverName(value);
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          return stack.hasCustomHoverName();
        }
      })
      .build());

  public static final DataComponentType<ItemLore> LORE = register("lore",
    DataComponentType.<ItemLore>builder()
      .persistent(ItemLore.CODEC)
      .networkSynchronized(ItemLore.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public ItemLore read(ItemStack stack) {
          CompoundTag display = stack.getTagElement(ItemStack.TAG_DISPLAY);
          if (display == null || !display.contains(ItemStack.TAG_LORE, Tag.TAG_LIST)) {
            return null;
          }
          ListTag list = display.getList(ItemStack.TAG_LORE, Tag.TAG_STRING);
          List<Component> lines = new ArrayList<>(list.size());
          for (int i = 0; i < list.size(); i++) {
            try {
              Component line = Component.Serializer.fromJson(list.getString(i));
              if (line != null) {
                lines.add(line);
              }
            } catch (Exception ignored) {
            }
          }
          return new ItemLore(lines);
        }

        @Override
        public void write(ItemStack stack, @Nullable ItemLore value) {
          if (value == null || value.lines().isEmpty()) {
            removeDisplayKey(stack, ItemStack.TAG_LORE);
            return;
          }
          ListTag list = new ListTag();
          for (Component line : value.lines()) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(line)));
          }
          stack.getOrCreateTagElement(ItemStack.TAG_DISPLAY).put(ItemStack.TAG_LORE, list);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag display = stack.getTagElement(ItemStack.TAG_DISPLAY);
          return display != null && display.contains(ItemStack.TAG_LORE, Tag.TAG_LIST);
        }
      })
      .build());

  public static final DataComponentType<Integer> DAMAGE = register("damage",
    DataComponentType.<Integer>builder()
      .persistent(ExtraCodecs.NON_NEGATIVE_INT)
      .networkSynchronized(ByteBufCodecs.VAR_INT)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public Integer read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag != null && tag.contains(ItemStack.TAG_DAMAGE, Tag.TAG_ANY_NUMERIC)) {
            return tag.getInt(ItemStack.TAG_DAMAGE);
          }
          return itemDefault(stack.getItem());
        }

        @Override
        public void write(ItemStack stack, @Nullable Integer value) {
          if (value == null) {
            stack.removeTagKey(ItemStack.TAG_DAMAGE);
            cleanEmptyTag(stack);
          } else {
            stack.setDamageValue(value);
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          // new stacks store no damage as a zero, which is the default and not a change
          CompoundTag tag = stack.getTag();
          return tag != null && tag.getInt(ItemStack.TAG_DAMAGE) != 0;
        }

        @Nullable
        @Override
        public Integer itemDefault(Item item) {
          return item.getMaxDamage() != 0 ? 0 : null;
        }
      })
      .build());

  public static final DataComponentType<Integer> MAX_DAMAGE = register("max_damage",
    DataComponentType.<Integer>builder()
      .persistent(ExtraCodecs.POSITIVE_INT)
      .networkSynchronized(ByteBufCodecs.VAR_INT)
      .nbtBridge(customOrDefault("minecraft:max_damage", ExtraCodecs.POSITIVE_INT, item -> item.getMaxDamage() != 0 ? item.getMaxDamage() : null))
      .build());

  public static final DataComponentType<Integer> MAX_STACK_SIZE = register("max_stack_size",
    DataComponentType.<Integer>builder()
      .persistent(Codec.intRange(1, 99))
      .networkSynchronized(ByteBufCodecs.VAR_INT)
      .nbtBridge(customOrDefault("minecraft:max_stack_size", Codec.intRange(1, 99), Item::getMaxStackSize))
      .build());

  public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = register("enchantments",
    DataComponentType.<ItemEnchantments>builder()
      .persistent(ItemEnchantments.CODEC)
      .networkSynchronized(ItemEnchantments.STREAM_CODEC)
      .nbtBridge(enchantmentBridge(ItemStack.TAG_ENCH))
      .build());

  public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = register("stored_enchantments",
    DataComponentType.<ItemEnchantments>builder()
      .persistent(ItemEnchantments.CODEC)
      .networkSynchronized(ItemEnchantments.STREAM_CODEC)
      .nbtBridge(enchantmentBridge(EnchantedBookItem.TAG_STORED_ENCHANTMENTS))
      .build());

  public static final DataComponentType<DyedItemColor> DYED_COLOR = register("dyed_color",
    DataComponentType.<DyedItemColor>builder()
      .persistent(DyedItemColor.CODEC)
      .networkSynchronized(DyedItemColor.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public DyedItemColor read(ItemStack stack) {
          CompoundTag display = stack.getTagElement(DyeableLeatherItem.TAG_DISPLAY);
          if (display != null && display.contains(DyeableLeatherItem.TAG_COLOR, Tag.TAG_ANY_NUMERIC)) {
            return new DyedItemColor(display.getInt(DyeableLeatherItem.TAG_COLOR), true);
          }
          return null;
        }

        @Override
        public void write(ItemStack stack, @Nullable DyedItemColor value) {
          if (value == null) {
            removeDisplayKey(stack, DyeableLeatherItem.TAG_COLOR);
          } else {
            stack.getOrCreateTagElement(DyeableLeatherItem.TAG_DISPLAY).putInt(DyeableLeatherItem.TAG_COLOR, value.rgb());
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag display = stack.getTagElement(DyeableLeatherItem.TAG_DISPLAY);
          return display != null && display.contains(DyeableLeatherItem.TAG_COLOR, Tag.TAG_ANY_NUMERIC);
        }
      })
      .build());

  public static final DataComponentType<PotionContents> POTION_CONTENTS = register("potion_contents",
    DataComponentType.<PotionContents>builder()
      .persistent(PotionContents.CODEC)
      .networkSynchronized(PotionContents.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public PotionContents read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null) {
            return null;
          }
          boolean hasPotion = tag.contains(PotionUtils.TAG_POTION, Tag.TAG_STRING);
          boolean hasColor = tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, Tag.TAG_ANY_NUMERIC);
          boolean hasEffects = tag.contains(PotionUtils.TAG_CUSTOM_POTION_EFFECTS, Tag.TAG_LIST);
          if (!hasPotion && !hasColor && !hasEffects) {
            return null;
          }
          Optional<Holder<Potion>> potion = Optional.empty();
          if (hasPotion) {
            Potion p = PotionUtils.getPotion(tag);
            if (p != Potions.EMPTY) {
              potion = Optional.of(BuiltInRegistries.POTION.wrapAsHolder(p));
            }
          }
          Optional<Integer> color = hasColor ? Optional.of(tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR)) : Optional.empty();
          List<MobEffectInstance> effects = hasEffects ? List.copyOf(PotionUtils.getCustomEffects(tag)) : List.of();
          return new PotionContents(potion, color, effects);
        }

        @Override
        public void write(ItemStack stack, @Nullable PotionContents value) {
          if (value == null || value.equals(PotionContents.EMPTY)) {
            stack.removeTagKey(PotionUtils.TAG_POTION);
            stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_COLOR);
            stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_EFFECTS);
            cleanEmptyTag(stack);
            return;
          }
          if (value.potion().isPresent() && value.potion().get().value() != Potions.EMPTY) {
            PotionUtils.setPotion(stack, value.potion().get().value());
          } else {
            stack.removeTagKey(PotionUtils.TAG_POTION);
          }
          if (value.customColor().isPresent()) {
            stack.getOrCreateTag().putInt(PotionUtils.TAG_CUSTOM_POTION_COLOR, value.customColor().get());
          } else {
            stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_COLOR);
          }
          stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_EFFECTS);
          if (!value.customEffects().isEmpty()) {
            PotionUtils.setCustomEffects(stack, value.customEffects());
          }
          cleanEmptyTag(stack);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && (
            tag.contains(PotionUtils.TAG_POTION, Tag.TAG_STRING)
            || tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, Tag.TAG_ANY_NUMERIC)
            || tag.contains(PotionUtils.TAG_CUSTOM_POTION_EFFECTS, Tag.TAG_LIST)
          );
        }
      })
      .build());

  public static final DataComponentType<CustomData> BLOCK_ENTITY_DATA = register("block_entity_data",
    DataComponentType.<CustomData>builder()
      .persistent(CustomData.CODEC)
      .networkSynchronized(CustomData.STREAM_CODEC)
      .nbtBridge(subCompoundBridge(BlockItem.BLOCK_ENTITY_TAG))
      .build());

  public static final DataComponentType<CustomData> ENTITY_DATA = register("entity_data",
    DataComponentType.<CustomData>builder()
      .persistent(CustomData.CODEC)
      .networkSynchronized(CustomData.STREAM_CODEC)
      .nbtBridge(subCompoundBridge(EntityType.ENTITY_TAG))
      .build());

  //? if >=1.19.4 {
  public static final DataComponentType<ArmorTrim> TRIM = register("trim",
    DataComponentType.<ArmorTrim>builder()
      .persistent(ArmorTrim.CODEC)
      .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(ArmorTrim.CODEC))
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public ArmorTrim read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null || !tag.contains(ArmorTrim.TAG_TRIM_ID, Tag.TAG_COMPOUND)) {
            return null;
          }
          return ArmorTrim.CODEC.parse(DataComponentRegistry.nbtOps(), tag.getCompound(ArmorTrim.TAG_TRIM_ID)).result().orElse(null);
        }

        @Override
        public void write(ItemStack stack, @Nullable ArmorTrim value) {
          if (value == null) {
            stack.removeTagKey(ArmorTrim.TAG_TRIM_ID);
            cleanEmptyTag(stack);
            return;
          }
          ArmorTrim.CODEC.encodeStart(DataComponentRegistry.nbtOps(), value).result()
            .ifPresent(encoded -> stack.getOrCreateTag().put(ArmorTrim.TAG_TRIM_ID, encoded));
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(ArmorTrim.TAG_TRIM_ID, Tag.TAG_COMPOUND);
        }
      })
      .build());
  //?}

  public static final DataComponentType<ItemAttributeModifiers> ATTRIBUTE_MODIFIERS = register("attribute_modifiers",
    DataComponentType.<ItemAttributeModifiers>builder()
      .persistent(ItemAttributeModifiers.CODEC)
      .networkSynchronized(ItemAttributeModifiers.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public ItemAttributeModifiers read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag != null && tag.contains(TAG_ATTRIBUTE_MODIFIERS, Tag.TAG_LIST)) {
            ListTag list = tag.getList(TAG_ATTRIBUTE_MODIFIERS, Tag.TAG_COMPOUND);
            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
            for (int i = 0; i < list.size(); i++) {
              CompoundTag entry = list.getCompound(i);
              ResourceLocation attrId = ResourceLocation.tryParse(entry.getString("AttributeName"));
              if (attrId == null) {
                continue;
              }
              Optional<Attribute> attr = BuiltInRegistries.ATTRIBUTE.getOptional(attrId);
              if (attr.isEmpty()) {
                continue;
              }
              AttributeModifier mod = AttributeModifier.load(entry);
              if (mod == null) {
                continue;
              }
              ItemAttributeModifiers.EquipmentSlotGroup slotGroup = ItemAttributeModifiers.EquipmentSlotGroup.ANY;
              if (entry.contains("Slot", Tag.TAG_STRING)) {
                try {
                  slotGroup = ItemAttributeModifiers.EquipmentSlotGroup.bySlot(EquipmentSlot.byName(entry.getString("Slot")));
                } catch (IllegalArgumentException ignored) {
                }
              }
              builder.add(attr.get(), mod, slotGroup);
            }
            return builder.build();
          }
          return itemDefault(stack.getItem());
        }

        @Override
        public void write(ItemStack stack, @Nullable ItemAttributeModifiers value) {
          if (value == null) {
            stack.removeTagKey(TAG_ATTRIBUTE_MODIFIERS);
            cleanEmptyTag(stack);
            return;
          }
          ListTag list = new ListTag();
          for (ItemAttributeModifiers.Entry entry : value.modifiers()) {
            ResourceLocation attrId = BuiltInRegistries.ATTRIBUTE.getKey(entry.attribute().value());
            if (attrId == null) {
              continue;
            }
            CompoundTag nbt = entry.modifier().save();
            nbt.putString("AttributeName", attrId.toString());
            if (entry.slot() != ItemAttributeModifiers.EquipmentSlotGroup.ANY) {
              nbt.putString("Slot", entry.slot().getSerializedName());
            }
            list.add(nbt);
          }
          stack.getOrCreateTag().put(TAG_ATTRIBUTE_MODIFIERS, list);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(TAG_ATTRIBUTE_MODIFIERS, Tag.TAG_LIST);
        }

        @Nullable
        @Override
        public ItemAttributeModifiers itemDefault(Item item) {
          ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
          boolean any = false;
          for (EquipmentSlot slot : EquipmentSlot.values()) {
            Multimap<Attribute, AttributeModifier> map = item.getDefaultAttributeModifiers(slot);
            if (!map.isEmpty()) {
              ItemAttributeModifiers.EquipmentSlotGroup group = ItemAttributeModifiers.EquipmentSlotGroup.bySlot(slot);
              for (Map.Entry<Attribute, AttributeModifier> entry : map.entries()) {
                builder.add(entry.getKey(), entry.getValue(), group);
                any = true;
              }
            }
          }
          return any ? builder.build() : null;
        }
      })
      .build());

  public static final DataComponentType<FoodProperties> FOOD = register("food",
    DataComponentType.<FoodProperties>builder()
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public FoodProperties read(ItemStack stack) {
          return stack.getItem().getFoodProperties();
        }

        @Override
        public void write(ItemStack stack, @Nullable FoodProperties value) {
          // Food properties are item-level in 1.20.4
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          return false;
        }

        @Nullable
        @Override
        public FoodProperties itemDefault(Item item) {
          return item.getFoodProperties();
        }
      })
      .build());

  public static final DataComponentType<Unbreakable> UNBREAKABLE = register("unbreakable",
    DataComponentType.<Unbreakable>builder()
      .persistent(Unbreakable.CODEC)
      .networkSynchronized(Unbreakable.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public Unbreakable read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.getBoolean(TAG_UNBREAKABLE) ? Unbreakable.INSTANCE : null;
        }

        @Override
        public void write(ItemStack stack, @Nullable Unbreakable value) {
          if (value == null) {
            stack.removeTagKey(TAG_UNBREAKABLE);
            cleanEmptyTag(stack);
          } else {
            stack.getOrCreateTag().putBoolean(TAG_UNBREAKABLE, true);
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.getBoolean(TAG_UNBREAKABLE);
        }
      })
      .build());

  public static final DataComponentType<MapId> MAP_ID = register("map_id",
    DataComponentType.<MapId>builder()
      .persistent(MapId.CODEC)
      .networkSynchronized(MapId.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public MapId read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(TAG_MAP, Tag.TAG_ANY_NUMERIC) ? new MapId(tag.getInt(TAG_MAP)) : null;
        }

        @Override
        public void write(ItemStack stack, @Nullable MapId value) {
          if (value == null) {
            stack.removeTagKey(TAG_MAP);
            cleanEmptyTag(stack);
          } else {
            stack.getOrCreateTag().putInt(TAG_MAP, value.id());
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(TAG_MAP, Tag.TAG_ANY_NUMERIC);
        }
      })
      .build());

  public static final DataComponentType<ResolvableProfile> PROFILE = register("profile",
    DataComponentType.<ResolvableProfile>builder()
      .persistent(ResolvableProfile.CODEC)
      .networkSynchronized(ResolvableProfile.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public ResolvableProfile read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null) {
            return null;
          }
          if (tag.contains(PlayerHeadItem.TAG_SKULL_OWNER, Tag.TAG_COMPOUND)) {
            GameProfile profile = NbtUtils.readGameProfile(tag.getCompound(PlayerHeadItem.TAG_SKULL_OWNER));
            return profile != null ? new ResolvableProfile(profile) : null;
          }
          if (tag.contains(PlayerHeadItem.TAG_SKULL_OWNER, Tag.TAG_STRING)) {
            String name = tag.getString(PlayerHeadItem.TAG_SKULL_OWNER);
            if (!name.isEmpty()) {
              return new ResolvableProfile(new GameProfile(Util.NIL_UUID, name));
            }
          }
          return null;
        }

        @Override
        public void write(ItemStack stack, @Nullable ResolvableProfile value) {
          if (value == null) {
            stack.removeTagKey(PlayerHeadItem.TAG_SKULL_OWNER);
            cleanEmptyTag(stack);
          } else {
            CompoundTag out = new CompoundTag();
            NbtUtils.writeGameProfile(out, value.gameProfile());
            stack.getOrCreateTag().put(PlayerHeadItem.TAG_SKULL_OWNER, out);
          }
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(PlayerHeadItem.TAG_SKULL_OWNER);
        }
      })
      .build());

  public static final DataComponentType<Unit> FIRE_RESISTANT = register("fire_resistant",
    DataComponentType.<Unit>builder()
      .persistent(Codec.unit(Unit.INSTANCE))
      .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
      .nbtBridge(customOrDefault("minecraft:fire_resistant", Codec.unit(Unit.INSTANCE), item -> item.isFireResistant() ? Unit.INSTANCE : null))
      .build());

  public static final DataComponentType<Integer> REPAIR_COST = register("repair_cost",
    DataComponentType.<Integer>builder()
      .persistent(ExtraCodecs.NON_NEGATIVE_INT)
      .networkSynchronized(ByteBufCodecs.VAR_INT)
      .nbtBridge(intTagBridge(TAG_REPAIR_COST))
      .build());

  public static final DataComponentType<Integer> CUSTOM_MODEL_DATA = register("custom_model_data",
    DataComponentType.<Integer>builder()
      .persistent(Codec.INT)
      .networkSynchronized(ByteBufCodecs.VAR_INT)
      .nbtBridge(intTagBridge(TAG_CUSTOM_MODEL_DATA))
      .build());

  //? if >=1.19 {
  public static final DataComponentType<Holder<Instrument>> INSTRUMENT = register("instrument",
    DataComponentType.<Holder<Instrument>>builder()
      .persistent(BuiltInRegistries.INSTRUMENT.holderByNameCodec())
      .networkSynchronized(ByteBufCodecs.holderRegistry(Registries.INSTRUMENT))
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public Holder<Instrument> read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag != null && tag.contains(TAG_INSTRUMENT, Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(TAG_INSTRUMENT));
            if (id != null) {
              return BuiltInRegistries.INSTRUMENT.getHolder(ResourceKey.create(Registries.INSTRUMENT, id)).orElse(null);
            }
          }
          return null;
        }

        @Override
        public void write(ItemStack stack, @Nullable Holder<Instrument> value) {
          if (value == null) {
            stack.removeTagKey(TAG_INSTRUMENT);
            cleanEmptyTag(stack);
            return;
          }
          value.unwrapKey().ifPresent(key -> stack.getOrCreateTag().putString(TAG_INSTRUMENT, key.location().toString()));
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(TAG_INSTRUMENT, Tag.TAG_STRING);
        }
      })
      .build());
  //?}

  public static final DataComponentType<BannerPatternLayers> BANNER_PATTERNS = register("banner_patterns",
    DataComponentType.<BannerPatternLayers>builder()
      .persistent(BannerPatternLayers.CODEC)
      .networkSynchronized(BannerPatternLayers.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public BannerPatternLayers read(ItemStack stack) {
          CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
          if (beTag == null || !beTag.contains(BannerBlockEntity.TAG_PATTERNS, Tag.TAG_LIST)) {
            return null;
          }
          ListTag list = beTag.getList(BannerBlockEntity.TAG_PATTERNS, Tag.TAG_COMPOUND);
          BannerPatternLayers.Builder builder = new BannerPatternLayers.Builder();
          for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            //? if <1.19 {
            /^BannerPattern value = BannerPattern.byHash(entry.getString(BannerBlockEntity.TAG_PATTERN));
            Holder<BannerPattern> pattern = value == null ? null : Holder.direct(value);
            ^///?} else {
            Holder<BannerPattern> pattern = BannerPattern.byHash(entry.getString(BannerBlockEntity.TAG_PATTERN));
            //?}
            if (pattern != null) {
              builder.add(pattern, DyeColor.byId(entry.getInt(BannerBlockEntity.TAG_COLOR)));
            }
          }
          return builder.build();
        }

        @Override
        public void write(ItemStack stack, @Nullable BannerPatternLayers value) {
          if (value == null || value.layers().isEmpty()) {
            CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
            if (beTag != null) {
              beTag.remove(BannerBlockEntity.TAG_PATTERNS);
              if (beTag.isEmpty()) {
                stack.removeTagKey(BlockItem.BLOCK_ENTITY_TAG);
              }
              cleanEmptyTag(stack);
            }
            return;
          }
          ListTag list = new ListTag();
          for (BannerPatternLayers.Layer layer : value.layers()) {
            CompoundTag entry = new CompoundTag();
            entry.putString(BannerBlockEntity.TAG_PATTERN, layer.pattern().value().getHashname());
            entry.putInt(BannerBlockEntity.TAG_COLOR, layer.color().getId());
            list.add(entry);
          }
          stack.getOrCreateTagElement(BlockItem.BLOCK_ENTITY_TAG).put(BannerBlockEntity.TAG_PATTERNS, list);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
          return beTag != null && beTag.contains(BannerBlockEntity.TAG_PATTERNS, Tag.TAG_LIST);
        }
      })
      .build());

  public static final DataComponentType<ItemContainerContents> CONTAINER = register("container",
    DataComponentType.<ItemContainerContents>builder()
      .persistent(ItemContainerContents.CODEC)
      .networkSynchronized(ItemContainerContents.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public ItemContainerContents read(ItemStack stack) {
          CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
          if (beTag == null || !beTag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return null;
          }
          ListTag list = beTag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
          List<ItemStack> items = new ArrayList<>(list.size());
          for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.contains("Slot", Tag.TAG_ANY_NUMERIC) ? entry.getByte("Slot") & 255 : items.size();
            while (items.size() <= slot) {
              items.add(ItemStack.EMPTY);
            }
            items.set(slot, ItemStack.of(entry));
          }
          return ItemContainerContents.fromItems(items);
        }

        @Override
        public void write(ItemStack stack, @Nullable ItemContainerContents value) {
          if (value == null || value.items().isEmpty()) {
            CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
            if (beTag != null) {
              beTag.remove(TAG_ITEMS);
              if (beTag.isEmpty()) {
                stack.removeTagKey(BlockItem.BLOCK_ENTITY_TAG);
              }
              cleanEmptyTag(stack);
            }
            return;
          }
          ListTag list = new ListTag();
          List<ItemStack> items = value.items();
          for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            if (!item.isEmpty()) {
              CompoundTag entry = new CompoundTag();
              entry.putByte("Slot", (byte) i);
              item.save(entry);
              list.add(entry);
            }
          }
          stack.getOrCreateTagElement(BlockItem.BLOCK_ENTITY_TAG).put(TAG_ITEMS, list);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag beTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
          return beTag != null && beTag.contains(TAG_ITEMS, Tag.TAG_LIST);
        }
      })
      .build());

  public static final DataComponentType<BundleContents> BUNDLE_CONTENTS = register("bundle_contents",
    DataComponentType.<BundleContents>builder()
      .persistent(BundleContents.CODEC)
      .networkSynchronized(BundleContents.STREAM_CODEC)
      .nbtBridge(new DataComponentType.NbtBridge<>() {
        @Nullable
        @Override
        public BundleContents read(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          if (tag == null || !tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return null;
          }
          ListTag list = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
          List<ItemStack> items = new ArrayList<>(list.size());
          for (int i = 0; i < list.size(); i++) {
            ItemStack item = ItemStack.of(list.getCompound(i));
            if (!item.isEmpty()) {
              items.add(item);
            }
          }
          return items.isEmpty() ? BundleContents.EMPTY : new BundleContents(items);
        }

        @Override
        public void write(ItemStack stack, @Nullable BundleContents value) {
          if (value == null || value.isEmpty()) {
            stack.removeTagKey(TAG_ITEMS);
            cleanEmptyTag(stack);
            return;
          }
          ListTag list = new ListTag();
          for (ItemStack item : value.items()) {
            if (!item.isEmpty()) {
              list.add(item.save(new CompoundTag()));
            }
          }
          stack.getOrCreateTag().put(TAG_ITEMS, list);
        }

        @Override
        public boolean isPresent(ItemStack stack) {
          CompoundTag tag = stack.getTag();
          return tag != null && tag.contains(TAG_ITEMS, Tag.TAG_LIST);
        }
      })
      .build());

  public static void init() {
    // Triggers static registration of all vanilla components.
  }

  private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
    return DataComponentRegistry.registerVanilla(name, type);
  }

  private static void cleanEmptyTag(ItemStack stack) {
    CompoundTag tag = stack.getTag();
    if (tag != null && tag.isEmpty()) {
      stack.setTag(null);
    }
  }

  private static void removeDisplayKey(ItemStack stack, String key) {
    CompoundTag display = stack.getTagElement(ItemStack.TAG_DISPLAY);
    if (display != null) {
      display.remove(key);
      if (display.isEmpty()) {
        stack.removeTagKey(ItemStack.TAG_DISPLAY);
      }
      cleanEmptyTag(stack);
    }
  }

  private static DataComponentType.NbtBridge<CustomData> subCompoundBridge(String nbtKey) {
    return new DataComponentType.NbtBridge<>() {
      @Nullable
      @Override
      public CustomData read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(nbtKey, Tag.TAG_COMPOUND)) {
          return CustomData.of(tag.getCompound(nbtKey));
        }
        return null;
      }

      @Override
      public void write(ItemStack stack, @Nullable CustomData value) {
        if (value == null || value.isEmpty()) {
          stack.removeTagKey(nbtKey);
          cleanEmptyTag(stack);
        } else {
          stack.getOrCreateTag().put(nbtKey, value.copyTag());
        }
      }

      @Override
      public boolean isPresent(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(nbtKey, Tag.TAG_COMPOUND);
      }
    };
  }

  private static DataComponentType.NbtBridge<Integer> intTagBridge(String nbtKey) {
    return new DataComponentType.NbtBridge<>() {
      @Nullable
      @Override
      public Integer read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(nbtKey, Tag.TAG_ANY_NUMERIC) ? tag.getInt(nbtKey) : null;
      }

      @Override
      public void write(ItemStack stack, @Nullable Integer value) {
        if (value == null) {
          stack.removeTagKey(nbtKey);
          cleanEmptyTag(stack);
        } else {
          stack.getOrCreateTag().putInt(nbtKey, value);
        }
      }

      @Override
      public boolean isPresent(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(nbtKey, Tag.TAG_ANY_NUMERIC);
      }
    };
  }

  //? if <1.18 {
  /^private static CompoundTag storeEnchantment(ResourceLocation id, int level) {
    CompoundTag tag = new CompoundTag();
    tag.putString("id", id.toString());
    tag.putShort("lvl", (short)level);
    return tag;
  }
  ^///?}

  private static DataComponentType.NbtBridge<ItemEnchantments> enchantmentBridge(String listKey) {
    return new DataComponentType.NbtBridge<>() {
      @Nullable
      @Override
      public ItemEnchantments read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(listKey, Tag.TAG_LIST)) {
          return null;
        }
        ListTag list = tag.getList(listKey, Tag.TAG_COMPOUND);
        Object2IntOpenHashMap<Holder<Enchantment>> map = new Object2IntOpenHashMap<>(list.size());
        for (int i = 0; i < list.size(); i++) {
          CompoundTag entry = list.getCompound(i);
          ResourceLocation id = /^? if <1.18 {^//^ResourceLocation.tryParse(entry.getString("id"))^//^?} else {^/EnchantmentHelper.getEnchantmentId(entry)/^?}^/;
          if (id != null) {
            BuiltInRegistries.ENCHANTMENT.getOptional(id).ifPresent(ench ->
              map.put(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(ench), /^? if <1.18 {^//^Math.max(0, Math.min(255, entry.getInt("lvl")))^//^?} else {^/EnchantmentHelper.getEnchantmentLevel(entry)/^?}^/));
          }
        }
        return map.isEmpty() ? ItemEnchantments.EMPTY : new ItemEnchantments(map, true);
      }

      @Override
      public void write(ItemStack stack, @Nullable ItemEnchantments value) {
        if (value == null || value.isEmpty()) {
          stack.removeTagKey(listKey);
          cleanEmptyTag(stack);
          return;
        }
        ListTag list = new ListTag();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : value.entrySet()) {
          ResourceLocation id = /^? if <1.18 {^//^BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey().value())^//^?} else {^/EnchantmentHelper.getEnchantmentId(entry.getKey().value())/^?}^/;
          if (id != null) {
            list.add(/^? if <1.18 {^//^storeEnchantment(id, entry.getIntValue())^//^?} else {^/EnchantmentHelper.storeEnchantment(id, entry.getIntValue())/^?}^/);
          }
        }
        stack.getOrCreateTag().put(listKey, list);
      }

      @Override
      public boolean isPresent(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(listKey, Tag.TAG_LIST);
      }
    };
  }

  private static <T> DataComponentType.NbtBridge<T> customOrDefault(String key, Codec<T> codec, java.util.function.Function<Item, T> defaultFn) {
    return new DataComponentType.NbtBridge<>() {
      @Nullable
      @Override
      public T read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(DataComponentType.CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)) {
          CompoundTag comps = tag.getCompound(DataComponentType.CUSTOM_COMPONENTS_KEY);
          if (comps.contains(key)) {
            T val = codec.parse(DataComponentRegistry.nbtOps(), comps.get(key)).result().orElse(null);
            if (val != null) {
              return val;
            }
          }
        }
        return defaultFn.apply(stack.getItem());
      }

      @Override
      public void write(ItemStack stack, @Nullable T value) {
        if (value == null) {
          CompoundTag tag = stack.getTag();
          if (tag != null && tag.contains(DataComponentType.CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag comps = tag.getCompound(DataComponentType.CUSTOM_COMPONENTS_KEY);
            comps.remove(key);
            if (comps.isEmpty()) {
              tag.remove(DataComponentType.CUSTOM_COMPONENTS_KEY);
            }
            cleanEmptyTag(stack);
          }
          return;
        }
        codec.encodeStart(DataComponentRegistry.nbtOps(), value).result().ifPresent(encoded -> {
          CompoundTag tag = stack.getOrCreateTag();
          CompoundTag comps = tag.getCompound(DataComponentType.CUSTOM_COMPONENTS_KEY);
          comps.put(key, encoded);
          tag.put(DataComponentType.CUSTOM_COMPONENTS_KEY, comps);
        });
      }

      @Override
      public boolean isPresent(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null
          && tag.contains(DataComponentType.CUSTOM_COMPONENTS_KEY, Tag.TAG_COMPOUND)
          && tag.getCompound(DataComponentType.CUSTOM_COMPONENTS_KEY).contains(key);
      }

      @Nullable
      @Override
      public T itemDefault(Item item) {
        return defaultFn.apply(item);
      }
    };
  }
}
*///?}
