package com.gregtechceu.gtceu.common.data.machines;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.MachineBuilder;
import com.gregtechceu.gtceu.common.block.KineticMachineBlock;
import com.gregtechceu.gtceu.common.blockentity.KineticMachineBlockEntity;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.kinetic.ElectricGearBoxMachine;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;
import com.gregtechceu.gtceu.common.machine.kinetic.SimpleKineticElectricWorkableMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.KineticPartMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.simibubi.create.api.stress.BlockStressValues;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.*;
import static com.gregtechceu.gtceu.common.registry.GTRegistration.REGISTRATE;
import static com.gregtechceu.gtceu.utils.FormattingUtil.toEnglishName;

public class GTCreateMachines {

    public static final KineticMachineDefinition[] ELECTRIC_GEAR_BOX_2A = registerElectricGearBox(2, LOW_TIERS);
    public static final KineticMachineDefinition[] ELECTRIC_GEAR_BOX_8A = registerElectricGearBox(8, LOW_TIERS);
    public static final KineticMachineDefinition[] ELECTRIC_GEAR_BOX_16A = registerElectricGearBox(16, LOW_TIERS);
    public static final KineticMachineDefinition[] ELECTRIC_GEAR_BOX_32A = registerElectricGearBox(32, LOW_TIERS);
    public static final KineticMachineDefinition[] KINETIC_MIXER = registerSimpleKineticElectricMachine("kinetic_mixer",
            GTRecipeTypes.CREATE_MIXER_RECIPES, LOW_TIERS);
    public static final KineticMachineDefinition[] KINETIC_INPUT_BOX = registerTieredMachines("kinetic_input_box",
            (tier, id) -> new KineticMachineDefinition(id, false, GTValues.V[tier]).setFrontRotation(true),
            (holder, tier) -> new KineticPartMachine(holder, tier, IO.IN), (tier, builder) -> builder
                    .langValue("%s %s %s".formatted(VLVH[tier], toEnglishName("kinetic_input_box"), VLVT[tier]))
                    .rotationState(RotationState.ALL)
                    .blockProp(BlockBehaviour.Properties::dynamicShape)
                    .blockProp(BlockBehaviour.Properties::noOcclusion)
                    .abilities(PartAbility.INPUT_KINETIC)
                    .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                    .model(createSplitShaftTieredHullMachineModel(
                            GTCEu.id("block/machine/part/kinetic_input_box")))
                    .tooltips(
                            Component.translatable("gtceu.universal.tooltip.stress_in",
                                    FormattingUtil.formatNumbers(GTValues.V[tier]),
                                    FormattingUtil.formatNumbers(GTValues.V[tier] * 256L)),
                            Component.translatable("gtceu.machine.kinetic_input_box.tooltip"))
                    .register(),
            tiersBetween(ULV, EV));
    public static final KineticMachineDefinition[] KINETIC_OUTPUT_BOX = registerTieredMachines("kinetic_output_box",
            (tier, id) -> new KineticMachineDefinition(id, true, GTValues.V[tier]).setFrontRotation(true),
            (holder, tier) -> new KineticPartMachine(holder, tier, IO.OUT), (tier, builder) -> builder
                    .langValue("%s %s %s".formatted(VLVH[tier], toEnglishName("kinetic_output_box"), VLVT[tier]))
                    .rotationState(RotationState.ALL)
                    .blockProp(BlockBehaviour.Properties::dynamicShape)
                    .blockProp(BlockBehaviour.Properties::noOcclusion)
                    .abilities(PartAbility.OUTPUT_KINETIC)
                    .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                    .model(createSplitShaftTieredHullMachineModel(
                            GTCEu.id("block/machine/part/kinetic_output_box")))
                    .tooltips(
                            Component.translatable("gtceu.universal.tooltip.stress_out",
                                    FormattingUtil.formatNumbers(GTValues.V[tier]),
                                    FormattingUtil.formatNumbers(GTValues.V[tier] * 256L)),
                            Component.translatable("gtceu.machine.kinetic_output_box.tooltip"))
                    .register(),
            tiersBetween(ULV, EV));

