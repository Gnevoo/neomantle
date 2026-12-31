package slimeknights.mantle.compat.condition;

//? if <1.17 {
/*import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

// Conditions of the recipes that are being generated, as the class that Fabric has since 1.17
public final class FabricDataGenHelper {
  private static final Map<Object, ConditionJsonProvider[]> CONDITIONS = new IdentityHashMap<>();

  private FabricDataGenHelper() {}

  public static void addConditions(Object object, ConditionJsonProvider[] conditions) {
    CONDITIONS.merge(object, conditions, ArrayUtils::addAll);
  }

  @Nullable
  public static ConditionJsonProvider[] consumeConditions(Object object) {
    return CONDITIONS.remove(object);
  }
}
*///?}
