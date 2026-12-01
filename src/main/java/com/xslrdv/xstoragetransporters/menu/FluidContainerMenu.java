package com.xslrdv.xstoragetransporters.menu;

import com.xslrdv.xstoragetransporters.registry.ModMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

public class FluidContainerMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    // Client
    public FluidContainerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(2), new SimpleContainerData(3));
    }

    // Server (init from FluidContainerBlockEntity.createMenu)
    public FluidContainerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FLUID_CONTAINER.get(), containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;

        // Left input slot
        this.addSlot(new Slot(container, 0, 52, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return hasFluidCapability(stack);
            }
        });
        // Right output slot
        this.addSlot(new Slot(container, 1, 112, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getFluidAmount() {
        return this.data.get(0);
    }

    public int getFluidCapacity() {
        return this.data.get(1);
    }

    public Fluid getFluid() {
        return BuiltInRegistries.FLUID.byId(this.data.get(2));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < 2) {
            if (!moveItemStackTo(sourceStack, 2, 38, true)) return ItemStack.EMPTY;
        } else {
            if (hasFluidCapability(sourceStack)) {
                if (!moveItemStackTo(sourceStack, 0, 1, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    private static boolean hasFluidCapability(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        return access.getCapability(Capabilities.Fluid.ITEM) != null;
    }
}