    public static KineticMachineDefinition[] registerElectricGearBox(int maxAmps, int... tiers) {
        return registerTieredMachines("electric_gear_box_%sa".formatted(maxAmps),
                (tier, id) -> new KineticMachineDefinition(id, true, GTValues.V[tier]).setFrontRotation(true),
                (holder, tier) -> new ElectricGearBoxMachine(holder, tier, maxAmps), (tier, builder) -> builder
                        .langValue(
                                "%s %s %s".formatted(VLVH[tier], "Electric Gearbox %dA".formatted(maxAmps), VLVT[tier]))
                        .rotationState(RotationState.ALL)
                        .blockProp(BlockBehaviour.Properties::dynamicShape)
                        .blockProp(BlockBehaviour.Properties::noOcclusion)
                        .model(createSplitShaftTieredHullMachineModel(
                                GTCEu.id("block/machine/electric_gear_box_%sa".formatted(maxAmps))))
                        .tooltips(explosion())
                        .tooltips(
                                Component.translatable("gtceu.universal.tooltip.voltage_in",
                                        FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]),
                                Component.translatable("gtceu.universal.tooltip.amperage_in_till", maxAmps),
                                Component.translatable("gtceu.universal.tooltip.stress_out",
                                        FormattingUtil.formatNumbers(GTValues.V[tier]),
                                        FormattingUtil.formatNumbers(GTValues.V[tier] * 8L * maxAmps)))
                        .register(),
                tiers);
    }

    public static KineticMachineDefinition[] registerSimpleKineticElectricMachine(String name, GTRecipeType recipeType,
                                                                                  int... tiers) {
        return registerTieredMachines(name, (tier, id) -> new KineticMachineDefinition(id, false, GTValues.V[tier]),
                (holder, tier) -> new SimpleKineticElectricWorkableMachine(holder, tier, defaultTankSizeFunction),
                (tier, builder) -> builder
                        .langValue("%s %s %s".formatted(VLVH[tier], toEnglishName(name), VLVT[tier]))
                        .rotationState(RotationState.NON_Y_AXIS)
                        .editableUI(SimpleKineticElectricWorkableMachine.EDITABLE_UI_CREATOR
                                .apply(GTCEu.id(name), recipeType))
                        .blockProp(BlockBehaviour.Properties::dynamicShape)
                        .blockProp(BlockBehaviour.Properties::noOcclusion)
                        .recipeType(recipeType)
                        .recipeModifier(GTRecipeModifiers.KINETIC_STANDARD)
                        .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                        .model(createKineticWorkableTieredHullMachineModel(GTCEu.id("block/machines/" + name)))
                        .tooltips(workableKinetic(GTValues.V[tier], recipeType,
                                defaultTankSizeFunction.applyAsInt(tier), true))
                        .register(),
                tiers);
    }

    public static KineticMachineDefinition[] registerTieredMachines(String name,
                                                                    BiFunction<Integer, ResourceLocation, KineticMachineDefinition> definitionFactory,
                                                                    BiFunction<IMachineBlockEntity, Integer, MetaMachine> factory,
                                                                    BiFunction<Integer, MachineBuilder<KineticMachineDefinition>, KineticMachineDefinition> builder,
                                                                    int... tiers) {
        KineticMachineDefinition[] definitions = new KineticMachineDefinition[GTValues.TIER_COUNT];
        for (int tier : tiers) {
            var register = REGISTRATE.machine(GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_" + name,
                    id -> definitionFactory.apply(tier, id),
                    holder -> factory.apply(holder, tier),
                    KineticMachineBlock::new,
                    MetaMachineItem::new,
                    KineticMachineBlockEntity::create)
                    .tier(tier)
                    .hasBER(true)
                    .onBlockEntityRegister(KineticMachineBlockEntity::onBlockEntityRegister);
            definitions[tier] = builder.apply(tier, register);
        }
        return definitions;
    }

    public static Component[] workableKinetic(float torque, GTRecipeType recipeType, long tankCapacity,
                                              boolean input) {
        List<Component> tooltips = new ArrayList<>();
        tooltips.add(Component.translatable(
                input ? "gtceu.universal.tooltip.stress_in" : "gtceu.universal.tooltip.stress_out",
                FormattingUtil.formatNumbers(torque), FormattingUtil.formatNumbers(torque * 256f)));
        if (recipeType.getMaxInputs(FluidRecipeCapability.CAP) > 0 ||
                recipeType.getMaxOutputs(FluidRecipeCapability.CAP) > 0) {
            tooltips.add(Component.translatable("gtceu.universal.tooltip.fluid_storage_capacity",
                    FormattingUtil.formatNumbers(tankCapacity)));
        }
        return tooltips.toArray(Component[]::new);
    }

    public static void init() {
        BlockStressValues.IMPACTS.registerProvider(block -> {
            if (block instanceof IMachineBlock machineBlock &&
                    machineBlock.getDefinition() instanceof KineticMachineDefinition definition &&
                    !definition.isSource()) {
                return definition::getTorque;
            }
            return null;
        });

        BlockStressValues.CAPACITIES.registerProvider(block -> {
            if (block instanceof IMachineBlock machineBlock &&
                    machineBlock.getDefinition() instanceof KineticMachineDefinition definition &&
                    definition.isSource()) {
                return definition::getTorque;
            }
            return null;
        });
    }
}
