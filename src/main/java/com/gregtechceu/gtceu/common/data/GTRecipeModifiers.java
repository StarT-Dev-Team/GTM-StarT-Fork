package com.gregtechceu.gtceu.common.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.medicalcondition.MedicalCondition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.modifier.IdentifiedRecipeModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.capability.EnvironmentalHazardSavedData;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.KineticPartMachine;
import com.gregtechceu.gtceu.common.recipe.condition.EUToStartCondition;
import com.gregtechceu.gtceu.common.recipe.condition.RPMCondition;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import static com.gregtechceu.gtceu.api.recipe.OverclockingLogic.*;

public class GTRecipeModifiers {

    public static final List<String> ignoreModifiers = new ArrayList<>(
            List.of("default_environment_requirement", "oc_non_perfect", "consume_eu_to_start"));

    /**
     * Given an {@link OverclockingLogic}, creates a {@link RecipeModifier} designed for an {@link IOverclockMachine}
     */
    public static final Function<OverclockingLogic, RecipeModifier> ELECTRIC_OVERCLOCK = Util
            .memoize(logic -> (machine, recipe) -> {
                if (!(machine instanceof IOverclockMachine overclockMachine)) return ModifierFunction.IDENTITY;
                if (RecipeHelper.getRecipeEUtTier(recipe) > overclockMachine.getMaxOverclockTier()) {
                    return ModifierFunction
                            .cancel(Component.translatable("gtceu.recipe_modifier.insufficient_voltage"));
                }
                return logic.getModifier(machine, recipe, overclockMachine.getOverclockVoltage());
            });

    // Shortcuts for common OC logics
    public static final RecipeModifier OC_PERFECT = new IdentifiedRecipeModifier("oc_perfect",
            ELECTRIC_OVERCLOCK.apply(PERFECT_OVERCLOCK));
    public static final RecipeModifier OC_NON_PERFECT = new IdentifiedRecipeModifier("oc_non_perfect",
            ELECTRIC_OVERCLOCK.apply(NON_PERFECT_OVERCLOCK));
    public static final RecipeModifier OC_PERFECT_SUBTICK = new IdentifiedRecipeModifier("oc_perfect_subtick",
            ELECTRIC_OVERCLOCK.apply(PERFECT_OVERCLOCK_SUBTICK));
    public static final RecipeModifier OC_NON_PERFECT_SUBTICK = new IdentifiedRecipeModifier("oc_non_perfect_subtick",
            ELECTRIC_OVERCLOCK.apply(NON_PERFECT_OVERCLOCK_SUBTICK));

    public static final BiFunction<MedicalCondition, Integer, RecipeModifier> ENVIRONMENT_REQUIREMENT = Util
            .memoize((condition, maxAllowedStrength) -> (machine, recipe) -> {
                if (!ConfigHolder.INSTANCE.gameplay.environmentalHazards) return ModifierFunction.IDENTITY;
                if (!(machine.getLevel() instanceof ServerLevel serverLevel)) return ModifierFunction.NULL;

                EnvironmentalHazardSavedData data = EnvironmentalHazardSavedData.getOrCreate(serverLevel);
                BlockPos machinePos = machine.getPos();
                var zone = data.getZoneByContainedPosAndCondition(machinePos, condition);
                if (zone == null) return ModifierFunction.IDENTITY;

                float strength = zone.strength();
                if (strength > maxAllowedStrength) return ModifierFunction.NULL;

                int multiplier = (1 + (int) (strength * 5 / maxAllowedStrength));
                if (multiplier > 5) return ModifierFunction.NULL;

                return ModifierFunction.builder()
                        .durationMultiplier(multiplier)
                        .build();
            });

    public static final RecipeModifier DEFAULT_ENVIRONMENT_REQUIREMENT = new IdentifiedRecipeModifier(
            "default_environment_requirement", ENVIRONMENT_REQUIREMENT
                    .apply(GTMedicalConditions.CARBON_MONOXIDE_POISONING, 1000));

