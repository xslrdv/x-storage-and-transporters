package com.xslrdv.xstoragetransporters.client.screen;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.menu.FluidContainerMenu;
import com.xslrdv.xstoragetransporters.util.AmountFormatter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.List;
import java.util.Optional;

public class FluidContainerScreen extends AbstractContainerScreen<FluidContainerMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XStorageTransporters.MODID, "textures/gui/fluid_container.png");

    private static final int GAUGE_X = 81;
    private static final int GAUGE_Y = 21;
    private static final int GAUGE_WIDTH = 14;
    private static final int GAUGE_HEIGHT = 43;

    private static final int WATER_TEX_U = 177;
    private static final int WATER_TEX_V = 1;

    private static final int LAVA_TEX_U = 192;
    private static final int LAVA_TEX_V = 1;

    public FluidContainerScreen(FluidContainerMenu menu, Inventory playerInventory, Component title) {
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

        extractFluidGauge(guiGraphics, x + GAUGE_X, y + GAUGE_Y);
    }

    private void extractFluidGauge(GuiGraphicsExtractor guiGraphics, int x, int y) {
        Fluid fluid = this.menu.getFluid();
        int amount = this.menu.getFluidAmount();
        int capacity = this.menu.getFluidCapacity();

        if (fluid == Fluids.EMPTY || amount <= 0 || capacity <= 0) {
            return;
        }

        int filledHeight = (int) Math.ceil((double) amount / capacity * GAUGE_HEIGHT);
        filledHeight = Math.min(filledHeight, GAUGE_HEIGHT);
        if (filledHeight <= 0) {
            return;
        }

        int yOffset = GAUGE_HEIGHT - filledHeight;

        boolean isLava = (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA);
        int texU = isLava ? LAVA_TEX_U : WATER_TEX_U;
        int texV = isLava ? LAVA_TEX_V : WATER_TEX_V;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                x, y + yOffset,
                texU, texV + yOffset,
                GAUGE_WIDTH, filledHeight,
                256, 256
        );
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);

        if (this.isHovering(GAUGE_X, GAUGE_Y, GAUGE_WIDTH, GAUGE_HEIGHT, mouseX, mouseY)) {
            Fluid fluid = this.menu.getFluid();
            int amount = this.menu.getFluidAmount();
            int capacity = this.menu.getFluidCapacity();

            Component name = (fluid == Fluids.EMPTY || amount <= 0)
                ? Component.translatable("gui.xstoragetransporters.fluid_container.empty")
                : FluidResource.of(fluid).getHoverName();

            List<Component> tooltip = List.of(
                    name,
                    Component.literal(AmountFormatter.formatFluid(amount, capacity))
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }
}
