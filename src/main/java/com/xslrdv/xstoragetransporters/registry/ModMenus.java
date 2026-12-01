package com.xslrdv.xstoragetransporters.registry;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.menu.EnergyContainerMenu;
import com.xslrdv.xstoragetransporters.menu.FluidContainerMenu;
import com.xslrdv.xstoragetransporters.menu.ItemClusterMenu;
import com.xslrdv.xstoragetransporters.menu.ItemContainerMenu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, XStorageTransporters.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ItemContainerMenu>> ITEM_CONTAINER =
        MENUS.register("item_container", () -> IMenuTypeExtension.create(ItemContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ItemClusterMenu>> ITEM_CLUSTER =
        MENUS.register("item_cluster", () -> IMenuTypeExtension.create(ItemClusterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidContainerMenu>> FLUID_CONTAINER =
        MENUS.register("fluid_container", () -> IMenuTypeExtension.create(FluidContainerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyContainerMenu>> ENERGY_CONTAINER =
        MENUS.register("energy_container", () -> IMenuTypeExtension.create(EnergyContainerMenu::new));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
        XStorageTransporters.registerAliases(BuiltInRegistries.MENU, MENUS);
    }
}
