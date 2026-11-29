package com.xslrdv.xstoragetransporters.block;

import com.xslrdv.xstoragetransporters.block.entity.FluidContainerBlockEntity;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import com.xslrdv.xstoragetransporters.registry.ModDataComponents;

import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class FluidContainerBlock extends Block implements EntityBlock {

    public FluidContainerBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidContainerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof FluidContainerBlockEntity containerBE) {
            ItemAccess itemAccess = ItemAccess.forPlayerInteraction(player, hand);
            ResourceHandler<FluidResource> itemFluidHandler = itemAccess.getCapability(Capabilities.Fluid.ITEM);

            if (itemFluidHandler != null) {
                ResourceHandler<FluidResource> tankStorage = containerBE.getFluidStorage();

                if (!level.isClientSide()) {
                    if (transferFluid(itemFluidHandler, tankStorage, level, pos, true)) {
                        return InteractionResult.SUCCESS;
                    }
                    if (transferFluid(tankStorage, itemFluidHandler, level, pos, false)) {
                        return InteractionResult.SUCCESS;
                    }
                    return InteractionResult.TRY_WITH_EMPTY_HAND;
                }

                boolean canTransfer = canTransferFluid(itemFluidHandler, tankStorage)
                        || canTransferFluid(tankStorage, itemFluidHandler);
                return canTransfer ? InteractionResult.SUCCESS : InteractionResult.TRY_WITH_EMPTY_HAND;
            }
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    private static boolean transferFluid(ResourceHandler<FluidResource> source,
                                         ResourceHandler<FluidResource> target,
                                         Level level, BlockPos pos, boolean isEmptyingItem) {
        for (int i = 0; i < source.size(); i++) {
            FluidResource resource = source.getResource(i);
            if (resource.isEmpty()) continue;

            try (Transaction tx = Transaction.openRoot()) {
                int extracted = source.extract(i, resource, FluidContainerBlockEntity.CAPACITY, tx);
                if (extracted <= 0) continue;

                int inserted = target.insert(resource, extracted, tx);
                if (inserted == extracted) {
                    tx.commit();
                    var sound = isEmptyingItem
                            ? (resource.getFluid() == Fluids.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY)
                            : (resource.getFluid() == Fluids.LAVA ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL);
                    level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return true;
                }
            }

            int maxPossible;
            try (Transaction sim = Transaction.openRoot()) {
                int canExtract = source.extract(i, resource, FluidContainerBlockEntity.CAPACITY, sim);
                maxPossible = target.insert(resource, canExtract, sim);
            }
            if (maxPossible > 0) {
                try (Transaction exactTx = Transaction.openRoot()) {
                    if (source.extract(i, resource, maxPossible, exactTx) == maxPossible
                            && target.insert(resource, maxPossible, exactTx) == maxPossible) {
                        exactTx.commit();
                        var sound = isEmptyingItem
                                ? (resource.getFluid() == Fluids.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY)
                                : (resource.getFluid() == Fluids.LAVA ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL);
                        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean canTransferFluid(ResourceHandler<FluidResource> source,
                                            ResourceHandler<FluidResource> target) {
        for (int i = 0; i < source.size(); i++) {
            FluidResource resource = source.getResource(i);
            if (resource.isEmpty()) continue;
            try (Transaction sim = Transaction.openRoot()) {
                int extracted = source.extract(i, resource, FluidContainerBlockEntity.CAPACITY, sim);
                if (extracted > 0 && target.insert(resource, extracted, sim) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof FluidContainerBlockEntity containerBE) {
                serverPlayer.openMenu(containerBE, pos);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return type == ModBlockEntities.FLUID_CONTAINER.get()
                ? (lvl, pos, st, be) -> ((FluidContainerBlockEntity) be).tickServer()
                : null;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FluidContainerBlockEntity containerBE) {
            FluidResource resource = containerBE.getFluidStorage().getResource(0);
            int amount = containerBE.getFluidStorage().getAmountAsInt(0);
            if (!resource.isEmpty() && amount > 0) {
                FluidStack fluidStack = new FluidStack(resource.getFluid(), amount);
                SimpleFluidContent content = SimpleFluidContent.copyOf(fluidStack);
                for (ItemStack drop : drops) {
                    if (drop.is(this.asItem())) {
                        drop.set(ModDataComponents.STORED_FLUID.get(), content);
                    }
                }
            }
        }
        return drops;
    }
}