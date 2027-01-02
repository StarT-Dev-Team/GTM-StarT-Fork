package com.gregtechceu.gtceu.common.block;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.common.blockentity.KineticMachineBlockEntity;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class KineticMachineBlock extends MetaMachineBlock implements IRotate {

    public KineticMachineBlock(Properties properties, KineticMachineDefinition definition) {
        super(properties, definition);
    }

    public KineticMachineDefinition getKineticDefinition() {
        return (KineticMachineDefinition) this.definition;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        if (world.getBlockEntity(pos) instanceof KineticMachineBlockEntity kineticMachineBlockEntity &&
                kineticMachineBlockEntity.getMetaMachine() instanceof IKineticMachine kineticMachine) {
            return kineticMachine.hasShaftTowards(face);
        }
        return false;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                            BlockEntityType<T> blockEntityType) {
        BlockEntityTicker<T> machineTicker = super.getTicker(level, state, blockEntityType);
        if (machineTicker == null) return null;
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof KineticMachineBlockEntity kineticBlockEntity) {
                kineticBlockEntity.tick();
            }
            if (blockEntity.isRemoved()) return;
            machineTicker.tick(tickLevel, pos, tickState, blockEntity);
        };
    }

    public Direction.Axis getRotationAxis(BlockState state) {
        var frontFacing = getFrontFacing(state);
        return (getKineticDefinition().isFrontRotation()) ? frontFacing.getAxis() :
                ((frontFacing.getAxis() == Direction.Axis.Y) ? Direction.Axis.Z :
                        frontFacing.getClockWise().getAxis());
    }

    @Override
    public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, worldIn, pos, oldState, isMoving);
        BlockEntity blockEntity = worldIn.getBlockEntity(pos);
        if (blockEntity instanceof KineticBlockEntity kineticBlockEntity) {
            kineticBlockEntity.preventSpeedUpdate = 0;

            if (oldState.getBlock() != state.getBlock() || state.hasBlockEntity() != oldState.hasBlockEntity() ||
                    !areStatesKineticallyEquivalent(oldState, state))
                return;

            kineticBlockEntity.preventSpeedUpdate = 2;
        }
    }

    @Override
    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity player,
                            ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, player, pStack);
        AdvancementBehaviour.setPlacedBy(pLevel, pPos, player);
        if (pLevel.isClientSide) return;

        BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
        if (blockEntity instanceof KineticMachineBlockEntity kbe) {
            kbe.getEffects().queueRotationIndicators();
        }
    }

    public boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
        return (oldState.getBlock() == newState.getBlock()) ? getRotationAxis(newState) == getRotationAxis(oldState) :
                false;
    }

    @Override
    public void updateIndirectNeighbourShapes(BlockState stateIn, LevelAccessor worldIn, BlockPos pos, int flags,
                                              int count) {
        if (worldIn.isClientSide())
            return;

        BlockEntity blockEntity = worldIn.getBlockEntity(pos);
        if (!(blockEntity instanceof KineticBlockEntity kbe) || kbe.preventSpeedUpdate > 0)
            return;

        kbe.warnOfMovement();
        kbe.clearKineticInformation();
        kbe.updateSpeed = true;
    }
}
