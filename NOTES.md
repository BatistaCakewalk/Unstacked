# Minecraft 26.2 stack-count internals

Inspected Loom's mapped 26.2 sources in `.gradle/loom-cache/minecraftMaven/net/minecraft/` on 2026-12-08. The common source jar is `minecraft-common-a8e9c7b123/26.2/minecraft-common-a8e9c7b123-26.2-sources.jar`; the client source jar is `minecraft-clientOnly-a8e9c7b123/26.2/minecraft-clientOnly-a8e9c7b123-26.2-sources.jar`.

## Verified count constraints

- `net/minecraft/core/component/DataComponents.java`, `MAX_STACK_SIZE`: persistent `ExtraCodecs.intRange(1, 99)` and network-synchronized `ByteBufCodecs.VAR_INT`. This is the `max_stack_size` component codec constraint (1–99).
- `net/minecraft/world/item/ItemStack.java`, `MAP_CODEC`: field `count` uses `ExtraCodecs.intRange(1, 99)` (defaults to 1). `CODEC` wraps this map codec. `validateStrict` also rejects a count greater than `getMaxStackSize()`.
- `net/minecraft/world/item/ItemStack.java`, `createOptionalStreamCodec`: reads and writes the count with `RegistryFriendlyByteBuf.readVarInt` / `writeVarInt`; this stream codec itself has no 99 limit. `STREAM_CODEC` delegates to `OPTIONAL_STREAM_CODEC` and rejects empty stacks. `validatedStreamCodec` validates decoded stacks through `ItemStack.CODEC`.
- `net/minecraft/world/item/Item.java`, `DEFAULT_MAX_STACK_SIZE`, `ABSOLUTE_MAX_STACK_SIZE`, and `getMaxStackSize`: defaults are 64 and 99; `getMaxStackSize` reads the item's `MAX_STACK_SIZE` data component.
- `net/minecraft/world/item/ItemInstance.java`, default `getMaxStackSize`: reads `DataComponents.MAX_STACK_SIZE` from the instance. `ItemStack` implements `ItemInstance`, so its effective limit is based on the component attached to the stack.
- `net/minecraft/world/inventory/Slot.java`, `getMaxStackSize()` and `getMaxStackSize(ItemStack)`: combines container and item limits. `safeInsert` also calculates remaining slot capacity.
- `net/minecraft/world/Container.java`, `getMaxStackSize()` and `getMaxStackSize(ItemStack)`: default is  container capacity and the item-specific method returns the lesser of container and item limits.
- `net/minecraft/world/inventory/AbstractContainerMenu.java`, `moveItemStackTo`: merging and filling passes use slot max size; `doClick` and `tryItemClickBehaviour` also use slot and carried-stack maxima. `quickMoveStack` is abstract and implemented by concrete menus (for example `ChestMenu`, `InventoryMenu`, `HopperMenu`, `DispenserMenu`, furnace and crafting menus); those implementations route transfers through `moveItemStackTo`.
- `net/minecraft/world/level/block/entity/HopperBlockEntity.java`, `inventoryFull`, `isFullContainer`, `tryMoveInItem`, and `addItem`: compares item count to item max and computes available space from the item max when transferring. Entity pickup enters through `addItem(Container, ItemEntity)`.
- `net/minecraft/world/level/block/DropperBlock.java`, `dispenseFrom`: obtains the target container, and either calls the selected dispense behavior or moves `itemStack.copyWithCount(1)` through `HopperBlockEntity.addItem`. `DropperBlockEntity` itself contains no transfer/count logic.
- `net/minecraft/world/entity/item/ItemEntity.java`, `mergeWithNeighbours`: searches entities in its bounding box inflated by `(0.5, 0, 0.5)`. `isMergable`, `areMergable`, and static `merge(..., maxCount)` apply item maxima; the entity merge helper passes literal `64`. `getOwner` exposes the thrower entity used to protect owner-specific pickup behavior. These are distinct caps from the configured merge behavior requested for Unstacked.

