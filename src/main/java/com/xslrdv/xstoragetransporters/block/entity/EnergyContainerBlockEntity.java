package com.xslrdv.xstoragetransporters.block.entity;

import com.xslrdv.xstoragetransporters.menu.EnergyContainerMenu;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public class EnergyContainerBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int CHARGE_SLOT = 0;
    public static final int DISCHARGE_SLOT = 1;
    public static final int CONTAINER_SIZE = 2;
    public static final int CAPACITY = 100_000;
    public static final int MAX_TRANSFER = 1_000;

    private static final int[] ALL_SLOTS = new int[]{CHARGE_SLOT, DISCHARGE_SLOT};
    private static final int[] NO_SLOTS = new int[0];

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            EnergyContainerBlockEntity.this.setChanged();
        }
    };

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(CAPACITY, MAX_TRANSFER, MAX_TRANSFER) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            EnergyContainerBlockEntity.this.setChanged();
            EnergyContainerBlockEntity.this.syncToClient();
        }
    };

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyStorage.getAmountAsInt();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >> 16) & 0xFFFF;
                case 2 -> CAPACITY & 0xFFFF;
                case 3 -> (CAPACITY >> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public EnergyContainerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_CONTAINER.get(), pos, state);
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

    public EnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public ContainerData getData() {
        return this.data;
    }

    private final ResourceHandler<ItemResource> itemCapHandler = new ResourceHandler<>() {
        private final ResourceHandler<ItemResource> delegate = VanillaContainerWrapper.of(EnergyContainerBlockEntity.this.inventory);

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
            return delegate.isValid(index, resource);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return delegate.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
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

        // 1. Слот 0 (ПЛЮС): заряжаем предмет из энергии контейнера
        processSlot(CHARGE_SLOT, true);

        // 2. Слот 1 (МИНУС): забираем энергию из предмета в контейнер
        processSlot(DISCHARGE_SLOT, false);
    }

    private void processSlot(int slotIndex, boolean chargeItem) {
        ItemStack stack = this.inventory.getItem(slotIndex);
        if (stack.isEmpty() || stack.getCount() != 1) return;

        SimpleContainer tempSlot = new SimpleContainer(stack.copy());
        ItemAccess slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        EnergyHandler itemEnergy = slotAccess.getCapability(Capabilities.Energy.ITEM);

        if (itemEnergy == null) return;

        boolean transferred = chargeItem
                ? moveEnergyBetween(this.energyStorage, itemEnergy)
                : moveEnergyBetween(itemEnergy, this.energyStorage);

        if (transferred) {
            this.inventory.setItem(slotIndex, tempSlot.getItem(0));
            this.setChanged();
        }
    }

    private static boolean moveEnergyBetween(EnergyHandler source, EnergyHandler target) {
        int maxAmount;
        try (Transaction sim = Transaction.openRoot()) {
            int canExtract = source.extract(MAX_TRANSFER, sim);
            maxAmount = target.insert(canExtract, sim);
        }
        if (maxAmount > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                if (source.extract(maxAmount, tx) == maxAmount && target.insert(maxAmount, tx) == maxAmount) {
                    tx.commit();
                    return true;
                }
            }
        }
        return false;
    }
    //#endregion

    //#region WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side) {
        return (side == Direction.UP || side == Direction.DOWN) ? ALL_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return true;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return true;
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
        int amount = this.energyStorage.getAmountAsInt();
        if (amount > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), amount);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        Integer stored = componentInput.get(ModDataComponents.STORED_ENERGY.get());
        if (stored != null && stored > 0) {
            this.energyStorage.set(Math.min(stored, CAPACITY));
        }
    }
    //#endregion

    //#region Menu, Save, Load and Client Sync
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.xstoragetransporters.energy_container");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EnergyContainerMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());
        output.putInt("Energy", this.energyStorage.getAmountAsInt());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.inventory.getItems());
        int energy = input.getIntOr("Energy", 0);
        this.energyStorage.set(Math.max(0, Math.min(energy, CAPACITY)));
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
