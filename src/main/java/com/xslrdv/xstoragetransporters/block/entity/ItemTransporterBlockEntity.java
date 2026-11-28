package com.xslrdv.xstoragetransporters.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.*;

import com.xslrdv.xstoragetransporters.block.ConnectionType;
import com.xslrdv.xstoragetransporters.block.ItemTransporterBlock;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;

public class ItemTransporterBlockEntity extends BlockEntity {
    private int tickCounter = 0;
    private static final int TRANSFER_RATE_TICKS = 20; // 1 transfer tick in second
    private static final int MAX_EXTRACT_AMOUNT = 2;   // item amount for one transfer tick

    public ItemTransporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_TRANSPORTER.get(), pos, state);
    }

    public void tickServer() {
        if (level == null || level.isClientSide()) return;

        tickCounter++;
        if (tickCounter < TRANSFER_RATE_TICKS) return;
        tickCounter = 0;

        BlockState state = getBlockState();
        for (Direction dir : Direction.values()) {
            if (state.getValue(ItemTransporterBlock.CONNECTIONS.get(dir)) == ConnectionType.EXTRACT) {
                extractAndTransfer(dir);
            }
        }
    }

    private void extractAndTransfer(Direction extractDir) {
        BlockPos sourcePos = worldPosition.relative(extractDir);
        ResourceHandler<ItemResource> source = level.getCapability(Capabilities.Item.BLOCK, sourcePos, extractDir.getOpposite());
        if (source == null) return;

        List<ResourceHandler<ItemResource>> targets = findConnectedTargets(sourcePos);
        if (targets.isEmpty()) return;

        for (int i = 0; i < source.size(); i++) {
            ItemResource resource = source.getResource(i);
            if (resource.isEmpty()) continue;

           for (ResourceHandler<ItemResource> target : targets) {
            int toTransfer = 0;

            try (Transaction tx = Transaction.openRoot()) {
                int extracted = source.extract(i, resource, MAX_EXTRACT_AMOUNT, tx);
                if (extracted <= 0) continue;

                int inserted = target.insert(resource, extracted, tx);
                if (inserted == extracted) {
                    tx.commit();
                    return;
                }
                toTransfer = inserted;
            }

            if (toTransfer > 0) {
                try (Transaction exactTx = Transaction.openRoot()) {
                    if (source.extract(i, resource, toTransfer, exactTx) == toTransfer
                            && target.insert(resource, toTransfer, exactTx) == toTransfer) {
                        exactTx.commit();
                        return;
                    }
                }
            }
        }
        }
    }

    private List<ResourceHandler<ItemResource>> findConnectedTargets(BlockPos ignorePos) {
        List<ResourceHandler<ItemResource>> targets = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();

        visited.add(worldPosition);
        queue.add(worldPosition);

        int maxSearchBlocks = 128; // limits for max pipe path 

        while (!queue.isEmpty() && visited.size() < maxSearchBlocks) {
            BlockPos currentPos = queue.poll();
            BlockState currentState = level.getBlockState(currentPos);

            if (!(currentState.getBlock() instanceof ItemTransporterBlock)) continue;

            for (Direction dir : Direction.values()) {
                ConnectionType conn = currentState.getValue(ItemTransporterBlock.CONNECTIONS.get(dir));
                if (conn != ConnectionType.CONNECTED) continue;

                BlockPos nextPos = currentPos.relative(dir);
                if (nextPos.equals(ignorePos)) continue;

                BlockState nextState = level.getBlockState(nextPos);
                if (nextState.getBlock() instanceof ItemTransporterBlock) {
                    if (visited.add(nextPos)) {
                        queue.add(nextPos);
                    }
                } else {
                    ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, nextPos, dir.getOpposite());
                    if (handler != null) {
                        targets.add(handler);
                    }
                }
            }
        }
        return targets;
    }
}