package com.xslrdv.xstoragetransporters.block.entity;

import com.xslrdv.xstoragetransporters.menu.FluidContainerMenu;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

public class FluidContainerBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int CONTAINER_SIZE = 2;
    public static final int CAPACITY = 16_000; // 16 buckets

    private static final int[] ALL_SLOTS = new int[]{INPUT_SLOT, OUTPUT_SLOT};

    private static final int[] NO_SLOTS = new int[0];

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            FluidContainerBlockEntity.this.setChanged();
        }
    };

    private final FluidStacksResourceHandler fluidStorage = new FluidStacksResourceHandler(1, CAPACITY) {
        @Override
        protected void onContentsChanged(int index, net.neoforged.neoforge.fluids.FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            FluidContainerBlockEntity.this.setChanged();
            FluidContainerBlockEntity.this.syncToClient();
        }
    };

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> fluidStorage.getAmountAsInt(0);
                case 1 -> CAPACITY;
                case 2 -> BuiltInRegistries.FLUID.getId(fluidStorage.getResource(0).getFluid());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public FluidContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_CONTAINER.get(), pos, state);
    }

    private void syncToClient() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public Container getInventory() {
        return this.inventory;
    }

    public ResourceHandler<FluidResource> getFluidStorage() {
        return this.fluidStorage;
    }

    @Nullable
    public ResourceHandler<FluidResource> getFluidStorage(@Nullable Direction side) {
        if (side == null || side == Direction.UP || side == Direction.DOWN) {
            return this.fluidStorage;
        }
        return null;
    }

    public ContainerData getData() {
        return this.data;
    }

    private final ResourceHandler<ItemResource> itemCapHandler = new ResourceHandler<>() {
        private final ResourceHandler<ItemResource> delegate = VanillaContainerWrapper.of(FluidContainerBlockEntity.this.inventory);

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public ItemResource getResource(int index) {
            return delegate.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return delegate.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return delegate.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return index == INPUT_SLOT && delegate.isValid(index, resource);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != INPUT_SLOT) return 0;
            return delegate.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != OUTPUT_SLOT) return 0;
            return delegate.extract(index, resource, amount, transaction);
        }
    };

    @Nullable
    public ResourceHandler<ItemResource> getItemCapHandler(@Nullable Direction side) {
        if (side == null || side == Direction.UP || side == Direction.DOWN) {
            return this.itemCapHandler;
        }
        return null;
    }

    //#region Tick
    public void tickServer() {
        if (this.level == null || this.level.isClientSide()) return;

        ItemStack inputStack = this.inventory.getItem(INPUT_SLOT);
        if (inputStack.isEmpty()) return;

        SimpleContainer tempSlot = new SimpleContainer(inputStack.copyWithCount(1));
        ItemAccess slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        ResourceHandler<FluidResource> itemFluidHandler = slotAccess.getCapability(Capabilities.Fluid.ITEM);

        if (itemFluidHandler == null) return;

        if (moveFluidBetween(itemFluidHandler, this.fluidStorage)) {
            ItemStack resultStack = tempSlot.getItem(0);
            if (canMoveResultToOutput(resultStack)) {
                inputStack.shrink(1);
                placeInOutput(resultStack);
                this.setChanged();
                return;
            }
        }

        tempSlot.setItem(0, inputStack.copyWithCount(1));
        slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        itemFluidHandler = slotAccess.getCapability(Capabilities.Fluid.ITEM);

        if (itemFluidHandler != null && moveFluidBetween(this.fluidStorage, itemFluidHandler)) {
            ItemStack resultStack = tempSlot.getItem(0);
            if (canMoveResultToOutput(resultStack)) {
                inputStack.shrink(1);
                placeInOutput(resultStack);
                this.setChanged();
            }
        }
    }

    private static boolean moveFluidBetween(ResourceHandler<FluidResource> source,
                                            ResourceHandler<FluidResource> target) {
        for (int i = 0; i < source.size(); i++) {
            FluidResource resource = source.getResource(i);
            if (resource.isEmpty()) continue;

            int maxAmount;
            try (Transaction sim = Transaction.openRoot()) {
                int canExtract = source.extract(i, resource, CAPACITY, sim);
                maxAmount = target.insert(resource, canExtract, sim);
            }
            if (maxAmount > 0) {
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(i, resource, maxAmount, tx) == maxAmount
                            && target.insert(resource, maxAmount, tx) == maxAmount) {
                        tx.commit();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canMoveResultToOutput(ItemStack resultStack) {
        if (resultStack.isEmpty()) return true;
        ItemStack outputStack = this.inventory.getItem(OUTPUT_SLOT);
        if (outputStack.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(outputStack, resultStack)
                && outputStack.getCount() + resultStack.getCount() <= outputStack.getMaxStackSize();
    }

    private void placeInOutput(ItemStack resultStack) {
        if (resultStack.isEmpty()) return;
        ItemStack outputStack = this.inventory.getItem(OUTPUT_SLOT);
        if (outputStack.isEmpty()) {
            this.inventory.setItem(OUTPUT_SLOT, resultStack);
        } else {
            outputStack.grow(resultStack.getCount());
        }
    }
    //#endregion

    //#region WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side) {
        return (side == Direction.UP || side == Direction.DOWN) ? ALL_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return index == INPUT_SLOT;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index == OUTPUT_SLOT;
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

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        FluidResource resource = this.fluidStorage.getResource(0);
        int amount = this.fluidStorage.getAmountAsInt(0);
        if (!resource.isEmpty() && amount > 0) {
            FluidStack stack = new FluidStack(resource.getFluid(), amount);
            components.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(stack));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        SimpleFluidContent content = componentInput.get(ModDataComponents.STORED_FLUID.get());
        if (content != null && !content.isEmpty()) {
            FluidStack stack = content.copy();
            this.fluidStorage.set(0, FluidResource.of(stack.getFluid()), stack.getAmount());
        }
    }
    //#endregion

    //#region Menu, Save, Load and Client Sync
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.xstoragetransporters.fluid_container");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidContainerMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());

        FluidResource resource = this.fluidStorage.getResource(0);
        int amount = this.fluidStorage.getAmountAsInt(0);
        if (!resource.isEmpty() && amount > 0) {
            Identifier fluidId = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            output.putString("FluidId", fluidId.toString());
            output.putInt("FluidAmount", amount);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.inventory.getItems());

        String fluidIdStr = input.getStringOr("FluidId", "");
        int amount = input.getIntOr("FluidAmount", 0);
        if (!fluidIdStr.isEmpty() && amount > 0) {
            Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidIdStr));
            if (fluid != Fluids.EMPTY) {
                this.fluidStorage.set(0, FluidResource.of(fluid), amount);
            }
        } else {
            this.fluidStorage.set(0, FluidResource.EMPTY, 0);
        }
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

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            Containers.dropContents(this.level, pos, this.inventory);
        }
        super.preRemoveSideEffects(pos, state);
    }
    //#endregion
}
