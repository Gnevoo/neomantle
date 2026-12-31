package slimeknights.mantle.compat.client;

//? if (>=1.17 <1.18.2) || (>=1.19 <1.19.3) {
/*import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import java.io.IOException;
import java.util.function.Consumer;

// Shaders of the mods, as the event that Fabric has since 1.18.2
@FunctionalInterface
public interface CoreShaderRegistrationCallback {
  Event<CoreShaderRegistrationCallback> EVENT = EventFactory.createArrayBacked(CoreShaderRegistrationCallback.class, listeners -> context -> {
    for (CoreShaderRegistrationCallback listener : listeners) {
      listener.registerShaders(context);
    }
  });

  void registerShaders(RegistrationContext context) throws IOException;

  @FunctionalInterface
  interface RegistrationContext {
    void register(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> loadCallback) throws IOException;
  }

  // The game only looks for shaders in its own namespace. The names of ours start with the ID of the mod and a slash, here they become files of the mod
  static ShaderInstance create(ResourceProvider resources, ResourceLocation id, VertexFormat format) throws IOException {
    String prefix = "shaders/core/" + id.getNamespace() + "/";
    ResourceProvider provider = location -> resources.getResource(location.getPath().startsWith(prefix)
      ? new ResourceLocation(id.getNamespace(), "shaders/core/" + location.getPath().substring(prefix.length()))
      : location);
    return new ShaderInstance(provider, id.getNamespace() + "/" + id.getPath(), format);
  }
}
*///?}
