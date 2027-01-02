package com.gregtechceu.gtceu.data.recipe.generated;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.MarkerMaterials;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ArmorProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import com.tterrag.registrate.util.entry.ItemEntry;
import it.unimi.dsi.fastutil.ints.Int2ReferenceArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.api.item.tool.GTToolType.*;

public final class ToolRecipeHandler {

    public static final Int2ReferenceMap<ItemEntry<? extends Item>> powerUnitItems = new Int2ReferenceArrayMap<>(
            GTValues.tiersBetween(GTValues.LV, GTValues.IV),
            new ItemEntry[] { GTItems.POWER_UNIT_LV, GTItems.POWER_UNIT_MV, GTItems.POWER_UNIT_HV,
                    GTItems.POWER_UNIT_EV, GTItems.POWER_UNIT_IV });

    private ToolRecipeHandler() {}

    public static void run(@NotNull Consumer<FinishedRecipe> provider, @NotNull Material material) {
        ToolProperty toolProperty = material.getProperty(PropertyKey.TOOL);
        if (toolProperty != null) {
            processTool(provider, toolProperty, material);
            processElectricTool(provider, toolProperty, material);
        }

        ArmorProperty armorProperty = material.getProperty(PropertyKey.ARMOR);
        if (armorProperty != null) {
            processArmor(provider, material);
        }
    }

