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
