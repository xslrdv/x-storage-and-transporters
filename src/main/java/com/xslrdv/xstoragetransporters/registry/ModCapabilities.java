package com.xslrdv.xstoragetransporters.registry;

import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

public class ModCapabilities {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModCapabilities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.ITEM_CONTAINER.get(),
            (be, side) -> VanillaContainerWrapper.of(be)
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.ITEM_CLUSTER.get(),
            (be, side) -> VanillaContainerWrapper.of(be.getInventory())
        );

        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.FLUID_CONTAINER.get(),
            (be, side) -> (side == null || side == Direction.UP || side == Direction.DOWN)
                ? be.getFluidStorage()
                : null
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.FLUID_CONTAINER.get(),
            (be, side) -> be.getItemCapHandler(side)
        );
    }
}
