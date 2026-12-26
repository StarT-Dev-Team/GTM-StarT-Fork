package com.gregtechceu.gtceu.common.machine.kinetic;

import com.gregtechceu.gtceu.api.machine.feature.IMachineFeature;
import com.gregtechceu.gtceu.common.blockentity.KineticMachineBlockEntity;

import net.minecraft.core.Direction;

public interface IKineticMachine extends IMachineFeature {

    /** Highest RPM a kinetic source can generate, see {@link KineticMachineBlockEntity#scheduleWorking} */
    float MAX_RPM = 256f;

    default KineticMachineBlockEntity getKineticHolder() {
        return (KineticMachineBlockEntity) self().getHolder();
    }

    default KineticMachineDefinition getKineticDefinition() {
        return (KineticMachineDefinition) self().getDefinition();
    }

    /**
     * @return the absolute shaft speed in RPM, 0 while the network is overstressed
     */
    default float getKineticSpeed() {
        return Math.abs(getKineticHolder().getSpeed());
    }

    /**
     * @return the torque in SU/RPM
     */
    default float getKineticTorque() {
        return getKineticDefinition().getTorque();
    }

    /**
     * @return the stress a consumer receives at its current speed, or the most a source can generate
     */
    default float getAvailableSU() {
        return (getKineticDefinition().isSource() ? MAX_RPM : getKineticSpeed()) * getKineticTorque();
    }

    default float getRotationSpeedModifier(Direction direction) {
        return 1;
    }

    default Direction getRotationFacing() {
        var frontFacing = self().getFrontFacing();
        if (getKineticDefinition().isFrontRotation()) return frontFacing;
        return frontFacing.getAxis() == Direction.Axis.Y ? Direction.NORTH : frontFacing.getClockWise();
    }

    default boolean hasShaftTowards(Direction face) {
        return face.getAxis() == getRotationFacing().getAxis();
    }
}
