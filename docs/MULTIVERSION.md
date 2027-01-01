# Versiones de Minecraft

Un solo código para todas las versiones, con [Stonecutter](https://stonecutter.kikugie.dev/). Cada grupo de versiones que
puede compartir jar es un proyecto de Gradle con el nombre de la más nueva:

| Proyecto | Minecraft | Notas |
|---|---|---|
| `1.16.5` | 1.16.5 | Java 16 o posterior, aunque el juego use Java 8 de serie: hay que elegirlo en el lanzador. Como 1.17.1 y, además, no hay sombreadores ni pila de matrices del modelo (`compat.client.OldRender` y `OldMatrix`), los textos emergentes solo admiten texto, el juego no envía las etiquetas de otros registros (`compat.tag.OldTags` las carga y las envía) y no existe el sistema de pruebas del juego: `slimeknights.mantle.gametest.old.TestRunner` abre el cliente, crea un mundo plano y ejecuta allí las mismas pruebas. Por eso `runGameTest` necesita una pantalla y se omite en la integración continua. El ID de la Fabric API es `fabric`. |
| `1.17.1` | 1.17 y 1.17.1 | Java 16. Como 1.18.2 y, además, los registros no tienen `Holder` ni etiquetas (`compat.registry` y `compat.tag.TagKey`), la Fabric API no tiene atributos de fluidos (`compat.fluid`), ni eventos al cargar etiquetas y paquetes de datos (`compat.event`), ni sombreadores de mods (`compat.client.CoreShaderRegistrationCallback`), el Gson es antiguo (`compat.OldGson`), los datos de los bloques se guardan y se envían de otra forma, y no hay conjuntos de estructuras, así que falta `/mantle remove structure_set`. El ID de la Fabric API es `fabric`. La de 1.17 es más antigua: el jar lleva dentro las partes que le faltan (`build.gradle`) y no puede usar lo que el juego añadió en 1.17.1, como los métodos de `EnchantmentHelper` para los datos o `containerTick` en las pantallas. |
| `1.18.1` | 1.18 y 1.18.1 | Java 17. Como 1.18.2 con lo que cambia en 1.17.1, salvo que el código y los datos de los bloques ya son los de 1.18.2 y el sombreador de los fluidos usa la distancia cilíndrica de la niebla. |
| `1.18.2` | 1.18.2 | Java 17. Como 1.19.2 y, además, los textos son `TextComponent` y `TranslatableComponent` (`slimeknights.mantle.compat.text`), los archivos de los packs y las etiquetas se leen con otras clases (`compat.resource` y `compat.tag`), la Fabric API no tiene ingredientes propios (`compat.ingredient`, con el mismo formato) y los comandos no reciben los registros. |
| `1.19.2` | 1.19, 1.19.1 y 1.19.2 | Java 17. Como 1.19.3 y, además, los registros están en `Registry` (los imita `slimeknights.mantle.compat.registry`), las matemáticas son las de `com.mojang.math` y no JOML, las recetas no tienen categoría en el libro, los generadores de datos usan `DataGenerator`, las texturas de los fluidos se añaden al atlas con código y no hay carteles colgantes. El mismo jar sirve en 1.19 y 1.19.1, aunque su Fabric API no tenga ingredientes propios (va dentro del jar el módulo `fabric-recipe-api-v1`), tipos de camino por bloque (`compat.BlockPathTypeRegistry`) ni restos de fabricación según la pila (`compat.item.Remainders`), y aunque el constructor de `Font` y el orden de unos métodos de dibujo cambien. |
| `1.19.3` | 1.19.3 | Java 17. Como 1.19.4 y, además, no hay tipos de daño en los datos (los imita `slimeknights.mantle.compat.damage`), ni adornos de armadura, ni `BlockSetType`, y las recetas no reciben los registros. |
| `1.19.4` | 1.19.4 | Java 17. Como 1.20.1 y, además, las pantallas dibujan sin `GuiGraphics`, que imita `slimeknights.mantle.compat.client.GuiGraphics`, y el botín no tiene `LootParams`. |
| `1.20.1` | 1.20 y 1.20.1 | Java 17. Sin `RecipeHolder`, `AdvancementHolder` ni paquetes con tipo, y el botín se lee con Gson: los imita `slimeknights.mantle.compat`. |
| `1.20.2` | 1.20.2 | Java 17. Sin `ShapedRecipePattern`, con el `RecipeOutput` propio de esa versión y sin `BlockState` en algunos métodos (`BlockCompat`). |
| `1.20.4` | 1.20.3 y 1.20.4 | Java 17. Minecraft aún no tenía componentes en los objetos ni `StreamCodec`: `slimeknights.mantle.compat` los imita sobre el NBT. |
| `1.20.6` | 1.20.5 y 1.20.6 | Sin JEI, porque su API para 1.20.6 es anterior a la que usa el mod. |
| `1.21.1` | 1.21 y 1.21.1 | La versión en la que está escrito el código. |
| `1.21.3` | 1.21.2 y 1.21.3 | El servidor ya no envía las recetas al cliente, lo hace `RecipeSync`. |
| `1.21.4` | 1.21.4 | Minecraft ya no admite `overrides` ni tintes por código en los objetos: `mantle:item` (`OverridesItemModel`) dibuja los modelos de siempre, y `convert-resources.gradle` crea los `assets/*/items`. |
| `1.21.5` | 1.21.5 | Los modelos de bloque son `BlockStateModel` y partes: Mantle conserva su propio `BakedModel` como capa encima. El dibujado usa `RenderPipeline`, y los getters de NBT devuelven `Optional` (`NbtCompat`). |
| `1.21.8` | 1.21.6, 1.21.7 y 1.21.8 | Las pantallas se dibujan en 2D y por orden de llamada (`GuiPose`, `GuiCompat`), y las estructuras de los libros usan su propio dibujo (`StructureRenderer`). Los bloques guardan en `ValueOutput`: `MantleBlockEntity` lo pasa a las etiquetas de siempre. Los shaders van en `src/compat/uniform_blocks`. |
| `1.21.10` | 1.21.9 y 1.21.10 | El mundo se dibuja por envíos (`SubmitNodeCollector`): `SubmitBufferSource` y `DirectBlockEntityRenderer` dejan que nuestros bloques sigan dibujando en un `MultiBufferSource`. Los atlas se piden a `AtlasCompat`, y el ratón y el teclado llegan como eventos. |
| `1.21.11` | 1.21.11 | `ResourceLocation` pasa a llamarse `Identifier`, los `RenderType` se hacen con `RenderSetup` y los permisos son conjuntos. Los `BakedQuad` ya no llevan un color por vértice: `ColoredQuad` lo guarda aparte. |
| `26.1.2` | 26.1, 26.1.1 y 26.1.2 | Java 25. Minecraft ya no viene ofuscado: Loom no remapea y el jar sale de `jar`, no de `remapJar`. Muchas clases cambian de nombre o de paquete (`>=26.1` en `stonecutter.gradle`), las pantallas usan `extract*` en lugar de `render*`, y los quads guardan color y luz con `QuadTransforms.VertexData`. |
| `26.2` | 26.2 | `MultiBufferSource` desaparece y Mantle lleva una copia de la interfaz. Lo que se dibuja encima del juego está en `Hud`. |
| `26.3` | 26.3 | El dibujado bajo nivel pasa a `com.mojang.renderpearl` y los shaders se compilan también para Vulkan: `convert-resources.gradle` les pone los `layout(location)`. Necesita Fabric Loader 0.19.3. Los botones del ratón cambian de número (1 izquierdo, 2 central, 3 derecho): nuestras pantallas usan siempre 0, 1 y 2, y `MouseButtons` de Mantle los convierte al recibir un clic del juego o al pasarlo a un botón suyo. |
| `26.4.1` | 26.4 y 26.4.1 | Un fluido es a la vez quieto y en movimiento, así que no hay `flowing_x`. Los argumentos y permisos de los comandos tienen que ser de Minecraft (`SuggestionCompat`, `PermissionCompat`) y las casillas son widgets. La Fabric API para 26.4.1 pide Fabric Loader 0.20. |

## Uso

```
./gradlew :1.21.1:build
./gradlew :1.20.6:runDatagen        # hace falta antes de compilar 1.20.6
./gradlew :1.20.6:build :1.20.6:runGameTest
```

El jar queda en `versions/<proyecto>/build/libs`. Para abrir 26.3 o más nuevas en una pantalla virtual (Xvfb) hacen falta
`SDL_VIDEO_FORCE_EGL=1` y `SDL_VIDEO_X11_FORCE_EGL=1`. Los datos generados de 1.21.1 están en `src/generated/resources`; los de
1.20.6 cambian de formato y no se guardan en el repositorio, van a `versions/1.20.6/build/generated/data`. Desde 1.21.2 no hay
que generar nada, y tampoco en 1.20.4 y anteriores: `gradle/convert-resources.gradle`, igual en los dos repositorios, pasa los de 1.21.1 al formato de esa versión al
compilar. Las etiquetas `c:` que le falten a la Fabric API de una versión van en `src/compat/<proyecto>/data`.

Con la variable `MINECRAFT_VERSIONS=1.20.6` Gradle solo prepara esa versión y la 1.21.1, que tiene el código. Así compila
`release.yml`, con un trabajo por versión. Solo se ejecuta al subir una etiqueta `fabric-X`: ni las ramas ni los pull requests compilan en
Actions. Antes de publicar, prueba en local con los comandos de arriba.

## Dónde va cada diferencia

1. **Números de versión y dependencias**: `versions/<proyecto>/gradle.properties`.
2. **Un cambio de nombre o de paquete sin cambio de comportamiento**: una línea en `stonecutter.gradle`.
3. **Unas líneas distintas**: comentarios de Stonecutter. Lo que está activo es siempre lo de 1.21.1:

   ```java
   //? if >=1.21 {
   nuevo();
   //?} else {
   /*viejo();
   *///?}
   ```

4. **La misma diferencia en muchos sitios**: una clase `*Compat` que esconda el cambio, y una línea en `stonecutter.gradle`
   que lleve a ella.

No cambies de versión activa al hacer un commit: el código se guarda siempre en 1.21.1 (`./gradlew "Reset active project"`).

## Añadir una versión

1. `versions/<nueva>/gradle.properties` copiado de la más cercana, y la versión en `settings.gradle`.
2. Compilar, y arreglar con las cuatro formas de arriba.
3. `build` y `runGameTest`. Los mixins de cliente solo se comprueban al abrir el juego, aquí con Neo Tinkers'.
4. Probar el jar en cada versión de Minecraft del grupo, no solo en la del proyecto, y con la Fabric API mínima declarada.
5. Añadir el jar en `.github/stores.json` y la fila en la tabla de este archivo y del README.
