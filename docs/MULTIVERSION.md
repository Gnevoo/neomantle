# Versiones de Minecraft

Un solo código para todas las versiones, con [Stonecutter](https://stonecutter.kikugie.dev/). Cada grupo de versiones que
puede compartir jar es un proyecto de Gradle con el nombre de la más nueva:

| Proyecto | Minecraft | Notas |
|---|---|---|
| `1.20.6` | 1.20.5 y 1.20.6 | Sin JEI, porque su API para 1.20.6 es anterior a la que usa el mod. |
| `1.21.1` | 1.21 y 1.21.1 | La versión en la que está escrito el código. |

## Uso

```
./gradlew :1.21.1:build
./gradlew :1.20.6:runDatagen        # hace falta antes de compilar cualquiera que no sea 1.21.1
./gradlew :1.20.6:build :1.20.6:runGameTest
```

El jar queda en `versions/<proyecto>/build/libs`. Los datos generados de 1.21.1 están en `src/generated/resources`; los de
las demás versiones cambian de formato y no se guardan en el repositorio, van a `versions/<proyecto>/build/generated/data`.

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
3. `runDatagen`, `build` y `runGameTest`. Los mixins de cliente solo se comprueban al abrir el juego, aquí con Neo Tinkers'.
4. Probar el jar en cada versión de Minecraft del grupo, no solo en la del proyecto, y con la Fabric API mínima declarada.
5. Añadir el jar en `.github/stores.json` y la fila en la tabla de este archivo y del README.