    public static final RecipeModifier PARALLEL_HATCH = new IdentifiedRecipeModifier("parallel_hatch",
            GTRecipeModifiers::hatchParallel);
    public static final RecipeModifier BATCH_MODE = new IdentifiedRecipeModifier("batch_mode",
            GTRecipeModifiers::batchMode);
    public static final RecipeModifier CRACKER_OVERCLOCK = new IdentifiedRecipeModifier("cracker_oc",
            GTRecipeModifiers::crackerOverclock);
    public static final RecipeModifier EBF_OVERCLOCK = new IdentifiedRecipeModifier("ebf_oc",
            GTRecipeModifiers::ebfOverclock);
    public static final RecipeModifier PYROLYSE_OVEN_OVERCLOCK = new IdentifiedRecipeModifier("pyrolyse_oven_oc",
            GTRecipeModifiers::pyrolyseOvenOverclock);
    public static final RecipeModifier MULTI_SMELTER_PARALLEL = new IdentifiedRecipeModifier("multi_smellter_parallel",
            GTRecipeModifiers::multiSmelterParallel);
    public static final RecipeModifier CHEMICAL_REACTOR_OVERCLOCK = new IdentifiedRecipeModifier("chemical_reactor_oc",
            GTRecipeModifiers::chemicalReactorOverclock);
    public static final RecipeModifier CONSUME_EU_TO_START = new IdentifiedRecipeModifier("consume_eu_to_start",
            GTRecipeModifiers::consumeEuToStart);
    public static final RecipeModifier FUSION_OVERCLOCK = new IdentifiedRecipeModifier("fusion_overclock",
            FusionReactorMachine::recipeModifier);
    public static final RecipeModifier KINETIC_RPM_SPEED = new IdentifiedRecipeModifier("kinetic_rpm_speed",
            GTRecipeModifiers::kineticRpmSpeed);
    public static final RecipeModifier KINETIC_SU_PARALLEL = new IdentifiedRecipeModifier("kinetic_su_parallel",
            GTRecipeModifiers::kineticSuParallel);
    public static final RecipeModifier KINETIC_STANDARD = new IdentifiedRecipeModifier("kinetic_standard",
            GTRecipeModifiers::kineticStandard);

    /**
     * Recipe Modifier for <b>Parallel Multiblock Machines</b> - can be used as a valid {@link RecipeModifier}
     * <p>
     * Looks for the Parallel Hatch on a Multiblock and attempts to parallelize the recipe up to the set amount
     * </p>
     *
     * @param machine an {@link IMultiController} machine
     * @param recipe  recipe
     * @return A {@link ModifierFunction} for the given Parallel Multiblock
     */
    public static @NotNull ModifierFunction hatchParallel(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (machine instanceof IMultiController controller && controller.isFormed()) {
            var hatch = controller.getParallelHatch();
            if (hatch.isEmpty()) return ModifierFunction.IDENTITY;

            var amounts = ParallelLogic.getParallelAmounts(machine, recipe, hatch.get().getCurrentParallel());
            if (amounts.input() < hatch.get().getMinimumParallel()) {
                return ModifierFunction
                        .cancel(Component.translatable("gtceu.recipe_modifier.cant_perform_at_min_parallel_input"));
            }
            if (amounts.tickInput() < hatch.get().getMinimumParallel()) {
                return ModifierFunction
                        .cancel(Component.translatable("gtceu.recipe_modifier.cant_perform_at_min_parallel_energy"));
            }
            if (amounts.output() < hatch.get().getMinimumParallel()) {
                return ModifierFunction
                        .cancel(Component.translatable("gtceu.recipe_modifier.cant_perform_at_min_parallel_output"));
            }

            var parallels = amounts.parallels();
            if (amounts.parallels() == 1) {
                return ModifierFunction.IDENTITY;
            }

            var baseOCs = 0;
            if (machine instanceof IOverclockMachine overclockMachine) {
                var EUt = RecipeHelper.getRealEUt(recipe).getTotalEU();
                var recipeTier = (int) GTUtil.getOCTierByVoltage(EUt);
                int maximumTier = overclockMachine.getMaxOverclockTier();
                var parallelTier = (int) GTUtil.getOCTierByVoltage(EUt * parallels);

                parallelTier = Math.min(parallelTier, maximumTier);
                baseOCs = parallelTier - recipeTier;
                if (recipeTier == GTValues.ULV) {
                    baseOCs--;
                }
            }

            return ModifierFunction.builder()
                    .modifyAllContents(ContentModifier.multiplier(parallels))
                    .eutMultiplier(parallels)
                    .parallels(parallels, GTParallelTypes.HATCH)
                    .addBaseOCs(baseOCs)
                    .build();
        }
        return ModifierFunction.IDENTITY;
    }

