package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.item.EnergyContainerBlockItem;
import com.xslrdv.xstoragetransporters.item.WrenchItem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(XStorageTransporters.MODID);
    
    public static final DeferredItem<BlockItem> ITEM_CONTAINER = ITEMS.registerSimpleBlockItem(
            "item_container",
            ModBlocks.ITEM_CONTAINER
        );
    
        public static final DeferredItem<BlockItem> ITEM_CLUSTER = ITEMS.registerSimpleBlockItem(
            "item_cluster",
            ModBlocks.ITEM_CLUSTER
        );

    public static final DeferredItem<BlockItem> ITEM_TRANSPORTER = ITEMS.registerSimpleBlockItem(
            "item_transporter",
            ModBlocks.ITEM_TRANSPORTER
        );

    public static final DeferredItem<WrenchItem> WRENCH = ITEMS.registerItem(
            "wrench",
            WrenchItem::new,
            () -> new Item.Properties().stacksTo(1)
        );

    public static final DeferredItem<BlockItem> FLUID_CONTAINER = ITEMS.registerSimpleBlockItem(
            "fluid_container",
            ModBlocks.FLUID_CONTAINER
        );

    public static final DeferredItem<BlockItem> FLUID_TRANSPORTER = ITEMS.registerSimpleBlockItem(
            "fluid_transporter",
            ModBlocks.FLUID_TRANSPORTER
        );

    public static final DeferredItem<EnergyContainerBlockItem> ENERGY_CONTAINER = ITEMS.registerItem(
            "energy_container",
            props -> new EnergyContainerBlockItem(ModBlocks.ENERGY_CONTAINER.get(), props),
            () -> new Item.Properties().stacksTo(1)
        );

    public static final DeferredItem<BlockItem> ENERGY_TRANSPORTER = ITEMS.registerSimpleBlockItem(
            "energy_transporter",
            ModBlocks.ENERGY_TRANSPORTER
        );

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        XStorageTransporters.registerAliases(BuiltInRegistries.ITEM, ITEMS);
    }
}
