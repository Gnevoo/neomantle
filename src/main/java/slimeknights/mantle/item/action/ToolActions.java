package slimeknights.mantle.item.action;

//? if <26.3
import net.minecraft.world.item.AxeItem;
//? if >=1.19.4
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
//? if <26.3
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
//? if <1.21.5
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
//? if <26.3
import net.minecraft.world.item.ShovelItem;
//? if >=1.17
import net.minecraft.world.item.SpyglassItem;
//? if <1.21.5
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

/** Actions of the vanilla tools */
public final class ToolActions {
  private ToolActions() {}

  public static final ToolAction AXE_DIG = ToolAction.get("axe_dig");
  public static final ToolAction PICKAXE_DIG = ToolAction.get("pickaxe_dig");
  public static final ToolAction SHOVEL_DIG = ToolAction.get("shovel_dig");
  public static final ToolAction HOE_DIG = ToolAction.get("hoe_dig");
  public static final ToolAction SWORD_DIG = ToolAction.get("sword_dig");
  public static final ToolAction SHEARS_DIG = ToolAction.get("shears_dig");

  /** Removes the bark from logs */
  public static final ToolAction AXE_STRIP = ToolAction.get("axe_strip");
  /** Removes the oxidation from copper */
  public static final ToolAction AXE_SCRAPE = ToolAction.get("axe_scrape");
  /** Removes the wax from copper */
  public static final ToolAction AXE_WAX_OFF = ToolAction.get("axe_wax_off");
  /** Makes paths */
  public static final ToolAction SHOVEL_FLATTEN = ToolAction.get("shovel_flatten");
  /** Puts out campfires */
  public static final ToolAction SHOVEL_DOUSE = ToolAction.get("shovel_douse");
  /** Makes farmland */
  public static final ToolAction HOE_TILL = ToolAction.get("till");
  /** Hits the entities around the target */
  public static final ToolAction SWORD_SWEEP = ToolAction.get("sword_sweep");
  /** Shears sheep and similar entities */
  public static final ToolAction SHEARS_HARVEST = ToolAction.get("shears_harvest");
  public static final ToolAction SHEARS_REMOVE_ARMOR = ToolAction.get("shears_remove_armor");
  public static final ToolAction SHEARS_CARVE = ToolAction.get("shears_carve");
  /** Breaks tripwire without triggering it */
  public static final ToolAction SHEARS_DISARM = ToolAction.get("shears_disarm");
  /** Stops plants from growing */
  public static final ToolAction SHEARS_TRIM = ToolAction.get("shears_trim");
  public static final ToolAction SHIELD_BLOCK = ToolAction.get("shield_block");
  public static final ToolAction FISHING_ROD_CAST = ToolAction.get("fishing_rod_cast");
  public static final ToolAction TRIDENT_THROW = ToolAction.get("trident_throw");
  public static final ToolAction BRUSH_BRUSH = ToolAction.get("brush_brush");
  public static final ToolAction FIRESTARTER_LIGHT = ToolAction.get("firestarter_light");
  public static final ToolAction SPYGLASS_SCOPE = ToolAction.get("spyglass_scope");

  /** Actions of each vanilla item class, items that extend them get the same */
  private static final Map<Class<? extends Item>,Set<ToolAction>> DEFAULTS = Map.ofEntries(
    //? if <26.3
    Map.entry(AxeItem.class, Set.of(AXE_DIG, AXE_STRIP, AXE_SCRAPE, AXE_WAX_OFF)),
    //? if <1.21.5
    Map.entry(PickaxeItem.class, Set.of(PICKAXE_DIG)),
    //? if <26.3
    Map.entry(ShovelItem.class, Set.of(SHOVEL_DIG, SHOVEL_FLATTEN, SHOVEL_DOUSE)),
    //? if <26.3
    Map.entry(HoeItem.class, Set.of(HOE_DIG, HOE_TILL)),
    //? if <1.21.5
    Map.entry(SwordItem.class, Set.of(SWORD_DIG, SWORD_SWEEP)),
    Map.entry(ShearsItem.class, Set.of(SHEARS_DIG, SHEARS_HARVEST, SHEARS_REMOVE_ARMOR, SHEARS_CARVE, SHEARS_DISARM, SHEARS_TRIM)),
    Map.entry(ShieldItem.class, Set.of(SHIELD_BLOCK)),
    Map.entry(FishingRodItem.class, Set.of(FISHING_ROD_CAST)),
    Map.entry(TridentItem.class, Set.of(TRIDENT_THROW)),
    //? if >=1.19.4
    Map.entry(BrushItem.class, Set.of(BRUSH_BRUSH)),
    //? if >=1.17
    Map.entry(SpyglassItem.class, Set.of(SPYGLASS_SCOPE)),
    Map.entry(FlintAndSteelItem.class, Set.of(FIRESTARTER_LIGHT)));

  /** Checks if items of the class of the given one perform the action */
  static boolean isDefault(Item item, ToolAction action) {
    //? if >=1.21.5 {
    /*if (action == PICKAXE_DIG && item.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.PICKAXES)) {
      return true;
    }
    if ((action == SWORD_DIG || action == SWORD_SWEEP) && item.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.SWORDS)) {
      return true;
    }
    *///?}
    //? if >=26.3 {
    /*if ((action == AXE_DIG || action == AXE_STRIP || action == AXE_SCRAPE || action == AXE_WAX_OFF) && item.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.AXES)) {
      return true;
    }
    if ((action == SHOVEL_DIG || action == SHOVEL_FLATTEN || action == SHOVEL_DOUSE) && item.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.SHOVELS)) {
      return true;
    }
    if ((action == HOE_DIG || action == HOE_TILL) && item.builtInRegistryHolder().is(net.minecraft.tags.ItemTags.HOES)) {
      return true;
    }
    *///?}
    for (Entry<Class<? extends Item>,Set<ToolAction>> entry : DEFAULTS.entrySet()) {
      if (entry.getKey().isInstance(item) && entry.getValue().contains(action)) {
        return true;
      }
    }
    return false;
  }
}
