package com.xslrdv.xstoragetransporters.client.screen;

import com.xslrdv.xstoragetransporters.XStorageTransporters;
import com.xslrdv.xstoragetransporters.menu.ItemClusterMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class ItemClusterScreen extends AbstractContainerScreen<ItemClusterMenu> {
    private static final Identifier TEXTURE = XStorageTransporters.id("textures/gui/item_cluster.png");

    private Button takeStackButton;

    public ItemClusterScreen(ItemClusterMenu menu, Inventory playerInventory, Component title) {
        // 176x166 - default windows size, how in vanilla furnance/blast
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        //this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2; // centering container name

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // Left button, take item stack
        this.takeStackButton = this.addRenderableWidget(
            Button.builder(Component.literal("64"), btn -> this.sendButtonClick(btn, 0))
                .bounds(x + 44, y + 35, 24, 20)
                .tooltip(Tooltip.create(Component.translatable("gui.xstoragetransporters.item_cluster.take_stack")))
                .build()
        );

        // Right button, take 1 item only
        this.addRenderableWidget(
            Button.builder(Component.literal("1"), btn -> this.sendButtonClick(btn, 1))
                .bounds(x + 107, y + 35, 22, 20)
                .tooltip(Tooltip.create(Component.translatable("gui.xstoragetransporters.item_cluster.take_one")))
                .build()
        );
    }

    private void sendButtonClick(Button btn, int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }

        btn.setFocused(false);
        this.setFocused(null);
    }

    @Override
    public void setFocused(@org.jetbrains.annotations.Nullable net.minecraft.client.gui.components.events.GuiEventListener listener) {
        // Prevent buttons from retaining focus after a click (so that a white border doesn't remain)
        if (listener instanceof Button) {
            super.setFocused(null);
            return;
        }
        super.setFocused(listener);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Refresh number of items, what max items in stack, in slot
        ItemStack stored = this.menu.getSlot(0).getItem();
        int maxStack = stored.isEmpty() ? 64 : stored.getMaxStackSize();
        this.takeStackButton.setMessage(Component.literal(String.valueOf(maxStack)));

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        this.extractTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }
}
