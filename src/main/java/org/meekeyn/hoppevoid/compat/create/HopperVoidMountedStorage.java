package org.meekeyn.hoppevoid.compat.create;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;
import org.meekeyn.hoppevoid.block.entity.LinkedBarrelBlockEntity;
import org.meekeyn.hoppevoid.network.ContainerChannelIdPacket;
import org.meekeyn.hoppevoid.network.ModNetwork;
import org.meekeyn.hoppevoid.storage.ChannelContainer;
import org.meekeyn.hoppevoid.storage.ModStorage;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HopperVoidMountedStorage extends MountedItemStorage {
    static final String KIND_ENDER_HOPPER = "ender_hopper";
    static final String KIND_LINKED_BARREL = "linked_barrel";
    private static final Set<String> CLAIMED_CHANNELS = new HashSet<>();
    private static final Map<String, SharedMountedChannel> SHARED_CHANNELS = new HashMap<>();

    private static final int SLOT_COUNT = 9;

    private static final Codec<ItemStackHandler> ITEMS_CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(
            list -> {
                ItemStackHandler handler = new ItemStackHandler(SLOT_COUNT);
                for (int slot = 0; slot < Math.min(SLOT_COUNT, list.size()); slot++) {
                    handler.setStackInSlot(slot, list.get(slot));
                }
                return handler;
            },
            handler -> {
                List<ItemStack> list = new ArrayList<>(handler.getSlots());
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    list.add(handler.getStackInSlot(slot));
                }
                return list;
            });

    public static final MapCodec<HopperVoidMountedStorage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("kind").forGetter(storage -> storage.kind),
            Codec.STRING.optionalFieldOf("channel_id", "").forGetter(storage -> storage.channelId == null ? "" : storage.channelId),
            Codec.INT.optionalFieldOf("custom_cooldown", -1).forGetter(storage -> storage.customCooldown),
            Codec.BOOL.optionalFieldOf("owns_channel_contents", false).forGetter(storage -> storage.ownsChannelContents),
            ITEMS_CODEC.fieldOf("items").forGetter(storage -> storage.items)
    ).apply(instance, HopperVoidMountedStorage::new));

    private final String kind;
    @Nullable
    private final String channelId;
    private final int customCooldown;
    private final boolean ownsChannelContents;
    private final net.neoforged.neoforge.items.ItemStackHandler items;

    @Nullable
    private transient Level currentLevel;
    @Nullable
    private transient ServerLevel mountedLevel;
    @Nullable
    private transient BlockPos currentWorldPos;
    @Nullable
    private transient Object contraptionEntity;
    private transient int movingCooldown;

    HopperVoidMountedStorage(String kind, String channelId, int customCooldown, boolean ownsChannelContents, net.neoforged.neoforge.items.ItemStackHandler items) {
        super(CreateCompat.HOPPER_VOID_STORAGE_TYPE.get());
        this.kind = kind;
        this.channelId = channelId.isEmpty() ? null : channelId;
        this.customCooldown = customCooldown;
        this.ownsChannelContents = ownsChannelContents;
        this.items = claimSharedItems(this.channelId, items);
        this.movingCooldown = Math.max(0, customCooldown);
    }

    static HopperVoidMountedStorage fromEnderHopper(EnderHopperBlockEntity blockEntity, ServerLevel level) {
        String channelId = blockEntity.getChannelId();
        return fromChannel(KIND_ENDER_HOPPER, channelId, readCustomCooldown(blockEntity), level);
    }

    static HopperVoidMountedStorage fromLinkedBarrel(LinkedBarrelBlockEntity blockEntity, ServerLevel level) {
        return fromChannel(KIND_LINKED_BARREL, blockEntity.getChannelId(), -1, level);
    }

    private static HopperVoidMountedStorage fromChannel(String kind, @Nullable String channelId, int customCooldown, ServerLevel level) {
        net.neoforged.neoforge.items.ItemStackHandler itemHandler = new net.neoforged.neoforge.items.ItemStackHandler(9);
        boolean ownsChannelContents = channelId != null && !channelId.isEmpty() && CLAIMED_CHANNELS.add(channelId);
        if (ownsChannelContents) {
            ChannelContainer channel = ModStorage.getOrCreateChannelStorage(level, channelId);
            for (int slot = 0; slot < Math.min(itemHandler.getSlots(), channel.getContainerSize()); slot++) {
                itemHandler.setStackInSlot(slot, channel.getItem(slot).copy());
            }
            channel.clearContent();
            channel.setChanged();
        }
        HopperVoidMountedStorage storage = new HopperVoidMountedStorage(kind, channelId == null ? "" : channelId, customCooldown, ownsChannelContents, itemHandler);
        storage.mountedLevel = level;
        storage.syncItemsToLiveChannel();
        return storage;
    }

    private static net.neoforged.neoforge.items.ItemStackHandler claimSharedItems(@Nullable String channelId, net.neoforged.neoforge.items.ItemStackHandler items) {
        if (channelId == null || channelId.isEmpty()) {
            return items;
        }

        SharedMountedChannel shared = SHARED_CHANNELS.get(channelId);
        if (shared == null) {
            shared = new SharedMountedChannel(items);
            SHARED_CHANNELS.put(channelId, shared);
        }
        shared.references++;
        return shared.items;
    }

    void bindMovingContext(Level level, BlockPos worldPos, @Nullable Object entity) {
        this.currentLevel = level;
        if (level instanceof ServerLevel serverLevel) {
            this.mountedLevel = serverLevel;
        }
        this.currentWorldPos = worldPos.immutable();
        this.contraptionEntity = entity;
    }

    void tickMounted(MovementContext context) {
        if (!KIND_ENDER_HOPPER.equals(kind) || context.world == null || context.world.isClientSide) {
            return;
        }

        if (movingCooldown > 0) {
            movingCooldown--;
            syncItemsFromLiveChannel();
            return;
        }

        if (context.state.hasProperty(HopperBlock.ENABLED) && !context.state.getValue(HopperBlock.ENABLED)) {
            return;
        }

        syncItemsFromLiveChannel();
        movingCooldown = 0;
        if (tryMoveItems(context)) {
            movingCooldown = 2;
        }
        syncItemsToLiveChannel();
    }

    @Nullable
    Level getCurrentLevel() {
        return currentLevel;
    }

    @Nullable
    BlockPos getCurrentWorldPos() {
        return currentWorldPos;
    }

    @Nullable
    Object getContraptionEntity() {
        return contraptionEntity;
    }

    @Override
    public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureTemplate.StructureBlockInfo info) {
        String shortId = EnderPouchItem.getShortChannelId(channelId);
        if (!shortId.isEmpty()) {
            ModNetwork.sendToPlayer(player, new ContainerChannelIdPacket(shortId, false, 5));
        }
        return super.handleInteraction(player, contraption, info);
    }

    @Override
    protected Component getMenuName(StructureTemplate.StructureBlockInfo info, Contraption contraption) {
        return info.state().getBlock().getName();
    }

    @Override
    public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel) || channelId == null || channelId.isEmpty()) {
            return;
        }

        if (ownsChannelContents) {
            restoreChannel(serverLevel);
            CLAIMED_CHANNELS.remove(channelId);
        }

        boolean restored = false;
        if (KIND_ENDER_HOPPER.equals(kind) && be instanceof EnderHopperBlockEntity enderHopper) {
            enderHopper.setChannelId(channelId);
            if (customCooldown >= 0) {
                enderHopper.setCustomCooldown(customCooldown);
            }
            enderHopper.setChanged();
            restored = true;
        } else if (KIND_LINKED_BARREL.equals(kind) && be instanceof LinkedBarrelBlockEntity linkedBarrel) {
            linkedBarrel.setChannelId(channelId);
            linkedBarrel.setChanged();
            restored = true;
        }

        releaseSharedItems();
    }

    private boolean tryMoveItems(MovementContext context) {
        boolean moved = false;
        if (!isEmpty()) {
            moved = ejectItems(context);
        }
        if (!moved && !inventoryFull()) {
            moved |= suckInItems(context);
        }
        return moved;
    }

    private boolean ejectItems(MovementContext context) {
        Direction facing = context.state.getValue(HopperBlock.FACING);
        BlockPos targetLocalPos = context.localPos.relative(facing);
        MountedItemStorage targetStorage = context.contraption.getStorage().getAllItemStorages().get(targetLocalPos);
        if (targetStorage != null) {
            if (sharesItemsWith(targetStorage)) {
                return false;
            }
            return moveItems(this, targetStorage, 4);
        }

        if (context.world != null && currentWorldPos != null) {
            Container target = HopperBlockEntity.getContainerAt(context.world, currentWorldPos.relative(facing));
            if (target != null) {
                return moveItemsToContainer(target, facing.getOpposite(), 4);
            }
        }
        return false;
    }

    private boolean suckInItems(MovementContext context) {
        BlockPos sourceLocalPos = context.localPos.above();
        MountedItemStorage sourceStorage = context.contraption.getStorage().getAllItemStorages().get(sourceLocalPos);
        if (sourceStorage != null && !sharesItemsWith(sourceStorage)) {
            return moveItems(sourceStorage, this, 1);
        }

        if (context.world != null && currentWorldPos != null) {
            Container source = HopperBlockEntity.getContainerAt(context.world, currentWorldPos.above());
            if (source != null) {
                return moveItemsFromContainer(source, Direction.DOWN, 1);
            }
        }
        return false;
    }

    private boolean inventoryFull() {
        syncItemsFromLiveChannel();
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < Math.min(stack.getMaxStackSize(), items.getSlotLimit(slot))) {
                return false;
            }
        }
        return true;
    }

    private boolean isEmpty() {
        syncItemsFromLiveChannel();
        for (int slot = 0; slot < items.getSlots(); slot++) {
            if (!items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean sharesItemsWith(MountedItemStorage other) {
        return other == this || other instanceof HopperVoidMountedStorage hopperVoidStorage && hopperVoidStorage.items == items;
    }

    private static boolean moveItems(MountedItemStorage source, MountedItemStorage target, int maxAmount) {
        if (source == target || maxAmount <= 0) {
            return false;
        }

        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack available = source.extractItem(sourceSlot, maxAmount, true);
            if (available.isEmpty()) {
                continue;
            }

            ItemStack remainder = insertIntoStorage(target, available, true);
            int moved = available.getCount() - remainder.getCount();
            if (moved <= 0) {
                continue;
            }

            ItemStack extracted = source.extractItem(sourceSlot, moved, false);
            ItemStack actualRemainder = insertIntoStorage(target, extracted, false);
            if (!actualRemainder.isEmpty()) {
                insertIntoStorage(source, actualRemainder, false);
            }
            return true;
        }
        return false;
    }

    private static ItemStack insertIntoStorage(MountedItemStorage target, ItemStack stack, boolean simulate) {
        ItemStack remainder = stack.copy();
        for (int targetSlot = 0; targetSlot < target.getSlots() && !remainder.isEmpty(); targetSlot++) {
            remainder = target.insertItem(targetSlot, remainder, simulate);
        }
        return remainder;
    }

    private boolean moveItemsToContainer(Container target, Direction direction, int maxAmount) {
        for (int sourceSlot = 0; sourceSlot < getSlots(); sourceSlot++) {
            ItemStack available = extractItem(sourceSlot, maxAmount, true);
            if (available.isEmpty()) {
                continue;
            }

            ItemStack remainder = insertIntoContainer(target, available, direction, true);
            int moved = available.getCount() - remainder.getCount();
            if (moved <= 0) {
                continue;
            }

            ItemStack extracted = extractItem(sourceSlot, moved, false);
            ItemStack actualRemainder = insertIntoContainer(target, extracted, direction, false);
            if (!actualRemainder.isEmpty()) {
                insertItem(sourceSlot, actualRemainder, false);
            }
            return true;
        }
        return false;
    }

    private boolean moveItemsFromContainer(Container source, Direction direction, int maxAmount) {
        if (source instanceof WorldlyContainer worldlyContainer) {
            for (int slot : worldlyContainer.getSlotsForFace(direction)) {
                if (moveItemFromContainerSlot(source, slot, direction, maxAmount)) {
                    return true;
                }
            }
            return false;
        }

        for (int slot = 0; slot < source.getContainerSize(); slot++) {
            if (moveItemFromContainerSlot(source, slot, direction, maxAmount)) {
                return true;
            }
        }
        return false;
    }

    private boolean moveItemFromContainerSlot(Container source, int slot, Direction direction, int maxAmount) {
        ItemStack stack = source.getItem(slot);
        if (stack.isEmpty() || source instanceof WorldlyContainer worldlyContainer && !worldlyContainer.canTakeItemThroughFace(slot, stack, direction)) {
            return false;
        }

        ItemStack moving = stack.copyWithCount(Math.min(maxAmount, stack.getCount()));
        ItemStack remainder = insertIntoStorage(this, moving, true);
        int moved = moving.getCount() - remainder.getCount();
        if (moved <= 0) {
            return false;
        }

        ItemStack removed = source.removeItem(slot, moved);
        ItemStack actualRemainder = insertIntoStorage(this, removed, false);
        if (!actualRemainder.isEmpty()) {
            source.setItem(slot, actualRemainder);
        }
        source.setChanged();
        return true;
    }

    private static ItemStack insertIntoContainer(Container target, ItemStack stack, Direction direction, boolean simulate) {
        ItemStack remainder = stack.copy();
        if (target instanceof WorldlyContainer worldlyContainer) {
            for (int slot : worldlyContainer.getSlotsForFace(direction)) {
                remainder = insertIntoContainerSlot(target, slot, remainder, direction, simulate);
                if (remainder.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
            return remainder;
        }

        for (int slot = 0; slot < target.getContainerSize(); slot++) {
            remainder = insertIntoContainerSlot(target, slot, remainder, direction, simulate);
            if (remainder.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return remainder;
    }

    private static ItemStack insertIntoContainerSlot(Container target, int slot, ItemStack stack, Direction direction, boolean simulate) {
        if (stack.isEmpty() || !target.canPlaceItem(slot, stack)
                || target instanceof WorldlyContainer worldlyContainer && !worldlyContainer.canPlaceItemThroughFace(slot, stack, direction)) {
            return stack;
        }

        ItemStack existing = target.getItem(slot);
        int max = Math.min(target.getMaxStackSize(), stack.getMaxStackSize());
        if (existing.isEmpty()) {
            int moved = Math.min(stack.getCount(), max);
            if (!simulate) {
                target.setItem(slot, stack.copyWithCount(moved));
                target.setChanged();
            }
            ItemStack remainder = stack.copy();
            remainder.shrink(moved);
            return remainder;
        }

        if (!canMergeItems(existing, stack)) {
            return stack;
        }

        int moved = Math.min(stack.getCount(), Math.min(max, existing.getMaxStackSize()) - existing.getCount());
        if (moved <= 0) {
            return stack;
        }

        if (!simulate) {
            existing.grow(moved);
            target.setChanged();
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(moved);
        return remainder;
    }

    private static boolean canMergeItems(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem()
                && first.getDamageValue() == second.getDamageValue()
                && first.getCount() <= first.getMaxStackSize()
                && ItemStack.isSameItemSameComponents(first, second);
    }

    private void restoreChannel(ServerLevel level) {
        ChannelContainer channel = ModStorage.getOrCreateChannelStorage(level, channelId);
        channel.clearContent();
        for (int slot = 0; slot < Math.min(items.getSlots(), channel.getContainerSize()); slot++) {
            channel.setItem(slot, items.getStackInSlot(slot).copy());
        }
        channel.setChanged();
    }

    private void syncItemsToLiveChannel() {
        if (mountedLevel == null || channelId == null || channelId.isEmpty()) {
            return;
        }

        restoreChannel(mountedLevel);
    }

    private void syncItemsFromLiveChannel() {
        if (mountedLevel == null || channelId == null || channelId.isEmpty()) {
            return;
        }

        ChannelContainer channel = ModStorage.getOrCreateChannelStorage(mountedLevel, channelId);
        for (int slot = 0; slot < Math.min(items.getSlots(), channel.getContainerSize()); slot++) {
            items.setStackInSlot(slot, channel.getItem(slot).copy());
        }
    }

    private void clearTemporaryItems() {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            items.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    private void releaseSharedItems() {
        if (channelId == null || channelId.isEmpty()) {
            return;
        }

        SharedMountedChannel shared = SHARED_CHANNELS.get(channelId);
        if (shared == null || shared.items != items) {
            return;
        }

        shared.references--;
        if (shared.references <= 0) {
            SHARED_CHANNELS.remove(channelId);
        }
    }

    private static int readCustomCooldown(EnderHopperBlockEntity blockEntity) {
        return blockEntity.getCustomCooldown();
    }

    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        syncItemsFromLiveChannel();
        items.setStackInSlot(slot, stack);
        syncItemsToLiveChannel();
    }

    @Override
    public int getSlots() {
        return items.getSlots();
    }

    @Override
    @NotNull
    public ItemStack getStackInSlot(int slot) {
        syncItemsFromLiveChannel();
        return items.getStackInSlot(slot);
    }

    @Override
    @NotNull
    public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        syncItemsFromLiveChannel();
        ItemStack result = items.insertItem(slot, stack, simulate);
        if (!simulate) {
            syncItemsToLiveChannel();
        }
        return result;
    }

    @Override
    @NotNull
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        syncItemsFromLiveChannel();
        ItemStack result = items.extractItem(slot, amount, simulate);
        if (!simulate) {
            syncItemsToLiveChannel();
        }
        return result;
    }

    @Override
    public int getSlotLimit(int slot) {
        return items.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return items.isItemValid(slot, stack);
    }

    private static class SharedMountedChannel {
        private final net.neoforged.neoforge.items.ItemStackHandler items;
        private int references;

        private SharedMountedChannel(net.neoforged.neoforge.items.ItemStackHandler items) {
            this.items = items;
        }
    }
}
