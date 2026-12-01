package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.block.EnergyContainerBlock;
import com.xslrdv.xstoragetransporters.block.EnergyTransporterBlock;
import com.xslrdv.xstoragetransporters.block.FluidContainerBlock;
import com.xslrdv.xstoragetransporters.block.FluidTransporterBlock;
import com.xslrdv.xstoragetransporters.block.ItemClusterBlock;
import com.xslrdv.xstoragetransporters.block.ItemContainerBlock;
import com.xslrdv.xstoragetransporters.block.ItemTransporterBlock;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(XStorageTransporters.MODID);

    public static final DeferredBlock<Block> ITEM_CONTAINER = BLOCKS.registerBlock(
            "item_container",
            props -> new ItemContainerBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON))
        );

    public static final DeferredBlock<Block> ITEM_CLUSTER = BLOCKS.registerBlock(
            "item_cluster",
            props -> new ItemClusterBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON))
        );

    public static final DeferredBlock<ItemTransporterBlock> ITEM_TRANSPORTER = BLOCKS.registerBlock(
            "item_transporter",
            props -> new ItemTransporterBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion()) // if block is must be transparent sides, not full fill one cube
        );

    public static final DeferredBlock<Block> FLUID_CONTAINER = BLOCKS.registerBlock(
            "fluid_container",
            props -> new FluidContainerBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<FluidTransporterBlock> FLUID_TRANSPORTER = BLOCKS.registerBlock(
            "fluid_transporter",
            props -> new FluidTransporterBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<EnergyContainerBlock> ENERGY_CONTAINER = BLOCKS.registerBlock(
            "energy_container",
            props -> new EnergyContainerBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion())
        );

    public static final DeferredBlock<EnergyTransporterBlock> ENERGY_TRANSPORTER = BLOCKS.registerBlock(
            "energy_transporter",
            props -> new EnergyTransporterBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion())
        );

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        XStorageTransporters.registerAliases(BuiltInRegistries.BLOCK, BLOCKS);
    }
}
