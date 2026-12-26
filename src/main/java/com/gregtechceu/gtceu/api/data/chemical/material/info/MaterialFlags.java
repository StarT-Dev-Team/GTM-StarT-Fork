package com.gregtechceu.gtceu.api.data.chemical.material.info;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.IMaterialProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class MaterialFlags {

    private final Set<MaterialFlag> flags = new HashSet<>();

    public MaterialFlags addFlags(MaterialFlag... flags) {
        this.flags.addAll(Arrays.asList(flags));
        this.addNecessaryFlags();
        return this;
    }

    public void addNecessaryFlags() {
        flags.addAll(flags.stream()
                .map(MaterialFlag::findNecessaryFlags)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet()));
    }

    public Set<PropertyKey<IMaterialProperty>> getNecessaryProperties() {
        return flags.stream()
                .map(MaterialFlag::findNecessaryProperties)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    public boolean verifyFlags(Material material) {
        return flags.stream().allMatch(f -> f.verifyFlagExperimental(material));
    }

    public void verify(Material material) {
        Set<MaterialFlag> newFlags = flags.stream()
                .map(f -> f.verifyFlag(material))
                .flatMap(Collection::stream)
                .filter(f -> !flags.contains(f))
                .collect(Collectors.toSet());

        if (!newFlags.isEmpty()) {
            GTCEu.LOGGER.warn("[Constraint Testing] Verify had to add flags to material {}: {}",
                    material.getUnlocalizedName(), newFlags);
        }

        flags.addAll(newFlags);
    }

    public boolean hasFlag(MaterialFlag flag) {
        return flags.contains(flag);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        flags.forEach(f -> sb.append(f.toString()).append("\n"));
        return sb.toString();
    }

    /////////////////
    // GENERIC //
    /////////////////

    /**
     * Add to material to disable it's unification fully
     */
    @Deprecated
    public static final MaterialFlag NO_UNIFICATION = new MaterialFlag.Builder("no_unification").build();

    public static final MaterialFlag DISABLE_MATERIAL_RECIPES = new MaterialFlag.Builder("disable_material_recipes")
            .build();
    /**
     * Enables electrolyzer decomposition recipe generation
     */
    public static final MaterialFlag DECOMPOSITION_BY_ELECTROLYZING = new MaterialFlag.Builder(
            "decomposition_by_electrolyzing").build();

    /**
     * Enables centrifuge decomposition recipe generation
     */
    public static final MaterialFlag DECOMPOSITION_BY_CENTRIFUGING = new MaterialFlag.Builder(
            "decomposition_by_centrifuging").build();

    /**
     * Disables decomposition recipe generation for this material
     */
    public static final MaterialFlag DISABLE_DECOMPOSITION = new MaterialFlag.Builder("disable_decomposition").build();

    /**
     * Add to material if it is some kind of explosive
     */
    public static final MaterialFlag EXPLOSIVE = new MaterialFlag.Builder("explosive").build();

    /**
     * Add to material if it is some kind of flammable
     */
    public static final MaterialFlag FLAMMABLE = new MaterialFlag.Builder("flammable").build();

    /**
     * Add to material if it is some kind of sticky
     */
    public static final MaterialFlag STICKY = new MaterialFlag.Builder("sticky").build();

    /**
     * Add to material if it is some kind of phosphorescent
     */
    public static final MaterialFlag PHOSPHORESCENT = new MaterialFlag.Builder("phosphorescent").build();

    /**
     * Add to material if it is fire resistant
     */
    public static final MaterialFlag FIRE_RESISTANT = new MaterialFlag.Builder("fire_resistant").build();

    //////////////////
    // DUST //
    //////////////////

    /**
     * Generate a plate for this material
     * If it's dust material, dust compressor recipe into plate will be generated
     * If it's metal material, bending machine recipes will be generated
     * If block is found, cutting machine recipe will be also generated
     */
    public static final MaterialFlag GENERATE_PLATE = new MaterialFlag.Builder("generate_plate")
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_DENSE = new MaterialFlag.Builder("generate_dense")
            .requireFlag(GENERATE_PLATE)
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_ROD = new MaterialFlag.Builder("generate_rod")
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_BOLT_SCREW = new MaterialFlag.Builder("generate_bolt_screw")
            .requireFlag(GENERATE_ROD)
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_FRAME = new MaterialFlag.Builder("generate_frame")
            .requireFlag(GENERATE_ROD)
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_GEAR = new MaterialFlag.Builder("generate_gear")
            .requireAllFlags(GENERATE_PLATE, GENERATE_ROD)
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag GENERATE_LONG_ROD = new MaterialFlag.Builder("generate_long_rod")
            .requireFlag(GENERATE_ROD)
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag FORCE_GENERATE_BLOCK = new MaterialFlag.Builder("force_generate_block")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * This will prevent material from creating Shapeless recipes for dust to block and vice versa
     * Also preventing extruding and alloy smelting recipes via SHAPE_EXTRUDING/MOLD_BLOCK
     */
    public static final MaterialFlag EXCLUDE_BLOCK_CRAFTING_RECIPES = new MaterialFlag.Builder(
            "exclude_block_crafting_recipes")
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag EXCLUDE_PLATE_COMPRESSOR_RECIPE = new MaterialFlag.Builder(
            "exclude_plate_compressor_recipe")
            .requireFlag(GENERATE_PLATE)
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * This will prevent material from creating Shapeless recipes for dust to block and vice versa
     */
    public static final MaterialFlag EXCLUDE_BLOCK_CRAFTING_BY_HAND_RECIPES = new MaterialFlag.Builder(
            "exclude_block_crafting_by_hand_recipes")
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag MORTAR_GRINDABLE = new MaterialFlag.Builder("mortar_grindable")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * Add to material if it cannot be worked by any other means, than smashing or smelting. This is used for coated
     * Materials.
     */
    public static final MaterialFlag NO_WORKING = new MaterialFlag.Builder("no_working")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * Add to material if it cannot be used for regular Metal working techniques since it is not possible to bend it.
     */
    public static final MaterialFlag NO_SMASHING = new MaterialFlag.Builder("no_smashing")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * Add to material if it's impossible to smelt it
     */
    public static final MaterialFlag NO_SMELTING = new MaterialFlag.Builder("no_smelting")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * Add to material if it's impossible to smelt it from an ore.
     */
    public static final MaterialFlag NO_ORE_SMELTING = new MaterialFlag.Builder("no_ore_smelting")
            .requireProp(PropertyKey.DUST)
            .build();

    /**
     * Add to a material to disable creating an ore processing tab.
     */
    public static final MaterialFlag NO_ORE_PROCESSING_TAB = new MaterialFlag.Builder("no_ore_processing_tab")
            .requireProp(PropertyKey.ORE)
            .build();

    /**
     * Add this to your Material if you want to have its Ore Calcite heated in a Blast Furnace for more output. Already
     * listed are:
     * Iron, Pyrite, PigIron, WroughtIron.
     */
    public static final MaterialFlag BLAST_FURNACE_CALCITE_DOUBLE = new MaterialFlag.Builder(
            "blast_furnace_calcite_double")
            .requireProp(PropertyKey.DUST)
            .build();

    public static final MaterialFlag BLAST_FURNACE_CALCITE_TRIPLE = new MaterialFlag.Builder(
            "blast_furnace_calcite_triple")
            .requireProp(PropertyKey.DUST)
            .build();

    // GCYM
    /**
     * Use to disable alloy blast recipes from generating
     */
    public static final MaterialFlag DISABLE_ALLOY_BLAST = new MaterialFlag.Builder("disable_alloy_blast")
            .requireAllProps(PropertyKey.BLAST, PropertyKey.FLUID)
            .build();

    /**
     * Use to disable everything related to alloy blasting
     */
    public static final MaterialFlag DISABLE_ALLOY_PROPERTY = new MaterialFlag.Builder("disable_alloy_property")
            .requireAllProps(PropertyKey.BLAST, PropertyKey.FLUID)
            .requireFlag(DISABLE_ALLOY_BLAST)
            .build();

    /////////////////
    // FLUID //
    /////////////////

    public static final MaterialFlag SOLDER_MATERIAL = new MaterialFlag.Builder("solder_material")
            .requireProp(PropertyKey.FLUID)
            .build();

    public static final MaterialFlag SOLDER_MATERIAL_BAD = new MaterialFlag.Builder("solder_material_bad")
            .requireProp(PropertyKey.FLUID)
            .build();

    public static final MaterialFlag SOLDER_MATERIAL_GOOD = new MaterialFlag.Builder("solder_material_good")
            .requireProp(PropertyKey.FLUID)
            .build();

    /////////////////
    // INGOT | GEM //
    /////////////////

    public static final MaterialFlag GENERATE_FOIL = new MaterialFlag.Builder("generate_foil")
            .requireFlag(GENERATE_PLATE)
            .requireAnyProps(PropertyKey.INGOT, PropertyKey.GEM)
            .build();

    /////////////////
    // INGOT //
    /////////////////

    public static final MaterialFlag GENERATE_RING = new MaterialFlag.Builder("generate_ring")
            .requireFlag(GENERATE_ROD)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_SPRING = new MaterialFlag.Builder("generate_spring")
            .requireFlag(GENERATE_LONG_ROD)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_SPRING_SMALL = new MaterialFlag.Builder("generate_spring_small")
            .requireFlag(GENERATE_ROD)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_SMALL_GEAR = new MaterialFlag.Builder("generate_small_gear")
            .requireAllFlags(GENERATE_PLATE, GENERATE_ROD)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_FINE_WIRE = new MaterialFlag.Builder("generate_fine_wire")
            .requireFlag(GENERATE_FOIL)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_ROTOR = new MaterialFlag.Builder("generate_rotor")
            .requireAllFlags(GENERATE_BOLT_SCREW, GENERATE_RING, GENERATE_PLATE)
            .requireProp(PropertyKey.INGOT)
            .build();

    public static final MaterialFlag GENERATE_ROUND = new MaterialFlag.Builder("generate_round")
            .requireProp(PropertyKey.INGOT)
            .build();

    /**
     * Add this to your Material if it is a magnetized form of another Material.
     */
    public static final MaterialFlag IS_MAGNETIC = new MaterialFlag.Builder("is_magnetic")
            .requireProp(PropertyKey.INGOT)
            .build();

    /////////////////
    // GEM //
    /////////////////

    /**
     * If this material can be crystallized.
     */
    public static final MaterialFlag CRYSTALLIZABLE = new MaterialFlag.Builder("crystallizable")
            .requireProp(PropertyKey.GEM)
            .build();

    public static final MaterialFlag GENERATE_LENS = new MaterialFlag.Builder("generate_lens")
            .requireFlag(GENERATE_PLATE)
            .requireProp(PropertyKey.GEM)
            .build();

    /////////////////
    // ORE //
    /////////////////

    public static final MaterialFlag HIGH_SIFTER_OUTPUT = new MaterialFlag.Builder("high_sifter_output")
            .requireAllProps(PropertyKey.GEM, PropertyKey.ORE)
            .build();
}
