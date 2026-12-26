package com.gregtechceu.gtceu.data.lang;

import com.tterrag.registrate.providers.RegistrateLangProvider;

public class RecipeLogicLang {

    public static void init(RegistrateLangProvider provider) {
        initGenericLang(provider);
        initModifierLang(provider);
    }

    private static void initGenericLang(RegistrateLangProvider provider) {
        provider.add("gtceu.recipe_logic.setup_fail", "Failed to set up recipe: ");
        provider.add("gtceu.recipe_logic.recipe_waiting", "Recipe Waiting: ");

        provider.add("gtceu.recipe_logic.insufficient_fuel", "Insufficient Fuel");
        provider.add("gtceu.recipe_logic.insufficient_in", "Insufficient Inputs");
        provider.add("gtceu.recipe_logic.insufficient_out", "Insufficient Outputs");
        provider.add("gtceu.recipe_logic.condition_fails", "Condition Fails");
        provider.add("gtceu.recipe_logic.no_contents", "Recipe has no Contents");
        provider.add("gtceu.recipe_logic.no_capabilities", "Machine has no Capabilities");
        provider.add("gtceu.recipe_logic.layered_inputs", "Layer inputs aren't the only inputs in the machine.");
        provider.add("gtceu.recipe_logic.min_parallels", "Not enough inputs to start the parallelized recipe.");
        provider.add("gtceu.recipe_logic.every_n_ticks", "(needed every %s ticks)");
    }

    private static void initModifierLang(RegistrateLangProvider provider) {
        provider.add("gtceu.recipe_modifier.default_fail", "Recipe Modifier Fail");
        provider.add("gtceu.recipe_modifier.insufficient_voltage", "Voltage Tier Too Low");
        provider.add("gtceu.recipe_modifier.insufficient_kinetic_tier", "Kinetic Tier Too Low");
        provider.add("gtceu.recipe_modifier.mismatched_kinetic_rpm",
                "Kinetic Input Boxes must have identical RPM");
        provider.add("gtceu.recipe_modifier.insufficient_eu_to_start_recipe",
                "Insufficient Energy to Start the Recipe");
        provider.add("gtceu.recipe_modifier.insufficient_eu_to_start_fusion",
                "Insufficient Energy to Initiate Fusion Reaction");
        provider.add("gtceu.recipe_modifier.coil_temperature_too_low", "Coil Temperature Too Low");
        provider.add("gtceu.recipe_modifier.cant_perform_at_min_parallel_input",
                "Can't perform at min parallels, not enough inputs");
        provider.add("gtceu.recipe_modifier.cant_perform_at_min_parallel_energy",
                "Can't perform at min parallels, not enough input energy");
        provider.add("gtceu.recipe_modifier.cant_perform_at_min_parallel_output",
                "Can't perform at min parallels, not enough output space");
        provider.add("gtceu.recipe_modifier.no_rotor", "No Rotor in Rotor Holder");
        provider.add("gtceu.recipe_modifier.rotor_obstructed", "Rotor is Obstructed");
    }
}
