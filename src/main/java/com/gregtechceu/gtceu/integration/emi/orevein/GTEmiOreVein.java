package com.gregtechceu.gtceu.integration.emi.orevein;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.client.ClientProxy;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.integration.xei.widgets.GTOreVeinWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import org.jetbrains.annotations.Nullable;

public class GTEmiOreVein extends GTModularUIEmiRecipe {

    private final GTOreDefinition oreDefinition;

    public GTEmiOreVein(GTOreDefinition oreDefinition) {
        this.oreDefinition = oreDefinition;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTXEIUI.of(new GTOreVeinWidget(oreDefinition));
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        return EmiRecipeIngredients.builder()
                .outputs(GTOreVeinWidget.getContainedOresAndBlocks(oreDefinition))
                .catalysts(GTOreVeinWidget.getDimensionIcons(oreDefinition.dimensionFilter()))
                .build();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return GTOreVeinEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return ClientProxy.CLIENT_ORE_VEINS.inverse().get(oreDefinition).withPrefix("/ore_vein_diagram/");
    }

    @Override
    public int getDisplayWidth() {
        return GTOreVeinWidget.width;
    }

    @Override
    public int getDisplayHeight() {
        return 160;
    }
}
