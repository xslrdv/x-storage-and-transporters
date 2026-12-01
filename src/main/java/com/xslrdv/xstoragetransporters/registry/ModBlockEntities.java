package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.block.entity.EnergyContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.FluidTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemTransporterBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, XStorageTransporters.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemContainerBlockEntity>> ITEM_CONTAINER =
        BLOCK_ENTITIES.register("item_container",
            () -> new BlockEntityType<>(ItemContainerBlockEntity::new, ModBlocks.ITEM_CONTAINER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemClusterBlockEntity>> ITEM_CLUSTER =
        BLOCK_ENTITIES.register("item_cluster",
            () -> new BlockEntityType<>(ItemClusterBlockEntity::new, ModBlocks.ITEM_CLUSTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemTransporterBlockEntity>> ITEM_TRANSPORTER =
        BLOCK_ENTITIES.register("item_transporter",
            () -> new BlockEntityType<>(ItemTransporterBlockEntity::new, ModBlocks.ITEM_TRANSPORTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidContainerBlockEntity>> FLUID_CONTAINER =
        BLOCK_ENTITIES.register("fluid_container",
            () -> new BlockEntityType<>(FluidContainerBlockEntity::new, ModBlocks.FLUID_CONTAINER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTransporterBlockEntity>> FLUID_TRANSPORTER =
        BLOCK_ENTITIES.register("fluid_transporter",
            () -> new BlockEntityType<>(FluidTransporterBlockEntity::new, ModBlocks.FLUID_TRANSPORTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyContainerBlockEntity>> ENERGY_CONTAINER =
        BLOCK_ENTITIES.register("energy_container",
            () -> new BlockEntityType<>(EnergyContainerBlockEntity::new, ModBlocks.ENERGY_CONTAINER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyTransporterBlockEntity>> ENERGY_TRANSPORTER =
        BLOCK_ENTITIES.register("energy_transporter",
            () -> new BlockEntityType<>(EnergyTransporterBlockEntity::new, ModBlocks.ENERGY_TRANSPORTER.get()));

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
        XStorageTransporters.registerAliases(BuiltInRegistries.BLOCK_ENTITY_TYPE, BLOCK_ENTITIES);
    }
}