## Client display and tooltip

- `net/minecraft/client/gui/GuiGraphicsExtractor.java`, `itemDecorations` calls `itemCount`; `itemCount` uses the raw count unless explicit count text is supplied. This is the slot-count rendering hook in 26.2 (the older `GuiGraphics` name is not present in these sources).
- `net/minecraft/world/item/ItemStack.java`, `getTooltipLines` builds tooltip text. Client tooltip presentation is requested by `Screen` and `CreativeModeInventoryScreen` using that method. A client injection can append an exact-count line there.

## Notes for mixin design

The 1–99 persistent bounds are two separate sites: the `MAX_STACK_SIZE` data component and `ItemStack.MAP_CODEC` count field. The ordinary item-stack stream codec serializes counts as VarInts without a 99 check, while strict validation reuses the bounded persistent codec. `ItemStack.limitSize` also explicitly clamps a stack to a passed-in maximum. The vanilla entity merge uses a 0.5-block horizontal search radius and literal 64 merge cap. The container/menu/hopper paths are distributed across the methods above; changing only `ItemStack.getMaxStackSize` will not bypass the explicit codec and literal merge caps.

Source jar offsets can change when the Minecraft version changes; the class and method names above refer only to 26.2.


# Minecraft 26.3 stack-count internals

Inspected Loom's generated 26.3 mapped sources on 2026-12-08. Source archives:
- Common: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-common-7a85c54fc6/26.3/minecraft-common-7a85c54fc6-26.3-sources.jar`
- Client-only: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-clientOnly-7a85c54fc6/26.3/minecraft-clientOnly-7a85c54fc6-26.3-sources.jar`

The stack-count implementation points inspected for 26.2 remain present with the same relevant behavior in 26.3:
- `DataComponents.MAX_STACK_SIZE` still uses persistent `ExtraCodecs.intRange(1, 99)` and network `ByteBufCodecs.VAR_INT`. The compiled 26.3 bytecode confirms the component builder is `DataComponents.lambda$static$1`, so the existing `MaxStackComponentCodecMixin` target remains correct.
- `ItemStack.MAP_CODEC` still encodes `count` using `ExtraCodecs.optionalAlwaysPresentFieldOf(ExtraCodecs.intRange(1, 99), "count", 1)`. Compiled bytecode confirms the builder method remains `ItemStack.lambda$static$1`, so `ItemStackCodecMixin` remains correctly targeted.
- `ItemStack.createOptionalStreamCodec` still reads/writes counts with VarInts; `validateStrict` still checks against `getMaxStackSize()`.
- `Item.DEFAULT_MAX_STACK_SIZE` and `ABSOLUTE_MAX_STACK_SIZE` remain 64 and 99. `ItemInstance.getMaxStackSize`, `Container.getMaxStackSize`, `Slot.getMaxStackSize`, `AbstractContainerMenu.moveItemStackTo`, and hopper transfer methods remain present.
- `ItemEntity.mergeWithNeighbours`, `isMergable`, `areMergable`, and `merge(..., maxCount)` remain present. Vanilla's search box still inflates by `(0.5, 0, 0.5)`, and the entity merge helper still supplies literal `64`.
- Client slot count rendering remains `GuiGraphicsExtractor.itemCount(Font, ItemStack, int, int, String)`, called by `itemDecorations`. The existing client mixin target remains correct.
- `GiveCommand.giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)`, `Containers.dropItemStack`, and `ItemStack.getTooltipLines` remain present with the expected signatures.

## 26.3 API change applied

Minecraft 26.3 adds a required `Prediction` parameter to `LivingEntity.drop(ItemStack, boolean, Prediction)` and the `ServerPlayer` override. The two server-command drop calls in `GiveCommandMixin` now pass `Prediction.SERVER_ONLY`. This matches vanilla server-originated drop paths (for example advancement rewards and inventory/menu handling); client-predicted player actions use `Prediction.PREDICTED`.

