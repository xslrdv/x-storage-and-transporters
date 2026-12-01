package com.xslrdv.xstoragetransporters.client.screen;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.menu.EnergyContainerMenu;
import com.xslrdv.xstoragetransporters.util.AmountFormatter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class EnergyContainerScreen extends AbstractContainerScreen<EnergyContainerMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XStorageTransporters.MODID, "textures/gui/energy_container.png");

    private static final int GAUGE_X = 72;
    private static final int GAUGE_Y = 21;
    private static final int GAUGE_WIDTH = 32;
    private static final int GAUGE_HEIGHT = 43;

    private static final int ENERGY_TEX_U = 177;
    private static final int ENERGY_TEX_V = 1;

    public EnergyContainerScreen(EnergyContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        extractEnergyGauge(guiGraphics, x + GAUGE_X, y + GAUGE_Y);
    }

    private void extractEnergyGauge(GuiGraphicsExtractor guiGraphics, int x, int y) {
        int amount = this.menu.getEnergyAmount();
        int capacity = this.menu.getEnergyCapacity();

        if (amount <= 0 || capacity <= 0) {
            return;
        }

        int filledHeight = (int) Math.ceil((double) amount / capacity * GAUGE_HEIGHT);
        filledHeight = Math.min(filledHeight, GAUGE_HEIGHT);
        if (filledHeight <= 0) {
            return;
        }

        int yOffset = GAUGE_HEIGHT - filledHeight;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                x, y + yOffset,
                ENERGY_TEX_U, ENERGY_TEX_V + yOffset,
                GAUGE_WIDTH, filledHeight,
                256, 256
        );
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);

        if (this.isHovering(GAUGE_X, GAUGE_Y, GAUGE_WIDTH, GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getEnergyAmount();
            int capacity = this.menu.getEnergyCapacity();

            List<Component> tooltip = List.of(
                    Component.translatable("gui.xstoragetransporters.energy_container.energy"),
                    Component.literal(AmountFormatter.formatEnergy(amount, capacity))
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }
}
