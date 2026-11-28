package com.xslrdv.xstoragetransporters.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import com.xslrdv.xstoragetransporters.menu.ItemClusterMenu;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;

public class ItemClusterBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int CONTAINER_SIZE = 1;
    public static final int MAX_STACK_SIZE = 4096;
    
    // All slots for transport system
    private static final int[] ALL_SLOTS = new int[]{0};

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public int getMaxStackSize() {
            return MAX_STACK_SIZE;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return stack.isStackable() ? MAX_STACK_SIZE : 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            ItemClusterBlockEntity.this.setChanged();
            if (level != null && !level.isClientSide()) {
                BlockState state = getBlockState();
                level.sendBlockUpdated(worldPosition, state, state, 3);
            }
        }
    };

    public ItemClusterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_CLUSTER.get(), pos, state);
    }

    public Container getInventory() {
        return this.inventory;
    }
    
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }


    //#region WorldlyContainer, Input and Output all sides
    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS; // accessible from all sides all container slots
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return true; // allow insert items from all sides
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return true; // allow take items from all sides
    }

    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }
    //#endregion


    //#region Menu, Save and Load
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.xstoragetransporters.item_cluster");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ItemClusterMenu(containerId, playerInventory, this);
    }

    // Save items if unload chunk or exit from world
    // Save item wit count 1 and exact quantity 
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ItemStack stack = this.inventory.getItem(0);
        if (!stack.isEmpty()) {
            output.store("StoredItem", ItemStack.CODEC, stack.copyWithCount(1));
            output.putInt("StoredCount", stack.getCount());
        }
    }

    // Load items if load chunk or enter to the world
    // Load item and restore count, check MAX_STACK_SIZE
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int count = input.getIntOr("StoredCount", 0);
        if (count > 0) {
            input.read("StoredItem", ItemStack.CODEC).ifPresent(stack -> {
                stack.setCount(Math.min(count, MAX_STACK_SIZE));
                this.inventory.setItem(0, stack);
            });
        } else {
            this.inventory.setItem(0, ItemStack.EMPTY);
        }
    }

    // Drop all items if container block are destroyed
    // All items drop in quantities equal to their maximum stack size.
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            ItemStack stored = this.inventory.getItem(0);
            int vanillaMax = stored.getMaxStackSize();
            while (!stored.isEmpty()) {
                int dropCount = Math.min(stored.getCount(), vanillaMax);
                Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), stored.copyWithCount(dropCount));
                stored.shrink(dropCount);
            }
            this.inventory.setItem(0, ItemStack.EMPTY);
        }
        super.preRemoveSideEffects(pos, state);
    }
    //#endregion
}
