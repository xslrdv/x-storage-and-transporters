package com.xslrdv.xstoragetransporters.client;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xstoragetransporters.block.entity.ItemContainerBlockEntity;
import com.xslrdv.xstoragetransporters.client.renderer.ItemClusterBlockEntityRenderer;
import com.xslrdv.xstoragetransporters.client.screen.ItemClusterScreen;
import com.xslrdv.xstoragetransporters.client.screen.ItemContainerScreen;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import com.xslrdv.xstoragetransporters.registry.ModBlocks;
import com.xslrdv.xstoragetransporters.registry.ModMenus;

import net.minecraft.ChatFormatting;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.minecraft.network.chat.Component;


@EventBusSubscriber(modid = XStorageTransporters.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ITEM_CONTAINER.get(), ItemContainerScreen::new);
        event.register(ModMenus.ITEM_CLUSTER.get(), ItemClusterScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ITEM_CLUSTER.get(), ItemClusterBlockEntityRenderer::new);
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
                Component.translatable("tooltip.xstoragetransporters.item_cluster", ItemClusterBlockEntity.MAX_STACK_SIZE)
                    .withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
