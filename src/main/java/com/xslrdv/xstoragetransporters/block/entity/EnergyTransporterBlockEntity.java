package com.xslrdv.xstoragetransporters.block.entity;

import com.xslrdv.xstoragetransporters.block.ConnectionType;
import com.xslrdv.xstoragetransporters.block.EnergyTransporterBlock;
import com.xslrdv.xstoragetransporters.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.*;

public class EnergyTransporterBlockEntity extends BlockEntity {
    private int tickCounter = 0;
    public static final int TRANSFER_RATE_TICKS = 1;    // каждый тик (20 раз в секунду)
    public static final int MAX_EXTRACT_AMOUNT = 1000;  // 1000 FE/t (20K FE/s)

    public EnergyTransporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_TRANSPORTER.get(), pos, state);
    }

    public void tickServer() {
        if (level == null || level.isClientSide()) return;

        tickCounter++;
        if (tickCounter < TRANSFER_RATE_TICKS) return;
        tickCounter = 0;

        BlockState state = getBlockState();
        for (Direction dir : Direction.values()) {
            if (state.getValue(EnergyTransporterBlock.CONNECTIONS.get(dir)) == ConnectionType.EXTRACT) {
                extractAndTransfer(dir);
            }
        }
    }

    private void extractAndTransfer(Direction extractDir) {
        BlockPos sourcePos = worldPosition.relative(extractDir);
        EnergyHandler source = level.getCapability(Capabilities.Energy.BLOCK, sourcePos, extractDir.getOpposite());
        if (source == null) return;

        List<EnergyHandler> targets = findConnectedTargets(sourcePos);
        if (targets.isEmpty()) return;

        int remainingBudget = MAX_EXTRACT_AMOUNT;

        for (EnergyHandler target : targets) {
            if (remainingBudget <= 0) break;

            int maxAmount;
            try (Transaction sim = Transaction.openRoot()) {
                int canExtract = source.extract(remainingBudget, sim);
                if (canExtract <= 0) break;
                maxAmount = target.insert(canExtract, sim);
            }

            if (maxAmount > 0) {
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(maxAmount, tx) == maxAmount && target.insert(maxAmount, tx) == maxAmount) {
                        tx.commit();
                        remainingBudget -= maxAmount;
                    }
                }
            }
        }
    }

    private List<EnergyHandler> findConnectedTargets(BlockPos ignorePos) {
        List<EnergyHandler> targets = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();

        visited.add(worldPosition);
        queue.add(worldPosition);

        int maxSearchBlocks = 128;

        while (!queue.isEmpty() && visited.size() < maxSearchBlocks) {
            BlockPos currentPos = queue.poll();
            BlockState currentState = level.getBlockState(currentPos);

            if (!(currentState.getBlock() instanceof EnergyTransporterBlock)) continue;

            for (Direction dir : Direction.values()) {
                ConnectionType conn = currentState.getValue(EnergyTransporterBlock.CONNECTIONS.get(dir));
                if (conn != ConnectionType.CONNECTED) continue;

                BlockPos nextPos = currentPos.relative(dir);
                if (nextPos.equals(ignorePos)) continue;

                BlockState nextState = level.getBlockState(nextPos);
                if (nextState.getBlock() instanceof EnergyTransporterBlock) {
                    if (visited.add(nextPos)) {
                        queue.add(nextPos);
                    }
                } else {
                    EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, nextPos, dir.getOpposite());
                    if (handler != null) {
                        targets.add(handler);
                    }
                }
            }
        }
        return targets;
    }
}
