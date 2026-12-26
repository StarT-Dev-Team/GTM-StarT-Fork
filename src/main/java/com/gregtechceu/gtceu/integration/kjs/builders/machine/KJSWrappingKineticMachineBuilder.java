package com.gregtechceu.gtceu.integration.kjs.builders.machine;

import net.minecraft.resources.ResourceLocation;

import it.unimi.dsi.fastutil.ints.Int2FloatFunction;

@SuppressWarnings("unused")
public class KJSWrappingKineticMachineBuilder extends KJSWrappingTieredMachineBuilder {

    private final KJSKineticMachineBuilder kineticBuilder;

    public KJSWrappingKineticMachineBuilder(ResourceLocation id, KJSKineticMachineBuilder kineticBuilder) {
        super(id, kineticBuilder);
        this.kineticBuilder = kineticBuilder;
    }

    public KJSWrappingKineticMachineBuilder torque(float torque) {
        kineticBuilder.torque(torque);
        return this;
    }

    public KJSWrappingKineticMachineBuilder torqueFunction(Int2FloatFunction torqueFunction) {
        kineticBuilder.torqueFunction(torqueFunction);
        return this;
    }
}