    private static void processTool(@NotNull Consumer<FinishedRecipe> provider, @NotNull ToolProperty property,
                                    @NotNull Material material) {
        ItemStack stick = new ItemStack(Items.STICK);
        MaterialEntry ingot = new MaterialEntry(material.hasProperty(PropertyKey.GEM) ? TagPrefix.gem : TagPrefix.ingot,
                material);

        if (property.hasType(MORTAR)) {
            addToolRecipe(provider, material, MORTAR, false,
                    " I ", "SIS", "SSS",
                    'I', ingot,
                    'S', new ItemStack(Blocks.STONE));
        }

        if (property.hasType(SOFT_MALLET)) {
            addToolRecipe(provider, material, SOFT_MALLET, true,
                    "II ", "IIS", "II ",
                    'I', material.hasProperty(PropertyKey.WOOD) ? ItemTags.PLANKS : ingot,
                    'S', stick);
        }

        if (material.equals(GTMaterials.Flint)) return;

        if (!material.shouldGenerateRecipesFor(plate)) {
            return;
        }

        List<GTToolType> plateTools = new ArrayList<>(List.of(MINING_HAMMER, SPADE, SAW, AXE, HOE, PICKAXE, SCYTHE,
                SHOVEL, SWORD, HARD_HAMMER, FILE, KNIFE, WRENCH, BUTCHERY_KNIFE, WIRE_CUTTER));
        List<GTToolType> rodTools = new ArrayList<>(List.of(BUTCHERY_KNIFE, WIRE_CUTTER, SCREWDRIVER, CROWBAR));

        if (material.hasFlag(GENERATE_PLATE)) {
            MaterialEntry plate = new MaterialEntry(TagPrefix.plate, material);

            if (property.hasType(PLUNGER)) {
                addToolRecipe(provider, material, PLUNGER, true,
                        "xPP", " SP", "S f",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(MINING_HAMMER)) {
                addToolRecipe(provider, material, MINING_HAMMER, true,
                        "PPf", "PPS", "PPh",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(SPADE)) {
                addToolRecipe(provider, material, SPADE, false,
                        "fPh", "PSP", " S ",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(SAW)) {
                addToolRecipe(provider, material, SAW, false,
                        "PPS", "fhS",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(AXE)) {
                addToolRecipe(provider, material, AXE, false,
                        "PIh", "PS ", "fS ",
                        'P', plate,
                        'I', ingot,
                        'S', stick);
            }

            if (property.hasType(HOE)) {
                addToolRecipe(provider, material, HOE, false,
                        "PIh", "fS ", " S ",
                        'P', plate,
                        'I', ingot,
                        'S', stick);
            }

            if (property.hasType(PICKAXE)) {
                addToolRecipe(provider, material, PICKAXE, false,
                        "PII", "fSh", " S ",
                        'P', plate,
                        'I', ingot,
                        'S', stick);
            }

            if (property.hasType(SCYTHE)) {
                addToolRecipe(provider, material, SCYTHE, false,
                        "PPI", "fSh", " S ",
                        'P', plate,
                        'I', ingot,
                        'S', stick);
            }

            if (property.hasType(SHOVEL)) {
                addToolRecipe(provider, material, SHOVEL, false,
                        "fPh", " S ", " S ",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(SWORD)) {
                addToolRecipe(provider, material, SWORD, false,
                        " P ", "fPh", " S ",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(HARD_HAMMER)) {
                addToolRecipe(provider, material, HARD_HAMMER, true,
                        "II ", "IIS", "II ",
                        'I', ingot,
                        'S', stick);
            }

            if (property.hasType(FILE)) {
                addToolRecipe(provider, material, FILE, true,
                        " P ", " P ", " S ",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(KNIFE)) {
                addToolRecipe(provider, material, KNIFE, false,
                        "fPh", " S ",
                        'P', plate,
                        'S', stick);
            }

            if (property.hasType(WRENCH)) {
                addToolRecipe(provider, material, WRENCH, false,
                        "PhP", " P ", " P ",
                        'P', plate);
            }
        } else {
            List<String> missingTools = Arrays.stream(property.getTypes())
                    .filter(plateTools::contains)
                    .map(t -> t.name)
                    .toList();

            if (!missingTools.isEmpty()) GTCEu.LOGGER.info("Did not find plate for {}, skipping recipes for {}",
                    material.getName(), String.join(", ", missingTools));
        }

        if (material.hasFlag(GENERATE_ROD)) {
            MaterialEntry rod = new MaterialEntry(TagPrefix.rod, material);

            if (material.hasFlag(GENERATE_PLATE)) {
                MaterialEntry plate = new MaterialEntry(TagPrefix.plate, material);

                if (property.hasType(BUTCHERY_KNIFE)) {
                    addToolRecipe(provider, material, BUTCHERY_KNIFE, false,
                            "PPf", "PP ", "Sh ",
                            'P', plate,
                            'S', rod);
                }

                if (property.hasType(WIRE_CUTTER)) {
                    if (material.hasFlag(GENERATE_BOLT_SCREW)) {
                        addToolRecipe(provider, material, WIRE_CUTTER, false,
                                "PfP", "hPd", "STS",
                                'P', plate,
                                'T', new MaterialEntry(TagPrefix.screw, material),
                                'S', rod);
                    } else {
                        GTCEu.LOGGER.info("Did not find screw for {}, skipping wirecutter recipe", material.getName());
                    }
                }
            }

            if (property.hasType(SCREWDRIVER)) {
                addToolRecipe(provider, material, SCREWDRIVER, true,
                        " fS", " Sh", "W  ",
                        'S', rod,
                        'W', stick);
            }

            if (property.hasType(CROWBAR)) {
                addDyeableToolRecipe(provider, material, CROWBAR, true,
                        "hDS", "DSD", "SDf",
                        'S', rod);
            }

        } else {
            List<String> missingTools = Arrays.stream(property.getTypes())
                    .filter(rodTools::contains)
                    .map(t -> t.name)
                    .toList();

            if (!missingTools.isEmpty()) GTCEu.LOGGER.info("Did not find rod for {}, skipping recipes for {}",
                    material.getName(), String.join(", ", missingTools));
        }

        if (ConfigHolder.INSTANCE.recipes.netheriteToolSmithingRecipes) {
            GTToolType.getTypes().forEach((s, gtToolType) -> addNetheriteToolRecipe(provider, gtToolType));
        }
    }

    private static void processElectricTool(@NotNull Consumer<FinishedRecipe> provider, @NotNull ToolProperty property,
                                            @NotNull Material material) {
        if (!material.shouldGenerateRecipesFor(plate)) {
            return;
        }

        final int voltageMultiplier = material.getBlastTemperature() > 2800 ? GTValues.VA[GTValues.LV] :
                GTValues.VA[GTValues.ULV];
        TagPrefix toolPrefix;

        if (material.hasFlag(GENERATE_PLATE)) {
            final MaterialEntry plate = new MaterialEntry(TagPrefix.plate, material);
            final MaterialEntry steelPlate = new MaterialEntry(TagPrefix.plate, GTMaterials.Steel);
            final MaterialEntry steelRing = new MaterialEntry(TagPrefix.ring, GTMaterials.Steel);

            // drill
            if (property.hasType(DRILL_LV)) {
                toolPrefix = TagPrefix.toolHeadDrill;
                VanillaRecipeHelper.addShapedRecipe(provider, String.format("drill_head_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "XSX", "XSX", "ShS",
                        'X', plate,
                        'S', steelPlate);

                addElectricToolRecipe(provider, toolPrefix, new GTToolType[] { DRILL_LV, DRILL_MV,
                        DRILL_HV, DRILL_EV, DRILL_IV }, material);
            }

            // chainsaw
            if (property.hasType(CHAINSAW_LV)) {
                toolPrefix = TagPrefix.toolHeadChainsaw;
                VanillaRecipeHelper.addShapedRecipe(provider, String.format("chainsaw_head_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "SRS", "XhX", "SRS",
                        'X', plate,
                        'S', steelPlate,
                        'R', steelRing);

                addElectricToolRecipe(provider, toolPrefix,
                        new GTToolType[] { CHAINSAW_LV, CHAINSAW_HV, CHAINSAW_IV },
                        material);
            }

            // wrench
            if (property.hasType(WRENCH_LV)) {
                toolPrefix = TagPrefix.toolHeadWrench;
                addElectricToolRecipe(provider, toolPrefix,
                        new GTToolType[] { WRENCH_LV, WRENCH_HV, WRENCH_IV },
                        material);

                VanillaRecipeHelper.addShapedRecipe(provider, String.format("wrench_head_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "hXW", "XRX", "WXd",
                        'X', plate,
                        'R', steelRing,
                        'W', new MaterialEntry(TagPrefix.screw, GTMaterials.Steel));
            }

            // electric wire cutters
            if (property.hasType(WIRE_CUTTER_LV)) {
                toolPrefix = toolHeadWireCutter;
                addElectricToolRecipe(provider, toolPrefix,
                        new GTToolType[] { WIRE_CUTTER_LV, WIRE_CUTTER_HV,
                                WIRE_CUTTER_IV },
                        material);

                VanillaRecipeHelper.addShapedRecipe(provider, String.format("wirecutter_head_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "XfX", "X X", "SRS",
                        'X', plate,
                        'R', steelRing,
                        'S', new MaterialEntry(screw, GTMaterials.Steel));
            }

            // buzzsaw
            if (property.hasType(BUZZSAW)) {
                toolPrefix = TagPrefix.toolHeadBuzzSaw;
                addElectricToolRecipe(provider, toolPrefix, new GTToolType[] { BUZZSAW }, material);

                VanillaRecipeHelper.addShapedRecipe(provider, String.format("buzzsaw_blade_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "sXh", "X X", "fXx",
                        'X', plate);

                if (material.hasFlag(GENERATE_GEAR)) {
                    GTRecipeTypes.LATHE_RECIPES.recipeBuilder("buzzsaw_gear_" + material.getName())
                            .inputItems(TagPrefix.gear, material)
                            .outputItems(toolPrefix, material)
                            .duration((int) material.getMass() * 4)
                            .EUt(8L * voltageMultiplier)
                            .save(provider);
                } else {
                    GTCEu.LOGGER.warn("Did not find gear for " + material.getName() +
                            ", skipping gear -> buzzsaw blade recipe");
                }
            }
        } else {
            GTCEu.LOGGER.warn("Did not find plate for " + material.getName() +
                    ", skipping electric drill, chainsaw, wrench, wirecutter, buzzsaw recipe");
        }

        // screwdriver
        if (property.hasType(SCREWDRIVER_LV)) {
            if (material.hasFlag(GENERATE_LONG_ROD)) {
                toolPrefix = TagPrefix.toolHeadScrewdriver;
                addElectricToolRecipe(provider, toolPrefix, new GTToolType[] { SCREWDRIVER_LV,
                        SCREWDRIVER_HV, SCREWDRIVER_IV }, material);

                VanillaRecipeHelper.addShapedRecipe(provider, String.format("screwdriver_tip_%s", material.getName()),
                        ChemicalHelper.get(toolPrefix, material),
                        "fR", " h",
                        'R', new MaterialEntry(TagPrefix.rodLong, material));
            } else {
                GTCEu.LOGGER.warn("Did not find long rod for " + material.getName() +
                        ", skipping electric screwdriver recipe");
            }
        }
    }

    private static void processArmor(@NotNull Consumer<FinishedRecipe> provider, @NotNull Material material) {
        if (material.hasFlag(GENERATE_PLATE)) {
            MaterialEntry plate = new MaterialEntry(TagPrefix.plate, material);
            addArmorRecipe(provider, material, ArmorItem.Type.HELMET,
                    "PPP", "PhP",
                    'P', plate);

            addArmorRecipe(provider, material, ArmorItem.Type.CHESTPLATE,
                    "PhP", "PPP", "PPP",
                    'P', plate);

            addArmorRecipe(provider, material, ArmorItem.Type.LEGGINGS,
                    "PPP", "PhP", "P P",
                    'P', plate);

            addArmorRecipe(provider, material, ArmorItem.Type.BOOTS,
                    "P P", "PhP",
                    'P', plate);
        } else {
            GTCEu.LOGGER.info("Did not find plate for {}, skipping armor recipes", material.getName());
        }
    }

    private static void addElectricToolRecipe(@NotNull Consumer<FinishedRecipe> provider, @NotNull TagPrefix toolHead,
                                              @NotNull GTToolType @NotNull [] toolItems,
                                              @NotNull Material material) {
        for (GTToolType toolType : toolItems) {
            if (!material.getProperty(PropertyKey.TOOL).hasType(toolType)) continue;

            int tier = toolType.electricTier;
            ItemStack powerUnitStack = powerUnitItems.get(tier).asStack();
            IElectricItem powerUnit = GTCapabilityHelper.getElectricItem(powerUnitStack);
            ItemStack tool = GTMaterialItems.TOOL_ITEMS.get(material, toolType).get().get(0, powerUnit.getMaxCharge());
            VanillaRecipeHelper.addShapedEnergyTransferRecipe(provider,
                    true, true, true,
                    String.format("%s_%s", material.getName(), toolType.name),
                    Ingredient.of(powerUnitStack),
                    tool,
                    "wHd", " U ",
                    'H', new MaterialEntry(toolHead, material),
                    'U', powerUnitStack);
        }
    }

    public static void addToolRecipe(@NotNull Consumer<FinishedRecipe> provider, @NotNull Material material,
                                     @NotNull GTToolType tool, boolean mirrored, Object... recipe) {
        ItemStack toolStack = ToolHelper.get(tool, material);
        if (toolStack.isEmpty()) return;
        if (mirrored) { // todo mirrored
            VanillaRecipeHelper.addShapedRecipe(provider, String.format("%s_%s", tool.name, material.getName()),
                    toolStack, recipe);
        } else {
            VanillaRecipeHelper.addShapedRecipe(provider, String.format("%s_%s", tool.name, material.getName()),
                    toolStack, recipe);
        }
    }

    public static void addNetheriteToolRecipe(@NotNull Consumer<FinishedRecipe> provider, @NotNull GTToolType tool) {
        VanillaRecipeHelper.addToolUpgradingRecipe(provider, tool, GTMaterials.Netherite, GTMaterials.Diamond,
                Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, ChemicalHelper.get(ingot, GTMaterials.Netherite).getItem());
    }

    public static void addArmorRecipe(Consumer<FinishedRecipe> provider, @NotNull Material material,
                                      @NotNull ArmorItem.Type armor, Object... recipe) {
        ItemStack armorStack = ToolHelper.getArmor(armor, material);
        if (armorStack.isEmpty()) return;
        VanillaRecipeHelper.addShapedRecipe(provider, String.format("%s_%s", armor.getName(), material.getName()),
                armorStack, recipe);
    }

    /**
     * {@code D} is inferred as the dye key
     */
    public static void addDyeableToolRecipe(@NotNull Consumer<FinishedRecipe> provider, @NotNull Material material,
                                            @NotNull GTToolType tool, boolean mirrored, Object... recipe) {
        ItemStack toolStack = ToolHelper.get(tool, material);
        if (toolStack.isEmpty()) return;
        for (var color : MarkerMaterials.Color.COLORS.entrySet()) {
            ToolHelper.getToolTag(toolStack).putInt(ToolHelper.TINT_COLOR_KEY, color.getKey().getTextColor());
            Object[] recipeWithDye = ArrayUtils.addAll(recipe, 'D',
                    new MaterialEntry(TagPrefix.dye, color.getValue()));

            if (mirrored) { // todo mirrored
                VanillaRecipeHelper.addShapedRecipe(provider,
                        String.format("%s_%s_%s", tool.name, material.getName(), color.getKey().getSerializedName()),
                        toolStack, recipeWithDye);
            } else {
                VanillaRecipeHelper.addShapedRecipe(provider,
                        String.format("%s_%s_%s", tool.name, material.getName(), color.getKey().getSerializedName()),
                        toolStack, recipeWithDye);
            }
        }
    }
}
