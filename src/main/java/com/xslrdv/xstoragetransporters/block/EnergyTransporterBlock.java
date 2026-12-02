package com.xslrdv.xstoragetransporters.block;

import com.xslrdv.xstoragetransporters.block.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xstoragetransporters.item.WrenchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.material.Fluid;

import java.util.EnumMap;
import java.util.Map;

public class EnergyTransporterBlock extends BaseEntityBlock {
    public static final Map<Direction, EnumProperty<ConnectionType>> CONNECTIONS = new EnumMap<>(Direction.class);

    static {
        for (Direction dir : Direction.values()) {
            CONNECTIONS.put(dir, EnumProperty.create(dir.getName(), ConnectionType.class));
        }
    }

    private static final VoxelShape CORE_SHAPE = Block.box(4, 4, 4, 12, 12, 12);

    private static final Map<Direction, VoxelShape> ARM_SHAPES = Map.of(
        Direction.NORTH, Block.box(5, 5, 0,  11, 11, 4),
        Direction.SOUTH, Block.box(5, 5, 12, 11, 11, 16),
        Direction.WEST,  Block.box(0, 5, 5,  4,  11, 11),
        Direction.EAST,  Block.box(12, 5, 5, 16, 11, 11),
        Direction.DOWN,  Block.box(5, 0, 5,  11, 4,  11),
        Direction.UP,    Block.box(5, 12, 5, 11, 16, 11)
    );

    private static final Map<Direction, VoxelShape> EXTRACT_SHAPES = Map.of(
        Direction.NORTH, Shapes.or(Block.box(5, 5, 2,  11, 11, 4),  Block.box(4, 4, 0,  12, 12, 2)),
        Direction.SOUTH, Shapes.or(Block.box(5, 5, 12, 11, 11, 14), Block.box(4, 4, 14, 12, 12, 16)),
        Direction.WEST,  Shapes.or(Block.box(2, 5, 5,  4,  11, 11), Block.box(0, 4, 4,  2,  12, 12)),
        Direction.EAST,  Shapes.or(Block.box(12, 5, 5, 14, 11, 11), Block.box(14, 4, 4, 16, 12, 12)),
        Direction.DOWN,  Shapes.or(Block.box(5, 2, 5,  11, 4,  11), Block.box(4, 0, 4,  12, 2,  12)),
        Direction.UP,    Shapes.or(Block.box(5, 12, 5, 11, 14, 11), Block.box(4, 14, 4, 12, 16, 12))
    );

    public EnergyTransporterBlock(Properties properties) {
        super(properties);
        BlockState defaultState = this.stateDefinition.any();
        for (Direction dir : Direction.values()) {
            defaultState = defaultState.setValue(CONNECTIONS.get(dir), ConnectionType.NONE);
        }
        this.registerDefaultState(defaultState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        CONNECTIONS.values().forEach(builder::add);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    private boolean canConnectTo(Level level, BlockPos pos, Direction dir) {
        BlockPos neighborPos = pos.relative(dir);
        BlockState neighborState = level.getBlockState(neighborPos);

        if (neighborState.getBlock() instanceof EnergyTransporterBlock) {
            return true;
        }
        return level.getCapability(Capabilities.Energy.BLOCK, neighborPos, dir.getOpposite()) != null;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = this.defaultBlockState();

        for (Direction dir : Direction.values()) {
            if (canConnectTo(level, pos, dir)) {
                state = state.setValue(CONNECTIONS.get(dir), ConnectionType.CONNECTED);
            }
        }
        return state;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (level instanceof Level realLevel) {
            ConnectionType current = state.getValue(CONNECTIONS.get(direction));
            boolean canConnect = canConnectTo(realLevel, pos, direction);

            if (!canConnect) {
                return state.setValue(CONNECTIONS.get(direction), ConnectionType.NONE);
            } else if (current == ConnectionType.NONE) {
                return state.setValue(CONNECTIONS.get(direction), ConnectionType.CONNECTED);
            }
        }
        return state;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        boolean hasWrench = player.getMainHandItem().getItem() instanceof WrenchItem || player.getOffhandItem().getItem() instanceof WrenchItem;
        if (!hasWrench) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        boolean wrenchInMain = player.getMainHandItem().getItem() instanceof WrenchItem;
        if (wrenchInMain && hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!wrenchInMain && hand != InteractionHand.OFF_HAND) return InteractionResult.PASS;

        Direction side = getClickedSide(state, pos, hitResult);
        if (side != null && canConnectTo(level, pos, side)) {
            BlockPos targetPos = pos.relative(side);
            boolean isNeighborPipe = level.getBlockState(targetPos).getBlock() instanceof EnergyTransporterBlock;

            EnumProperty<ConnectionType> prop = CONNECTIONS.get(side);
            ConnectionType current = state.getValue(prop);
            ConnectionType next;

            if (isNeighborPipe) {
                next = current.isConnected() ? ConnectionType.DISABLED : ConnectionType.CONNECTED;
            } else {
                next = switch (current) {
                    case CONNECTED -> ConnectionType.EXTRACT;
                    case EXTRACT -> ConnectionType.DISABLED;
                    case DISABLED, NONE -> ConnectionType.CONNECTED;
                };
            }

            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(prop, next), 3);

                if (isNeighborPipe) {
                    BlockState neighborState = level.getBlockState(targetPos);
                    EnumProperty<ConnectionType> oppositeProp = CONNECTIONS.get(side.getOpposite());
                    level.setBlock(targetPos, neighborState.setValue(oppositeProp, next), 3);
                }
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyTransporterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : (lvl, pos, st, be) -> {
            if (be instanceof EnergyTransporterBlockEntity pipeBE) {
                pipeBE.tickServer();
            }
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE_SHAPE;
        for (Direction dir : Direction.values()) {
            ConnectionType type = state.getValue(CONNECTIONS.get(dir));
            if (type == ConnectionType.CONNECTED) {
                shape = Shapes.or(shape, ARM_SHAPES.get(dir));
            } else if (type == ConnectionType.EXTRACT) {
                shape = Shapes.or(shape, EXTRACT_SHAPES.get(dir));
            }
        }
        return shape;
    }

    @Nullable
    private Direction getClickedSide(BlockState state, BlockPos pos, BlockHitResult hitResult) {
        double x = hitResult.getLocation().x - pos.getX();
        double y = hitResult.getLocation().y - pos.getY();
        double z = hitResult.getLocation().z - pos.getZ();

        double min = 4.0 / 16.0;
        double max = 12.0 / 16.0;
        double eps = 1e-4;

        if (z < min - eps && state.getValue(CONNECTIONS.get(Direction.NORTH)).isConnected()) return Direction.NORTH;
        if (z > max + eps && state.getValue(CONNECTIONS.get(Direction.SOUTH)).isConnected()) return Direction.SOUTH;
        if (x < min - eps && state.getValue(CONNECTIONS.get(Direction.WEST)).isConnected())  return Direction.WEST;
        if (x > max + eps && state.getValue(CONNECTIONS.get(Direction.EAST)).isConnected())  return Direction.EAST;
        if (y < min - eps && state.getValue(CONNECTIONS.get(Direction.DOWN)).isConnected())  return Direction.DOWN;
        if (y > max + eps && state.getValue(CONNECTIONS.get(Direction.UP)).isConnected())    return Direction.UP;

        return hitResult.getDirection();
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }
}
