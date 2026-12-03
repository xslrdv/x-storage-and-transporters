/*
 * X Storage & Transporters - Adds industrial-style storage containers and easy-to-use transporters (pipes) to move items, fluids, and energy across your machines, factories, and tech setups.
 * Copyright (C) 2026 xslrdv
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.xslrdv.xstoragetransporters;

import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import com.xslrdv.xstoragetransporters.registry.ModBlocks;
import com.xslrdv.xstoragetransporters.registry.ModCapabilities;
import com.xslrdv.xstoragetransporters.registry.ModCreativeTabs;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import com.xslrdv.xstoragetransporters.registry.ModItems;
import com.xslrdv.xstoragetransporters.registry.ModMenus;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Registry;

@Mod(XStorageTransporters.MODID)
public class XStorageTransporters {
    public static final String MODID = "xstoragetransporters";
    public static final String LEGACY_MODID = "xstorageandtransporters";

    public XStorageTransporters(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModCapabilities.register(modEventBus);
        ModDataComponents.register(modEventBus);
    }
    
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static Identifier legacyId(String path) {
        return Identifier.fromNamespaceAndPath(LEGACY_MODID, path);
    }

    public static <T> void registerAliases(Registry<T> registry, DeferredRegister<? extends T> deferredRegister) {
        for (DeferredHolder<? extends T, ? extends T> entry : deferredRegister.getEntries()) {
            String path = entry.getId().getPath();
            registry.addAlias(legacyId(path), entry.getId());
        }
    }
}
