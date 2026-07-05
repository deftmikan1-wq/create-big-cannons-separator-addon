package com.example.cbcseparator;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBaseBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.cannon_end.BigCannonEnd;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.builtup.LayeredBigCannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

public class SeparatingCannonBlock extends BigCannonBaseBlock implements IBE<BigCannonBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private final CannonCastShape cannonShape;
    private final VoxelShaper visualShapes;
    private final VoxelShaper collisionShapes;
    private final MapCodec<? extends DirectionalBlock> codec;

    public SeparatingCannonBlock(Properties properties, BigCannonMaterial material, CannonCastShape cannonShape) {
        super(properties, material);
        this.cannonShape = cannonShape;
        this.visualShapes = new AllShapes.Builder(Shapes.block()).forDirectional();
        this.collisionShapes = new AllShapes.Builder(Shapes.block()).forDirectional();
        this.codec = simpleCodec(this::fromSelf);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(POWERED, false));
    }

    private SeparatingCannonBlock fromSelf(Properties properties) {
        return new SeparatingCannonBlock(properties, this.getCannonMaterial(), this.cannonShape);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return this.codec;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(POWERED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = this.findLikelyBarrelDirection(context.getLevel(), context.getClickedPos());
        if (facing == null) {
            facing = context.getNearestLookingDirection();
        }
        return this.defaultBlockState()
            .setValue(FACING, facing)
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide || oldState.is(state.getBlock())) {
            return;
        }
        BigCannonBlock.onPlace(level, pos);
        this.syncRedstoneConnection(state, level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) {
            return;
        }

        BlockState activeState = this.alignToNeighboringCannons(state, level, pos);
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            activeState = activeState.setValue(POWERED, powered);
            level.setBlock(pos, activeState, Block.UPDATE_ALL);
        }
        this.syncRedstoneConnection(activeState, level, pos);
    }

    @Override
    public CannonCastShape getCannonShape() {
        return this.cannonShape;
    }

    @Override
    public BigCannonEnd getDefaultOpeningType() {
        return BigCannonEnd.OPEN;
    }

    @Override
    public boolean isComplete(BlockState state) {
        return true;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.collisionShapes.get(this.getFacing(state));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.visualShapes.get(this.getFacing(state));
    }

    @Override
    public Class<BigCannonBlockEntity> getBlockEntityClass() {
        return BigCannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BigCannonBlockEntity> getBlockEntityType() {
        return SeparatorBlocks.CANNON_SEPARATOR_BLOCK_ENTITY.get();
    }

    private Direction findLikelyBarrelDirection(LevelAccessor level, BlockPos pos) {
        Direction singleNeighbor = null;

        for (Direction direction : Direction.values()) {
            Direction opposite = direction.getOpposite();
            BlockPos firstPos = pos.relative(direction);
            BlockPos secondPos = pos.relative(opposite);
            BlockState firstState = level.getBlockState(firstPos);
            BlockState secondState = level.getBlockState(secondPos);
            BigCannonBlock firstBlock = firstState.getBlock() instanceof BigCannonBlock block1 ? block1 : null;
            BigCannonBlock secondBlock = secondState.getBlock() instanceof BigCannonBlock block2 ? block2 : null;
            boolean firstCompatible = firstBlock != null
                && this.isCompatibleNeighbor(level, firstPos, firstState, firstBlock, opposite);
            boolean secondCompatible = secondBlock != null
                && this.isCompatibleNeighbor(level, secondPos, secondState, secondBlock, direction);

            if (firstCompatible && singleNeighbor == null) {
                singleNeighbor = direction;
            }
            if (secondCompatible && singleNeighbor == null) {
                singleNeighbor = opposite;
            }

            if (!firstCompatible || !secondCompatible) {
                continue;
            }

            int firstDiameter = firstBlock.getCannonShapeInLevel(level, firstState, firstPos).diameter();
            int secondDiameter = secondBlock.getCannonShapeInLevel(level, secondState, secondPos).diameter();
            if (firstDiameter < secondDiameter) {
                return direction;
            }
            if (secondDiameter < firstDiameter) {
                return opposite;
            }
            return direction;
        }
        return singleNeighbor;
    }

    private boolean isCompatibleNeighbor(LevelAccessor level, BlockPos pos, BlockState state, BigCannonBlock block, Direction sideTowardSeparator) {
        return block.getCannonMaterialInLevel(level, state, pos) == this.getCannonMaterial()
            && block.canConnectToSide(state, sideTowardSeparator);
    }

    private void syncRedstoneConnection(BlockState state, Level level, BlockPos pos) {
        Direction chamberSide = state.getValue(FACING).getOpposite();
        this.setConnection(level, pos, state, chamberSide, !state.getValue(POWERED));
    }

    private BlockState alignToNeighboringCannons(BlockState state, Level level, BlockPos pos) {
        Direction inferred = this.findLikelyBarrelDirection(level, pos);
        if (inferred == null || inferred == state.getValue(FACING)) {
            return state;
        }

        this.clearConnections(level, pos);
        BlockState aligned = state.setValue(FACING, inferred);
        level.setBlock(pos, aligned, Block.UPDATE_ALL);
        BigCannonBlock.onPlace(level, pos);
        return aligned;
    }

    private void clearConnections(Level level, BlockPos pos) {
        BlockEntity ownBlockEntity = level.getBlockEntity(pos);
        if (!(ownBlockEntity instanceof IBigCannonBlockEntity ownCannon)) {
            return;
        }

        for (Direction direction : Direction.values()) {
            ownCannon.cannonBehavior().setConnectedFace(direction, false);
            ownCannon.cannonBehavior().setWelded(direction, false);

            BlockEntity otherBlockEntity = level.getBlockEntity(pos.relative(direction));
            if (otherBlockEntity instanceof IBigCannonBlockEntity otherCannon) {
                otherCannon.cannonBehavior().setConnectedFace(direction.getOpposite(), false);
                otherCannon.cannonBehavior().setWelded(direction.getOpposite(), false);
                otherCannon.cannonBehavior().blockEntity.notifyUpdate();
            }
        }
        ownCannon.cannonBehavior().blockEntity.notifyUpdate();
    }

    private void setConnection(Level level, BlockPos pos, BlockState state, Direction direction, boolean connected) {
        BlockPos otherPos = pos.relative(direction);
        BlockState otherState = level.getBlockState(otherPos);
        BlockEntity ownBlockEntity = level.getBlockEntity(pos);
        BlockEntity otherBlockEntity = level.getBlockEntity(otherPos);

        if (!(state.getBlock() instanceof BigCannonBlock ownBlock)
            || !(otherState.getBlock() instanceof BigCannonBlock otherBlock)
            || !(ownBlockEntity instanceof IBigCannonBlockEntity ownCannon)
            || !(otherBlockEntity instanceof IBigCannonBlockEntity otherCannon)
            || otherBlock.getCannonMaterialInLevel(level, otherState, otherPos) != this.getCannonMaterial()
            || !ownBlock.canConnectToSide(state, direction)
            || !otherBlock.canConnectToSide(otherState, direction.getOpposite())) {
            return;
        }

        BigCannonBehavior ownBehavior = ownCannon.cannonBehavior();
        BigCannonBehavior otherBehavior = otherCannon.cannonBehavior();
        ownBehavior.setConnectedFace(direction, connected);
        otherBehavior.setConnectedFace(direction.getOpposite(), connected);

        if (!connected) {
            ownBehavior.setWelded(direction, false);
            otherBehavior.setWelded(direction.getOpposite(), false);
        }

        this.setLayeredConnection(ownCannon, ownBlock, state, direction, otherCannon, otherBlock, otherState, connected);
        ownBehavior.blockEntity.notifyUpdate();
        otherBehavior.blockEntity.notifyUpdate();
    }

    private void setLayeredConnection(IBigCannonBlockEntity ownCannon, BigCannonBlock ownBlock, BlockState ownState,
                                      Direction direction, IBigCannonBlockEntity otherCannon, BigCannonBlock otherBlock,
                                      BlockState otherState, boolean connected) {
        Direction otherDirection = direction.getOpposite();
        if (ownCannon instanceof LayeredBigCannonBlockEntity ownLayered
            && otherCannon instanceof LayeredBigCannonBlockEntity otherLayered) {
            for (CannonCastShape layer : ownLayered.getLayers().keySet()) {
                ownLayered.setLayerConnectedTo(direction, layer, connected);
                otherLayered.setLayerConnectedTo(otherDirection, layer, connected);
            }
            return;
        }

        if (ownCannon instanceof LayeredBigCannonBlockEntity ownLayered) {
            this.setLayeredConnection(ownLayered, direction, otherBlock.getCannonShape(), connected);
        }
        if (otherCannon instanceof LayeredBigCannonBlockEntity otherLayered) {
            this.setLayeredConnection(otherLayered, otherDirection, ownBlock.getCannonShape(), connected);
        }
    }

    private void setLayeredConnection(LayeredBigCannonBlockEntity layered, Direction direction, CannonCastShape limitingShape,
                                      boolean connected) {
        for (CannonCastShape layer : layered.getLayers().keySet()) {
            if (connected && layer.diameter() > limitingShape.diameter()) {
                continue;
            }
            layered.setLayerConnectedTo(direction, layer, connected);
        }
    }
}
