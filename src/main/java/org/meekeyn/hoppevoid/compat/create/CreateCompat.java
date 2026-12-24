package org.meekeyn.hoppevoid.compat.create;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registry.CreateRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.EnderLogisticsNetwork;
import org.meekeyn.hoppevoid.block.ModBlocks;

public final class CreateCompat {
    private static final DeferredRegister<MountedItemStorageType<?>> MOUNTED_ITEM_STORAGE_TYPES =
            DeferredRegister.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, EnderLogisticsNetwork.MODID);

    static final DeferredHolder<MountedItemStorageType<?>, HopperVoidMountedStorageType> HOPPER_VOID_STORAGE_TYPE =
            MOUNTED_ITEM_STORAGE_TYPES.register("channel_storage", HopperVoidMountedStorageType::new);

    private CreateCompat() {
    }

    public static void register(IEventBus modEventBus) {
        MOUNTED_ITEM_STORAGE_TYPES.register(modEventBus);
        modEventBus.addListener(CreateCompat::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            HopperVoidMountedStorageType storageType = HOPPER_VOID_STORAGE_TYPE.get();
            MountedItemStorageType.REGISTRY.register(ModBlocks.ENDER_HOPPER.get(), storageType);
            MountedItemStorageType.REGISTRY.register(ModBlocks.LINKED_BARREL.get(), storageType);

            MovementBehaviour.REGISTRY.register(ModBlocks.ENDER_HOPPER.get(), HopperVoidMovementBehaviour.INSTANCE);
            MovementBehaviour.REGISTRY.register(ModBlocks.LINKED_BARREL.get(), HopperVoidMovementBehaviour.INSTANCE);
        });
    }
}
