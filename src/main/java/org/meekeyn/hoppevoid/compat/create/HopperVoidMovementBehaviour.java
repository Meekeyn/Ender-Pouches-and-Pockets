package org.meekeyn.hoppevoid.compat.create;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.core.BlockPos;

public class HopperVoidMovementBehaviour implements MovementBehaviour {
    static final HopperVoidMovementBehaviour INSTANCE = new HopperVoidMovementBehaviour();

    private HopperVoidMovementBehaviour() {
    }

    @Override
    public void startMoving(MovementContext context) {
        context.temporaryData = null;
    }

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        updateMountedStorageContext(context);
    }

    @Override
    public void tick(MovementContext context) {
        HopperVoidMountedStorage hopperVoidStorage = getMountedStorage(context);
        if (hopperVoidStorage != null) {
            updateMountedStorageContext(context);
            hopperVoidStorage.tickMounted(context);
        }
    }

    private static void updateMountedStorageContext(MovementContext context) {
        HopperVoidMountedStorage hopperVoidStorage = getMountedStorage(context);
        if (hopperVoidStorage == null || context.position == null) {
            return;
        }

        if (context.blockEntityData != null) {
            context.blockEntityData.remove("Items");
        }
        hopperVoidStorage.bindMovingContext(context.world, BlockPos.containing(context.position), context.contraption.entity);
    }

    private static HopperVoidMountedStorage getMountedStorage(MovementContext context) {
        if (context.temporaryData instanceof HopperVoidMountedStorage hopperVoidStorage) {
            return hopperVoidStorage;
        }

        if (context.localPos == null) {
            return null;
        }

        MountedItemStorage storage = context.contraption.getStorage().getAllItemStorages().get(context.localPos);
        if (!(storage instanceof HopperVoidMountedStorage hopperVoidStorage)) {
            return null;
        }

        context.temporaryData = hopperVoidStorage;
        return hopperVoidStorage;
    }
}