The 26.3 full Gradle build, including Java compilation, client compilation, and the JUnit test task, passed after this change. No 26.3 in-game/manual gameplay test has been performed yet.


# Minecraft 26.4 stack-count and command internals

Inspected Loom's generated 26.4 mapped sources on 2026-12-08. Source archives:
- Common: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-common-11758013b2/26.4/minecraft-common-11758013b2-26.4-sources.jar`
- Client-only: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-clientOnly-11758013b2/26.4/minecraft-clientOnly-11758013b2-26.4-sources.jar`

## Stack-size internals

The relevant 26.3 structures remain present in 26.4:
- `DataComponents.MAX_STACK_SIZE` remains persistent `ExtraCodecs.intRange(1, 99)` and network-synchronized with `ByteBufCodecs.VAR_INT`. Compiled bytecode confirms `DataComponents.lambda$static$1` still builds this component, so `MaxStackComponentCodecMixin` remains correctly targeted.
- `ItemStack.MAP_CODEC` still bounds the `count` field with `ExtraCodecs.intRange(1, 99)`. Compiled bytecode confirms the map-codec builder remains `ItemStack.lambda$static$1`, so `ItemStackCodecMixin` remains correctly targeted. `validateStrict` still rejects counts above `getMaxStackSize()`; the source's conditional structure changed but its check did not.
- `Item.DEFAULT_MAX_STACK_SIZE` / `ABSOLUTE_MAX_STACK_SIZE` remain 64 / 99. `ItemInstance.getMaxStackSize`, `Container.getMaxStackSize`, `Slot.getMaxStackSize`, `AbstractContainerMenu.moveItemStackTo`, and hopper transfer paths remain present.
- `ItemEntity.mergeWithNeighbours`, `isMergable`, `areMergable`, and `merge(..., maxCount)` remain present. The vanilla search box still inflates by `(0.5, 0, 0.5)`; the entity merge helper still passes literal `64`.
- Client count rendering remains `GuiGraphicsExtractor.itemCount(Font, ItemStack, int, int, String)`, called by `itemDecorations`. The existing client mixin descriptor remains valid; only the source parameter name changed to `overrideItemCount`.
- `ItemStack.getTooltipLines`, `Containers.dropItemStack`, and `GiveCommand.giveItem(CommandSourceStack, ItemInput, Collection<ServerPlayer>, int)` remain present. Vanilla's 26.4 give implementation now creates dropped entities through `createItemStackToDrop`; Unstacked still intercepts `giveItem` at HEAD and supplies its own implementation.

## 26.4 command API changes applied

Minecraft 26.4 command arguments must be serializable Minecraft argument types rather than raw Brigadier argument types. Unstacked now uses `net.minecraft.commands.arguments.StringArgument.word()` and `StringArgument.getString()` instead of `StringArgumentType`.

Command requirements now use serializable `PermissionProviderCheck` instances. Unstacked uses `Commands.hasPermission(new PermissionCheck.Require(COMMAND_PERMISSION))` with the mod-specific `unstacked:commands` permission atom.

The prior behavior allowing Unstacked commands in singleplayer even when cheats are disabled is preserved by `CommandSourceStackMixin`. Its `permissions()` hook grants only the Unstacked-specific permission when the source has no server (command-tree construction), is on an integrated server, or already has gamemaster permission. It does not elevate other vanilla command permissions. The 26.4 `IntegratedServer.getProfilePermissions` source confirms the singleplayer owner only receives vanilla owner permission when commands are enabled, which is why a mod-specific permission is needed to preserve the previous Unstacked behavior.

The 26.3 `Prediction.SERVER_ONLY` drop adaptation remains valid in 26.4. The full 26.4 Gradle build, including common/client compilation and JUnit tests, passed after the command API changes. No 26.4 in-game/manual gameplay test has been performed yet.
