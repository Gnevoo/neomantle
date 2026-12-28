package slimeknights.mantle.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Helpers to work with {@link DataComponents#CUSTOM_DATA} */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomDataHelper {
  /**
   * Gets the custom data of a stack without copying it, for places that read it often such as rendering.
   * Use {@link CustomData#update(net.minecraft.core.component.DataComponentType, ItemStack, java.util.function.Consumer)} to change it.
   * @param stack  Stack to read
   * @return  Custom data, or an empty tag if it has none. It's shared with other stacks, so neither it nor any tag inside may be modified.
   */
  @SuppressWarnings("deprecation")
  public static CompoundTag read(ItemStack stack) {
    return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
  }
}
