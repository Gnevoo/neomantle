package slimeknights.mantle.recipe.condition;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

/** Registers Mantle's custom resource conditions */
@SuppressWarnings("unused")
public class MantleConditions {
  private MantleConditions() {}

  /** Registers the condition types with Fabric's resource condition registry */
  public static void init() {
    ResourceConditions.register(TagEmptyCondition.TYPE);
    ResourceConditions.register(TagFilledCondition.TYPE);
    ResourceConditions.register(TagCombinationCondition.TYPE);
  }
}
