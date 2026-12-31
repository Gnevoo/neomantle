package slimeknights.mantle.compat.data;

//? if <1.19.3 {
/*import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.RegistryAccess;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

// Tag providers with the constructors and methods of 1.19.3
public final class LookupTagProvider {
  private LookupTagProvider() {}

  public abstract static class BlockTagProvider extends FabricTagProvider.BlockTagProvider {
    private final CompletableFuture<RegistryAccess> registries;

    public BlockTagProvider(FabricDataGenerator generator, CompletableFuture<RegistryAccess> registries) {
      super(generator);
      this.registries = registries;
    }

    protected abstract void addTags(RegistryAccess registries);

    @Override
    protected void generateTags() {
      addTags(this.registries.join());
    }
  }

  public abstract static class ItemTagProvider extends FabricTagProvider.ItemTagProvider {
    private final CompletableFuture<RegistryAccess> registries;

    public ItemTagProvider(FabricDataGenerator generator, CompletableFuture<RegistryAccess> registries, @Nullable FabricTagProvider.BlockTagProvider blocks) {
      super(generator, blocks);
      this.registries = registries;
    }

    public ItemTagProvider(FabricDataGenerator generator, CompletableFuture<RegistryAccess> registries) {
      this(generator, registries, null);
    }

    protected abstract void addTags(RegistryAccess registries);

    @Override
    protected void generateTags() {
      addTags(this.registries.join());
    }
  }

  public abstract static class FluidTagProvider extends FabricTagProvider.FluidTagProvider {
    private final CompletableFuture<RegistryAccess> registries;

    public FluidTagProvider(FabricDataGenerator generator, CompletableFuture<RegistryAccess> registries) {
      super(generator);
      this.registries = registries;
    }

    protected abstract void addTags(RegistryAccess registries);

    @Override
    protected void generateTags() {
      addTags(this.registries.join());
    }
  }

  public abstract static class EntityTypeTagProvider extends FabricTagProvider.EntityTypeTagProvider {
    private final CompletableFuture<RegistryAccess> registries;

    public EntityTypeTagProvider(FabricDataGenerator generator, CompletableFuture<RegistryAccess> registries) {
      super(generator);
      this.registries = registries;
    }

    protected abstract void addTags(RegistryAccess registries);

    @Override
    protected void generateTags() {
      addTags(this.registries.join());
    }
  }
}
*///?}
