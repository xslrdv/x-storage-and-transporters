package com.xslrdv.xstoragetransporters.menu;

import com.xslrdv.xstoragetransporters.registry.ModMenus;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

public class EnergyContainerMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    // Client
    public EnergyContainerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(2), new SimpleContainerData(4));
    }

    // Server
    public EnergyContainerMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.ENERGY_CONTAINER.get(), containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;

        // Слот 0 (слева, x=43): ПЛЮС — заряжает предмет из контейнера
        this.addSlot(new Slot(container, 0, 43, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return hasEnergyCapability(stack);
            }
        });

        // Слот 1 (справа, x=117): МИНУС — разряжает предмет в контейнер
        this.addSlot(new Slot(container, 1, 117, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return hasEnergyCapability(stack);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getEnergyAmount() {
        return (this.data.get(0) & 0xFFFF) | (this.data.get(1) << 16);
    }

    public int getEnergyCapacity() {
        return (this.data.get(2) & 0xFFFF) | (this.data.get(3) << 16);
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
            if (hasEnergyCapability(sourceStack)) {
                // Пробуем положить в слот 0, если занят — в слот 1
                if (!moveItemStackTo(sourceStack, 0, 2, false)) return ItemStack.EMPTY;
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

    private static boolean hasEnergyCapability(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        return access.getCapability(Capabilities.Energy.ITEM) != null;
    }
}
