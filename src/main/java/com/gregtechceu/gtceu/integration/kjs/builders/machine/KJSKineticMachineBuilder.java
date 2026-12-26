package com.gregtechceu.gtceu.integration.kjs.builders.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.MachineBuilder;
import com.gregtechceu.gtceu.common.block.KineticMachineBlock;
import com.gregtechceu.gtceu.common.blockentity.KineticMachineBlockEntity;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;
import com.gregtechceu.gtceu.common.machine.kinetic.SimpleKineticElectricWorkableMachine;
import com.gregtechceu.gtceu.common.registry.GTRegistration;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2FloatFunction;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createKineticWorkableTieredHullMachineModel;
import static com.gregtechceu.gtceu.utils.FormattingUtil.toEnglishName;

public class KJSKineticMachineBuilder extends KJSTieredMachineBuilder {

    private Int2FloatFunction torqueFunction = tier -> GTValues.V[tier];

    public KJSKineticMachineBuilder(ResourceLocation id) {
        super(id, SimpleKineticElectricWorkableMachine::new, SimpleTieredMachine.EDITABLE_UI_CREATOR, false);
        this.tiers = GTMachineUtils.LOW_TIERS;
    }

    public KJSKineticMachineBuilder torque(float torque) {
        this.torqueFunction = tier -> torque;
        return this;
    }

    public KJSKineticMachineBuilder torqueFunction(Int2FloatFunction torqueFunction) {
        this.torqueFunction = torqueFunction;
        return this;
    }

    @Override
    public @Nullable MachineDefinition[] register() {
        Preconditions.checkNotNull(tiers, "Tiers can't be null!");
        Preconditions.checkArgument(tiers.length > 0, "tiers must have at least one tier!");
        Preconditions.checkNotNull(machine, "You must set a machine creation function!");
        Preconditions.checkNotNull(definition, "You must set a definition function!");
        MachineDefinition[] definitions = new KineticMachineDefinition[TIER_COUNT];
        for (final int tier : tiers) {
            String tierName = VN[tier].toLowerCase(Locale.ROOT);
            float torque = this.torqueFunction.get(tier);
            MachineBuilder<KineticMachineDefinition> builder = new MachineBuilder<>(
                    GTRegistration.REGISTRATE,
                    String.format("%s_%s", tierName, this.id.getPath()),
                    defId -> new KineticMachineDefinition(defId, this.isGenerator, torque),
                    holder -> machine.create(holder, tier, tankScalingFunction),
                    KineticMachineBlock::new,
                    MetaMachineItem::new,
                    KineticMachineBlockEntity::create);

            builder.langValue("%s %s %s".formatted(VLVH[tier], toEnglishName(this.id.getPath()), VLVT[tier]))
                    .tier(tier)
                    .hasBER(true)
                    .rotationState(RotationState.NON_Y_AXIS)
                    .blockProp(BlockBehaviour.Properties::dynamicShape)
                    .blockProp(BlockBehaviour.Properties::noOcclusion)
                    .recipeModifier(GTRecipeModifiers.KINETIC_STANDARD)
                    .onBlockEntityRegister(KineticMachineBlockEntity::onBlockEntityRegister);

            if (this.addDefaultModel) {
                builder.modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                        .model(createKineticWorkableTieredHullMachineModel(id.withPrefix("block/machines/")));
            }

            this.definition.apply(tier, builder);

            if (builder.recipeTypes().length > 0) {
                GTRecipeType recipeType = builder.recipeTypes()[0];
                if (this.editableUI != null && builder.editableUI() == null) {
                    builder.editableUI(this.editableUI.apply(this.id, recipeType));
                }
                if (tankScalingFunction != null && addDefaultTooltips) {
                    builder.tooltips(GTMachineUtils.explosion());
                    builder.tooltips(
                            GTMachineUtils.workableTiered(tier, GTValues.V[tier], GTValues.V[tier] * 64, recipeType,
                                    tankScalingFunction.applyAsInt(tier), !isGenerator));
                    if (isGenerator) {
                        builder.tooltips(Component.translatable("gtceu.universal.tooltip.stress_out",
                                FormattingUtil.formatNumbers(torque),
                                FormattingUtil.formatNumbers(torque * 256f)));
                    } else {
                        builder.tooltips(Component.translatable("gtceu.universal.tooltip.stress_in",
                                FormattingUtil.formatNumbers(torque),
                                FormattingUtil.formatNumbers(torque * 256f)));
                    }
                }
            }

            this.builders[tier] = builder;
            definitions[tier] = builder.register();
        }
        return value = definitions;
    }
}