    public static @NotNull ModifierFunction batchMode(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (machine instanceof IMultiController controller && controller.isFormed() && controller.isBatchEnabled()) {
            if (recipe.duration < ConfigHolder.INSTANCE.machines.batchDuration) {
                int parallel = ConfigHolder.INSTANCE.machines.batchDuration / recipe.duration;
                parallel = ParallelLogic.getParallelAmountWithoutEU(machine, recipe, parallel);

                if (parallel == 0) return ModifierFunction.NULL;
                if (parallel == 1) return ModifierFunction.IDENTITY;

                return ModifierFunction.builder()
                        .inputModifier(ContentModifier.multiplier(parallel))
                        .outputModifier(ContentModifier.multiplier(parallel))
                        .durationMultiplier(parallel)
                        .parallels(parallel, GTParallelTypes.BATCH)
                        .build();
            }
        }
        return ModifierFunction.IDENTITY;
    }

    /**
     * Recipe Modifier for <b>Cracker Multiblocks</b> - can be used as a valid {@link RecipeModifier}
     * <p>
     * Recipe is OC'd via {@link OverclockingLogic#NON_PERFECT_OVERCLOCK_SUBTICK}.
     * Then, EUt is multiplied by {@code 1 - (0.1 × coilTier)}
     * </p>
     *
     * @param machine a {@link CoilWorkableElectricMultiblockMachine} used for Cracking
     * @param recipe  recipe
     * @return A {@link ModifierFunction} for the given Cracker
     */
    public static @NotNull ModifierFunction crackerOverclock(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }
        if (RecipeHelper.getRecipeEUtTier(recipe) > coilMachine.getTier()) return ModifierFunction.NULL;

