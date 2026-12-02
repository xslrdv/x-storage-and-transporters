package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.block.entity.EnergyContainerBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;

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

        event.registerItem(
            Capabilities.Fluid.ITEM,
            (stack, access) -> new ItemAccessFluidHandler(
                access,
                ModDataComponents.STORED_FLUID.get(),
                FluidContainerBlockEntity.CAPACITY
            ),
            ModItems.FLUID_CONTAINER.get()
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.ENERGY_CONTAINER.get(),
            (blockEntity, side) -> blockEntity.getEnergyStorage()
        );

        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, access) -> new ItemAccessEnergyHandler(
                access,
                ModDataComponents.STORED_ENERGY.get(),
                EnergyContainerBlockEntity.CAPACITY,
                EnergyContainerBlockEntity.MAX_TRANSFER,
                EnergyContainerBlockEntity.MAX_TRANSFER
            ),
            ModItems.ENERGY_CONTAINER.get()
        );
    }
}
