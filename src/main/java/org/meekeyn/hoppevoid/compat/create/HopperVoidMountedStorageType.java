package org.meekeyn.hoppevoid.compat.create;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;
import org.meekeyn.hoppevoid.block.entity.LinkedBarrelBlockEntity;

import javax.annotation.Nullable;

public class HopperVoidMountedStorageType extends MountedItemStorageType<HopperVoidMountedStorage> {
    public HopperVoidMountedStorageType() {
        super(HopperVoidMountedStorage.CODEC);
    }

    @Override
    @Nullable
    public HopperVoidMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }

        if (be instanceof EnderHopperBlockEntity enderHopper) {
            return HopperVoidMountedStorage.fromEnderHopper(enderHopper, serverLevel);
        }
        if (be instanceof LinkedBarrelBlockEntity linkedBarrel) {
            return HopperVoidMountedStorage.fromLinkedBarrel(linkedBarrel, serverLevel);
        }
        return null;
    }
}
