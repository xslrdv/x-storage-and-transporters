package com.xslrdv.xstoragetransporters.menu;

import com.xslrdv.xstoragetransporters.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xstoragetransporters.registry.ModBlocks;
import com.xslrdv.xstoragetransporters.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ItemClusterMenu extends AbstractContainerMenu {
    private static final int ITEM_SLOTS = 1;
    private final Container container;
    private final ContainerLevelAccess levelAccess;
    private final ItemClusterBlockEntity blockEntity;

    // Client constructor
    public ItemClusterMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, playerInventory.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    // Server constructor
    public ItemClusterMenu(int containerId, Inventory playerInventory, BlockEntity entity) {
        super(ModMenus.ITEM_CLUSTER.get(), containerId);
        this.blockEntity = entity instanceof ItemClusterBlockEntity clusterBE ? clusterBE : null;
        this.container = this.blockEntity != null ? this.blockEntity.getInventory() : new SimpleContainer(ITEM_SLOTS);
        this.levelAccess = entity != null && entity.getLevel() != null
                ? ContainerLevelAccess.create(entity.getLevel(), entity.getBlockPos())
                : ContainerLevelAccess.NULL;

        checkContainerSize(this.container, ITEM_SLOTS);
        this.container.startOpen(playerInventory.player);

        this.addSlot(new Slot(this.container, 0, 80, 35) {
            @Override
            public int getMaxStackSize() {
                return ItemClusterBlockEntity.MAX_STACK_SIZE;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                // Not stackable items set 1, other container.MAX_STACK_SIZE
                return stack.isStackable() ? ItemClusterBlockEntity.MAX_STACK_SIZE : 1;
            }
        });

        // Player main inventory
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Player hotbar
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlot(new net.minecraft.world.inventory.DataSlot() {
            @Override
            public int get() {
                return container.getItem(0).getCount();
            }

            @Override
            public void set(int value) {
                ItemStack stack = container.getItem(0);
                if (!stack.isEmpty() && value > 0) {
                    stack.setCount(value);
                }
            }
        });
    }

    public ItemClusterBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copiedStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            copiedStack = slotStack.copy();

            if (index < ITEM_SLOTS) {
                if (!this.moveItemStackTo(slotStack, ITEM_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 0, ITEM_SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == copiedStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }

        return copiedStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.ITEM_CLUSTER.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        // Disallow double click for take all, because its cheating bug in cursor
        return slot.container != this.container && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            // 0 - left, give 1 item stack (default 64) to player inventory 
            return this.extractToPlayer(player, true);
        } else if (id == 1) {
            // 1 - right, give 1 item only to player inventory
            return this.extractToPlayer(player, false);
        }
        return super.clickMenuButton(player, id);
    }

    private boolean extractToPlayer(Player player, boolean fullStack) {
        Slot containerSlot = this.slots.get(0);
        if (!containerSlot.hasItem()) {
            return false;
        }

        ItemStack stored = containerSlot.getItem();
        int extractAmount = fullStack ? Math.min(stored.getCount(), stored.getMaxStackSize()) : 1;
        ItemStack toGive = stored.copyWithCount(extractAmount);

        // Try put item to player inventory slots
        this.moveItemStackTo(toGive, ITEM_SLOTS, this.slots.size(), true);

        int actuallyMoved = extractAmount - toGive.getCount();
        if (actuallyMoved > 0) {
            stored.shrink(actuallyMoved);
            if (stored.isEmpty()) {
                containerSlot.setByPlayer(ItemStack.EMPTY);
            } else {
                containerSlot.setChanged();
            }
            this.broadcastChanges();
            return true;
        }

        return false;
    }
}
