package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.XStorageTransporters;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, XStorageTransporters.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> XSTORAGETRANSPORTERS_TAB =
            CREATIVE_MODE_TABS.register("xstoragetransporters_tab", ModCreativeTabs::createMainTab);

    private static CreativeModeTab createMainTab() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.xstoragetransporters"))
                .icon(() -> new ItemStack(ModItems.ITEM_CONTAINER.get()))
                .displayItems((parameters, output) -> {
                    output.accept(ModItems.ITEM_CONTAINER.get());
                    output.accept(ModItems.ITEM_CLUSTER.get());
                    output.accept(ModItems.ITEM_TRANSPORTER.get());
                    output.accept(ModItems.WRENCH.get());

                    output.accept(ModItems.FLUID_CONTAINER.get());
                    output.accept(ModItems.FLUID_TRANSPORTER.get());

                    output.accept(ModItems.ENERGY_CONTAINER.get());
                    output.accept(ModItems.ENERGY_TRANSPORTER.get());
                })
                .build();
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}