        var oc = OverclockingLogic.NON_PERFECT_OVERCLOCK_SUBTICK.getModifier(machine, recipe,
                coilMachine.getOverclockVoltage());
        if (coilMachine.getCoilTier() > 0) {
            var coilModifier = ModifierFunction.builder()
                    .eutMultiplier(crackerEUtMultiplier(coilMachine.getCoilTier()))
                    .build();
            oc = oc.andThen(coilModifier);
        }
        return oc;
    }

    public static double crackerEUtMultiplier(int coilTier) {
        double discount = coilTier > 9 ? (0.9 + (coilTier - 9) * 0.025) : coilTier * 0.1;

        return Math.max(0.0001, 1.0 - discount);
    }

    /**
     * @return the temperature a blast furnace reaches with the given coil at the given voltage tier
     */
    public static int ebfMachineTemp(ICoilType coil, int tier) {
        return coil.getCoilTemperature() + (100 * Math.max(0, tier - GTValues.MV));
    }

    /**
     * Recipe Modifier for <b>Blast Furnace Multiblocks</b> - can be used as a valid {@link RecipeModifier}
     * <p>
     * Recipe is rejected if the required temperature is higher than the blast furnace's working temperature.
     * This working temperature is equal to {@code coilTemp + (100K × (voltageTier - MV))} for energy tiers over MV.
     * </p>
     * <p>
     * Recipe is OC'd via {@link OverclockingLogic#heatingCoilOC}.<br>
     * Then, EUt is multiplied by {@code 0.95×} for every {@code 900K} over the required temperature.
     * </p>
     *
     * @param machine a {@link CoilWorkableElectricMultiblockMachine} used for Blasting
     * @param recipe  recipe
     * @return A {@link ModifierFunction} for the given Blast Furnace
     */
    public static @NotNull ModifierFunction ebfOverclock(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }

        int blastFurnaceTemperature = ebfMachineTemp(coilMachine.getCoilType(), coilMachine.getTier());
        int recipeTemp = recipe.data.getInt("ebf_temp");
        if (!recipe.data.contains("ebf_temp") || recipeTemp > blastFurnaceTemperature) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.coil_temperature_too_low"));
        }

        if (RecipeHelper.getRecipeEUtTier(recipe) > coilMachine.getTier()) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.insufficient_voltage"));
        }

        var discount = ModifierFunction.builder()
                .eutMultiplier(getCoilEUtDiscount(recipeTemp, blastFurnaceTemperature))
                .build();

        OverclockingLogic logic = (p, v) -> OverclockingLogic.heatingCoilOC(p, v, recipeTemp, blastFurnaceTemperature);
        var oc = logic.getModifier(machine, recipe, coilMachine.getOverclockVoltage());

        return oc.compose(discount);
    }

    /**
     * Recipe Modifier for <b>Pyrolyse Oven Multiblocks</b> - can be used as a valid {@link RecipeModifier}
     * <p>
     * Recipe is OC'd via {@link OverclockingLogic#NON_PERFECT_OVERCLOCK_SUBTICK}.<br>
     * Then, duration is multiplied by {@code 1.333×} for Cupronickel Coils
     * or {@code 2 / (tier + 1)} for higher tiercoils.
     * </p>
     *
     * @param machine a {@link CoilWorkableElectricMultiblockMachine} used for Pyrolysis
     * @param recipe  recipe
     * @return A {@link ModifierFunction} for the given Pyrolyse Oven
     */
    public static @NotNull ModifierFunction pyrolyseOvenOverclock(@NotNull MetaMachine machine,
                                                                  @NotNull GTRecipe recipe) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }
        if (RecipeHelper.getRecipeEUtTier(recipe) > coilMachine.getTier()) return ModifierFunction.NULL;

        int tier = coilMachine.getCoilTier();
        double durationMultiplier = pyrolyseDurationMultiplier(tier); // 75% speed with cupro coils
        var durationModifier = ModifierFunction.builder()
                .durationMultiplier(durationMultiplier)
                .build();

        var oc = NON_PERFECT_OVERCLOCK_SUBTICK.getModifier(machine, recipe, coilMachine.getOverclockVoltage());
        return oc.andThen(durationModifier);
    }

    public static double pyrolyseDurationMultiplier(int coilTier) {
        return (coilTier == 0) ? (4.0 / 3.0) : (2.0 / (coilTier + 1));
    }

    /**
     * Recipe Modifier for <b>Multi Smelters</b> - can be used as a valid {@link RecipeModifier}
     * <p>
     * Modifies the recipe in the following order:
     * <ol>
     * <li>Calculates the maximum parallels as {@code 32 × coilLevel}</li>
     * <li>Finds the actual parallel amount that the smelter can do</li>
     * <li>Sets the recipe duration to {@code 128 × 2 × parallels / maxParallels}</li>
     * <li>Sets the recipe EUt to {@code (4 × maxParallels / (8 × coilDiscount))}</li>
     * <li>Applies {@link OverclockingLogic#NON_PERFECT_OVERCLOCK} to this modified recipe</li>
     * <li>Multiplies the recipe contents by the parallel amount</li>
     * </ol>
     * </p>
     *
     * @param machine a {@link CoilWorkableElectricMultiblockMachine} used for parallel smelting
     * @param recipe  recipe
     * @return A {@link ModifierFunction} for the given Multi Smelter
     */
    public static @NotNull ModifierFunction multiSmelterParallel(@NotNull MetaMachine machine,
                                                                 @NotNull GTRecipe recipe) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }

        int maxParallel = 32 * coilMachine.getCoilType().getLevel();
        int parallels = ParallelLogic.getParallelAmount(machine, recipe, maxParallel);
        if (parallels == 0) return ModifierFunction.NULL;

        int duration = (int) (128 * 2.0 * parallels / maxParallel);
        long eut = (long) (4L * maxParallel / (8.0 * coilMachine.getCoilType().getEnergyDiscount()));
        ModifierFunction baseModifier = r -> {
            var copy = r.copy();
            EURecipeCapability.putEUContent(copy.tickInputs, new EnergyStack(Math.max(1, eut)));
            copy.duration = Math.max(1, duration);
            return copy;
        };

        var recipeCopy = baseModifier.apply(recipe);
        assert recipeCopy != null;
        var ocModifier = NON_PERFECT_OVERCLOCK.getModifier(machine, recipeCopy, coilMachine.getOverclockVoltage());

        var parallelModifier = ModifierFunction.builder()
                .modifyAllContents(ContentModifier.multiplier(parallels))
                .parallels(parallels, GTParallelTypes.MULTI_SMELTER)
                .build();

        // apply subtick the overclocks after
        var recipeCopy2 = baseModifier.andThen(ocModifier).andThen(parallelModifier).apply(recipe);
        assert recipeCopy2 != null;
        var ocSubtickModifier = NON_PERFECT_OVERCLOCK_SUBTICK.getModifier(machine, recipeCopy2,
                coilMachine.getOverclockVoltage());
        return baseModifier.andThen(ocModifier).andThen(parallelModifier).andThen(ocSubtickModifier);
    }

    public static @NotNull ModifierFunction chemicalReactorOverclock(@NotNull MetaMachine machine,
                                                                     @NotNull GTRecipe recipe) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }

        if (RecipeHelper.getRecipeEUtTier(recipe) > coilMachine.getTier()) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.insufficient_voltage"));
        }

        int coilTier = coilMachine.getCoilTier();

        var durationModifier = ModifierFunction.builder()
                .durationMultiplier(chemicalReactorDurationMultiplier(coilTier))
                .build();

        return durationModifier
                .andThen(NON_PERFECT_OVERCLOCK_SUBTICK.getModifier(machine, durationModifier.apply(recipe),
                        coilMachine.getOverclockVoltage()))
                .andThen(ModifierFunction.builder().eutMultiplier(chemicalReactorEUtMultiplier(coilTier)).build());
    }

    public static double chemicalReactorDurationMultiplier(int coilTier) {
        return 1.0 / (0.75 + coilTier * 0.25);
    }

    public static double chemicalReactorEUtMultiplier(int coilTier) {
        return Math.max(0.0001, 1.0 - coilTier * 0.05);
    }

    public static @NotNull ModifierFunction consumeEuToStart(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        var euToStartConditions = recipe.conditions.stream()
                .filter(EUToStartCondition.class::isInstance)
                .map(EUToStartCondition.class::cast)
                .toList();

        if (euToStartConditions.isEmpty()) return ModifierFunction.IDENTITY;

        var recipeLogic = machine.getTraits().stream().filter(RecipeLogic.class::isInstance)
                .map(RecipeLogic.class::cast).findFirst();
        if (recipeLogic.isEmpty()) return ModifierFunction.IDENTITY; // should never happen

        if (!RecipeHelper.checkConditions(recipe, recipeLogic.get()).isSuccess()) {
            return ModifierFunction
                    .cancel(Component.translatable("gtceu.recipe_modifier.insufficient_eu_to_start_recipe"));
        }

        var energyToConsume = euToStartConditions.stream()
                .reduce(0L, (acc, condition) -> acc + condition.getEuToStart(), Long::sum);

        if (machine instanceof WorkableElectricMultiblockMachine multiblockMachine) {
            multiblockMachine.getEnergyContainer().removeEnergy(energyToConsume);
        } else {
            var toConsume = machine.getTraits().stream().filter(IEnergyContainer.class::isInstance)
                    .map(IEnergyContainer.class::cast)
                    .filter(energyContainer -> energyContainer.getEnergyCapacity() > energyToConsume)
                    .findFirst();
            if (toConsume.isEmpty()) {
                return ModifierFunction
                        .cancel(Component.translatable("gtceu.recipe_modifier.insufficient_eu_to_start_recipe"));
            }

            toConsume.get().removeEnergy(energyToConsume);
        }

        return ModifierFunction.IDENTITY;
    }

    public static float getReferenceRPM(@NotNull GTRecipe recipe) {
        var conditions = recipe.conditions;
        for (int i = 0; i < conditions.size(); i++) {
            if (conditions.get(i) instanceof RPMCondition rpmCondition && !rpmCondition.isReverse() &&
                    rpmCondition.getRpm() > 0f) {
                return rpmCondition.getRpm();
            }
        }
        return 64.0f;
    }

    /**
     * @param tier the tier of the machine, or of the highest tier Kinetic Input Box for multiblocks.
     *             {@code -1} if there is no kinetic input
     */
    public record KineticInputInfo(float rpm, float totalTorque, float availableSU, int tier, boolean mismatched) {

        public static final KineticInputInfo EMPTY = new KineticInputInfo(0f, 0f, 0f, -1, false);
        public static final KineticInputInfo MISMATCHED = new KineticInputInfo(0f, 0f, 0f, -1, true);
    }

    public static KineticInputInfo getKineticInputInfo(@NotNull MetaMachine machine) {
        if (machine instanceof IKineticMachine kineticMachine) {
            float rpm = Math.min(256.0f, kineticMachine.getKineticSpeed());
            boolean isInput = !kineticMachine.getKineticDefinition().isSource();
            return new KineticInputInfo(rpm, isInput ? kineticMachine.getKineticTorque() : 0f,
                    isInput ? kineticMachine.getAvailableSU() : 0f, machine.getDefinition().getTier(), false);
        }

        if (machine instanceof IMultiController controller && controller.isFormed()) {
            var parts = controller.getParts();
            float expectedRpm = -1f;
            float totalTorque = 0f;
            float totalSU = 0f;
            int tier = -1;
            for (int i = 0; i < parts.size(); i++) {
                if (parts.get(i) instanceof KineticPartMachine part &&
                        part.getStressTrait().getHandlerIO() == IO.IN) {
                    float speed = part.getKineticSpeed();
                    if (expectedRpm < 0f) {
                        expectedRpm = speed;
                    } else if (Math.abs(speed - expectedRpm) > 1e-3f) {
                        return KineticInputInfo.MISMATCHED;
                    }
                    if (speed > 0f) totalTorque += part.getKineticTorque();
                    totalSU += part.getAvailableSU();
                    tier = Math.max(tier, part.getTier());
                }
            }

            return new KineticInputInfo(Mth.clamp(expectedRpm, 0f, 256.0f), totalTorque, totalSU, tier, false);
        }

        return KineticInputInfo.EMPTY;
    }

    /**
     * @return a cancelling modifier if the recipe can't run with this kinetic input no matter its speed,
     *         {@code null} otherwise
     */
    private static @Nullable ModifierFunction checkKineticInput(@NotNull KineticInputInfo info,
                                                                @NotNull GTRecipe recipe) {
        if (info.mismatched()) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.mismatched_kinetic_rpm"));
        }

        // An earlier modifier may have already multiplied the stress by its parallels
        float stressPerRecipe = RecipeHelper.getInputStress(recipe) / Math.max(1, recipe.parallels);
        if (info.tier() >= 0 && GTUtil.getTierByStress(stressPerRecipe) > info.tier()) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.insufficient_kinetic_tier"));
        }
        return null;
    }

    public static @NotNull ModifierFunction kineticRpmSpeed(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        KineticInputInfo info = getKineticInputInfo(machine);
        ModifierFunction failure = checkKineticInput(info, recipe);
        if (failure != null) return failure;

        if (info.rpm() <= 0f) return ModifierFunction.IDENTITY;

        float refRPM = getReferenceRPM(recipe);
        double speedFactor = info.rpm() / refRPM;
        float recipeStress = RecipeHelper.getInputStress(recipe);
        if (recipeStress > 0f && info.availableSU() > 0f) {
            speedFactor = Math.min(speedFactor, info.availableSU() / recipeStress);
        }

        if (speedFactor <= 0.0 || Math.abs(speedFactor - 1.0) < 1e-4) {
            return ModifierFunction.IDENTITY;
        }

        return ModifierFunction.builder()
                .durationMultiplier(1.0 / speedFactor)
                .build();
    }

    public static @NotNull ModifierFunction kineticSuParallel(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        float recipeStress = RecipeHelper.getInputStress(recipe);
        if (recipeStress <= 0f) return ModifierFunction.IDENTITY;

        KineticInputInfo info = getKineticInputInfo(machine);
        ModifierFunction failure = checkKineticInput(info, recipe);
        if (failure != null) return failure;

        float refRPM = getReferenceRPM(recipe);
        float baseSU = info.totalTorque() * refRPM;
        int maxParallels = Math.max(1, (int) Math.floor(baseSU / recipeStress));
        if (maxParallels <= 1) return ModifierFunction.IDENTITY;

        int parallels = ParallelLogic.getParallelAmount(machine, recipe, maxParallels);
        if (parallels <= 1) return ModifierFunction.IDENTITY;

        return ModifierFunction.builder()
                .modifyAllContents(ContentModifier.multiplier(parallels))
                .parallels(parallels, GTParallelTypes.KINETIC)
                .build();
    }

    public static @NotNull ModifierFunction kineticStandard(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        float recipeStress = RecipeHelper.getInputStress(recipe);
        if (recipeStress <= 0f) return OC_NON_PERFECT.getModifier(machine, recipe);

        KineticInputInfo info = getKineticInputInfo(machine);
        ModifierFunction failure = checkKineticInput(info, recipe);
        if (failure != null) return failure;

        if (info.rpm() <= 0f || info.availableSU() < recipeStress) {
            return ModifierFunction.IDENTITY;
        }

        float refRPM = getReferenceRPM(recipe);
        float baseSU = info.totalTorque() * refRPM;
        int maxParallels = Math.max(1, (int) Math.floor(baseSU / recipeStress));
        int parallels = maxParallels > 1 ? ParallelLogic.getParallelAmount(machine, recipe, maxParallels) : 1;
        if (parallels < 1) parallels = 1;

        double speedFactor = Math.min(info.rpm() / refRPM, info.availableSU() / (recipeStress * parallels));
        double durationMultiplier = speedFactor > 0.0 ? 1.0 / speedFactor : 1.0;

        if (parallels == 1 && Math.abs(durationMultiplier - 1.0) < 1e-4) {
            return ModifierFunction.IDENTITY;
        }

        var builder = ModifierFunction.builder()
                .durationMultiplier(durationMultiplier);

        if (parallels > 1) {
            builder.modifyAllContents(ContentModifier.multiplier(parallels))
                    .parallels(parallels, GTParallelTypes.KINETIC);
        }

        return builder.build();
    }

    public static void addToIgnoreList(String ignoreId) {
        ignoreModifiers.add(ignoreId);
    }
}
