package slimeknights.mantle.client;

//? if >=1.21.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

/^* Atlas access helpers, the model manager no longer gives out its atlases directly ^/
public final class AtlasCompat {
  private AtlasCompat() {}

  /^* Atlas manager of the game ^/
  public static AtlasManager manager() {
    return Minecraft.getInstance().getAtlasManager();
  }

  /^* Sprite of the block atlas ^/
  public static TextureAtlasSprite blockAtlasSprite(ResourceLocation id) {
    return manager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(id);
  }

  /^* Getter of the block atlas sprites, for code that runs after all sprites are loaded, like the atlas given before by {@link Minecraft#getTextureAtlas} ^/
  public static Function<ResourceLocation,TextureAtlasSprite> blockAtlasGetter() {
    return AtlasCompat::blockAtlasSprite;
  }

  /^* Sprite of the given material from its atlas, like {@link Material#sprite} did before ^/
  public static TextureAtlasSprite sprite(Material material) {
    return manager().get(material);
  }

  /^* Ids of all atlases that are loaded, like the keys of the old atlas set ^/
  public static Set<ResourceLocation> atlasIds() {
    Set<ResourceLocation> ids = new HashSet<>();
    manager().forEach((id, atlas) -> ids.add(id));
    return ids;
  }
}
*///?}
