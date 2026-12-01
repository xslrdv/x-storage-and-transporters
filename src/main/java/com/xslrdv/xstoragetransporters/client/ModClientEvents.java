package com.xslrdv.xstoragetransporters.client;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.block.entity.EnergyContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.FluidTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemContainerBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.client.model.StoredFluidProperty;
import com.xslrdv.xstoragetransporters.client.renderer.FluidContainerItemRenderer;
import com.xslrdv.xstoragetransporters.client.renderer.FluidContainerRenderer;
import com.xslrdv.xstoragetransporters.client.renderer.ItemClusterBlockEntityRenderer;
import com.xslrdv.xstoragetransporters.client.screen.EnergyContainerScreen;
import com.xslrdv.xstoragetransporters.client.screen.FluidContainerScreen;
import com.xslrdv.xstoragetransporters.client.screen.ItemClusterScreen;
import com.xslrdv.xstoragetransporters.client.screen.ItemContainerScreen;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import com.xslrdv.xstoragetransporters.registry.ModBlocks;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import com.xslrdv.xstoragetransporters.registry.ModMenus;
import com.xslrdv.xstoragetransporters.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

@EventBusSubscriber(modid = XStorageTransporters.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ITEM_CONTAINER.get(), ItemContainerScreen::new);
        event.register(ModMenus.ITEM_CLUSTER.get(), ItemClusterScreen::new);
        event.register(ModMenus.FLUID_CONTAINER.get(), FluidContainerScreen::new);
        event.register(ModMenus.ENERGY_CONTAINER.get(), EnergyContainerScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ITEM_CLUSTER.get(), ItemClusterBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_CONTAINER.get(), FluidContainerRenderer::new);
    }

    @SubscribeEvent
    public static void registerSelectProperties(RegisterSelectItemModelPropertyEvent event) {
        event.register(
                Identifier.fromNamespaceAndPath(XStorageTransporters.MODID, "stored_fluid"),
                StoredFluidProperty.TYPE
        );
    }

    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(
                Identifier.fromNamespaceAndPath(XStorageTransporters.MODID, "fluid_container_fluid"),
                FluidContainerItemRenderer.Unbaked.MAP_CODEC
        );
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModBlocks.ITEM_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable("tooltip.xstoragetransporters.item_container", ItemContainerBlockEntity.CONTAINER_SIZE)
                    .withStyle(ChatFormatting.GRAY)
            );
        }

        if (event.getItemStack().is(ModBlocks.ITEM_CLUSTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.item_cluster",
                    AmountFormatter.format(ItemClusterBlockEntity.MAX_STACK_SIZE)
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (event.getItemStack().is(ModBlocks.ITEM_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.item_transporter",
                    ItemTransporterBlockEntity.MAX_EXTRACT_AMOUNT
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (event.getItemStack().is(ModBlocks.FLUID_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.fluid_container",
                    AmountFormatter.format(FluidContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );

            SimpleFluidContent content = event.getItemStack().get(ModDataComponents.STORED_FLUID.get());
            if (content != null && !content.isEmpty()) {
                FluidStack fluid = content.copy();
                event.getToolTip().add(
                    Component.translatable(
                        "tooltip.xstoragetransporters.fluid_container.stored",
                        fluid.getHoverName(),
                        AmountFormatter.format(fluid.getAmount()),
                        AmountFormatter.format(FluidContainerBlockEntity.CAPACITY)
                    ).withStyle(ChatFormatting.AQUA)
                );
            }
        }

        if (event.getItemStack().is(ModBlocks.FLUID_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.fluid_transporter",
                    AmountFormatter.format(FluidTransporterBlockEntity.MAX_EXTRACT_AMOUNT)
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (event.getItemStack().is(ModBlocks.ENERGY_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.energy_container",
                    AmountFormatter.format(EnergyContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );

            Integer stored = event.getItemStack().get(ModDataComponents.STORED_ENERGY.get());
            if (stored != null && stored > 0) {
                event.getToolTip().add(
                    Component.translatable(
                        "tooltip.xstoragetransporters.energy_container.stored",
                        AmountFormatter.format(stored),
                        AmountFormatter.format(EnergyContainerBlockEntity.CAPACITY)
                    ).withStyle(ChatFormatting.GREEN)
                );
            }
        }

        if (event.getItemStack().is(ModBlocks.ENERGY_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    "tooltip.xstoragetransporters.energy_transporter",
                    AmountFormatter.format(EnergyTransporterBlockEntity.MAX_EXTRACT_AMOUNT)
                ).withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
