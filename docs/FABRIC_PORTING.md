# Porting Mantle code to Fabric

Rules and patterns used to move this code base from NeoForge 1.21.1 to Fabric 1.21.1. The port is native: only Minecraft and Fabric API.
No class from `net.neoforged`, no Porting Lib, no compatibility layer.

## Rules

- Keep behavior, public names and JSON formats, except where this file says otherwise. If something cannot keep its behavior, leave a `// TODO(fabric): <what is missing and why>` and report it. Never drop a feature silently.
- Do not copy code from NeoForge (LGPL, this project is MIT). Write it from the described behavior.
- Delete methods that only existed as `@Deprecated(forRemoval = true)` overloads, once nothing calls them.
- Review the design of what you touch: remove duplicated logic, dead code, needless static mutable state and swallowed errors. Do not make unrelated refactors.
- Style: 2 spaces, no wildcard imports, Javadoc on public API that says what it does and not how it was ported. Comments only for what the code cannot say.
- No mention of the port in comments ("on Fabric we...", "NeoForge did..."). Delete existing ones that describe NeoForge.
- Client-only classes (`net.minecraft.client.*`) may only be touched from `slimeknights.mantle.client` or classes only loaded from there.

## Patterns

| NeoForge | Here |
|---|---|
| `@Mod` class, mod bus, `IEventBus` parameters | `Mantle implements ModInitializer`, `client/MantleClient implements ClientModInitializer`. A class that needs setup has a static `init()` without parameters |
| `@SubscribeEvent`, `NeoForge.EVENT_BUS` | A Fabric API callback registered in `init()`. If there is none, a small mixin in `slimeknights.mantle.mixin` that calls a static method of the feature |
| `DeferredRegister`, `RegisterEvent` | `registration/ModRegistrar` (`ModRegistrar.of(Mantle.modId).register(registryKey, name, supplier)`) and the classes of `registration/deferred` |
| `DeferredHolder` | `registration/RegistryEntry` (`get()`, `getId()`, `getKey()`, `holder()`) |
| `ICondition` | Fabric `ResourceCondition`: `getType()` and `test(@Nullable HolderLookup.Provider)`. Written under `fabric:load_conditions` (`ResourceConditions.CONDITIONS_KEY`) |
| `IContext.getTag(tag)` | `data/LoadedTags.get(tag)`, valid during and after a reload |
| `TrueCondition`, `FalseCondition`, `NotCondition`, `ModLoadedCondition` | `ResourceConditions.alwaysTrue()`, `alwaysFalse()`, `not(...)`, `allModsLoaded(...)` |
| `ICustomIngredient`, `IngredientType` | Fabric `CustomIngredient`, `CustomIngredientSerializer` (`CustomIngredientSerializer.register`). `getItems()` stream becomes `getMatchingStacks()` list, `isSimple()` becomes `!requiresTesting()` |
| `RecipeOutput.withConditions` | The recipe data generator of Fabric: `FabricRecipeProvider.withConditions(output, conditions)` semantics, see `recipe/data/IRecipeHelper#withCondition` |
| `AddReloadListenerEvent`, `RegisterClientReloadListenersEvent` | `data/listener/ReloadListeners.data(id, listener)` and `.resources(id, listener)` |
| `OnDatapackSyncEvent` | `ReloadListeners.sync(network, packetSupplier)` |
| Conditions inside a `SimpleJsonResourceReloadListener` | Nothing to do, Fabric API filters the files before `apply` |
| `ModList.get().isLoaded(id)` | `FabricLoader.getInstance().isModLoaded(id)` |
| `ModContainer.getModInfo().getDisplayName()` | `FabricLoader.getInstance().getModContainer(id).map(mod -> mod.getMetadata().getName())` |
| `FMLEnvironment.dist == Dist.CLIENT` | `FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT` |
| `Tags.Items`, `Tags.Blocks`, `Tags.Fluids` | `ConventionalItemTags`, `ConventionalBlockTags`, `ConventionalFluidTags` (package `net.fabricmc.fabric.api.tag.convention.v2`) |
| NeoForge `FluidStack` | `slimeknights.mantle.fluid.FluidStack`, amounts in millibuckets, `getHoverName()`, `FluidStack.BUCKET` = 1000 |
| `FluidType` | `fluid/FluidAttributes` for our fluids. For any fluid: `FluidVariantAttributes` with `stack.toVariant()` (`getTemperature`, `getLuminance`, `isLighterThanAir`, `getFillSound`, `getEmptySound`) |
| `BaseFlowingFluid` | `fluid/MantleFlowingFluid` |
| `entity.getFluidTypeHeight`, `isInFluidType`, `getEyeInFluidType` | `fluid/EntityFluidContact`: entities float, swim and drown in our fluids without the water tag |
| `serverPlayer.openMenu(provider, pos)` | `serverPlayer.openMenu(provider)`. The provider implements `ExtendedScreenHandlerFactory<D>`, `NameableBlockEntity` already does it with its position. Menus: `MenuTypeDeferredRegister` and `BaseContainerMenu.getClientBlockEntity(pos, type)` |
| `Item.getBurnTime` | `FuelRegistry.INSTANCE.add(this, burnTime)` in the constructor |
| `getCloneItemStack(state, target, level, pos, player)` | `getCloneItemStack(level, pos, state)` |
| `getRenderBoundingBox` of a renderer | Dropped, there is no box to cull. `shouldRenderOffScreen` keeps rendering outside the section |
| `ItemTags.create(id)`, `BlockTags.create(id)` | `TagKey.create(Registries.ITEM, id)`, `TagKey.create(Registries.BLOCK, id)` |
| `slot.getSlotIndex()` | `slot.getContainerSlot()` |
| `remove` list of tag files | Dropped, tag files only add entries or replace the tag |
| `IClientFluidTypeExtensions.of(fluid)` | `FluidVariantRendering.getSprites(variant)` (index 0 still, 1 flowing) and `getColor(variant)` |
| `IFluidHandler`, `IFluidHandlerItem` | `Storage<FluidVariant>`. Use the millibucket helpers of `fluid/FluidTransferHelper` (`fill`, `drain`, `simulateFill`, `getDrainable`, `tryTransfer`). `SIMULATE` is a transaction that is not committed |
| `level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side)` | `FluidStorage.SIDED.find(level, pos, side)` |
| `stack.getCapability(Capabilities.FluidHandler.ITEM)` | `ContainerItemContext.withConstant(stack).find(FluidStorage.ITEM)` to read |
| `IItemHandler`, `Capabilities.ItemHandler.BLOCK` | `Container` inside our code, `ItemStorage.SIDED` for other mods |
| Data attachments | `AttachmentRegistry` of Fabric |
| `ExistingFileHelper` | Dropped. Providers do not check that the referenced files exist |
| `BlockTagsProvider`, `FluidTagsProvider` | `FabricTagProvider.BlockTagProvider`, `FluidTagProvider`, or `FabricTagProvider<T>` |
| `ModConfigSpec` | `config/ConfigFile` |
| Access transformer | `src/main/resources/mantle.accesswidener` |

## Where to look things up

Signatures must be checked, never guessed. The sources use Mojang names:

- Fabric API: folder `fabsrc` of the scratchpad given in the task.
- Minecraft: folder `mcsrc` of the scratchpad. It contains NeoForge patches: methods with a NeoForge comment or a `net.neoforged` type do not exist here.
