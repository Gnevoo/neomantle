package slimeknights.mantle.data.listener;

//? if >=1.21.2 {
/*import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;

import java.util.Map;

/^* Reload listener that gets the JSON of each file, as the vanilla one did before Minecraft 1.21.2 ^/
public abstract class JsonReloadListener extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener<JsonElement> {
  protected JsonReloadListener(Gson gson, String folder) {
    super(ExtraCodecs.JSON, /^? if >=1.21.4 {^//^net.minecraft.resources.FileToIdConverter.json(folder)^//^?} else {^/folder/^?}^/);
  }

  /^* Reads all files in the folder ^/
  public static void scanDirectory(ResourceManager manager, String folder, Gson gson, Map<ResourceLocation,JsonElement> output) {
    scanDirectory(manager, /^? if >=1.21.4 {^//^net.minecraft.resources.FileToIdConverter.json(folder)^//^?} else {^/folder/^?}^/, JsonOps.INSTANCE, ExtraCodecs.JSON, output);
  }
}
*///?}
