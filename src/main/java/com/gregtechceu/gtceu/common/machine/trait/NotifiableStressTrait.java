package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.StressRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public class NotifiableStressTrait extends NotifiableRecipeHandlerTrait<Float> implements ICapabilityTrait {

    @Getter
    public final IO handlerIO;
    @Getter
    public final IO capabilityIO;

    public NotifiableStressTrait(MetaMachine machine, IO handlerIO, IO capabilityIO) {
        super(machine);
        this.handlerIO = handlerIO;
        this.capabilityIO = capabilityIO;
    }

    @Override
    public List<Float> handleRecipeInner(IO io, GTRecipe recipe, List<Float> left, boolean simulate) {
        if (machine instanceof IKineticMachine kineticMachine &&
                machine.getDefinition() instanceof KineticMachineDefinition kineticDefinition) {
            float sum = 0f;
            for (int i = 0; i < left.size(); i++) {
                sum += left.get(i);
            }
            if (io == IO.IN && !kineticDefinition.isSource()) {
                float capacity = kineticMachine.getAvailableSU();
                if (capacity > 0) {
                    sum = sum - capacity;
                }
            } else if (io == IO.OUT && kineticDefinition.isSource()) {
                if (sum > 0) {
                    sum = sum - kineticMachine.getKineticHolder().scheduleWorking(sum, simulate, 2);
                }
            }
            return sum <= 0 ? null : Collections.singletonList(sum);
        }
        return left;
    }

    @Override
    public @NotNull List<Object> getContents() {
        return Collections.singletonList((float) getTotalContentAmount());
    }

    @Override
    public double getTotalContentAmount() {
        if (machine instanceof IKineticMachine kineticMachine) {
            return kineticMachine.getAvailableSU();
        }
        return 0;
    }

    @Override
    public RecipeCapability<Float> getCapability() {
        return StressRecipeCapability.CAP;
    }
}
