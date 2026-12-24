package com.gregtechceu.gtceu.integration.emi.orevein;

import com.gregtechceu.gtceu.api.data.worldgen.bedrockore.BedrockOreDefinition;
import com.gregtechceu.gtceu.client.ClientProxy;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.integration.xei.widgets.GTOreVeinWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import org.jetbrains.annotations.Nullable;

public class GTBedrockOre extends GTModularUIEmiRecipe {

    private final BedrockOreDefinition bedrockOre;

    public GTBedrockOre(BedrockOreDefinition bedrockOre) {
        this.bedrockOre = bedrockOre;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTXEIUI.of(new GTOreVeinWidget(bedrockOre));
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        return EmiRecipeIngredients.builder()
                .outputs(GTOreVeinWidget.getRawMaterialList(bedrockOre))
                .catalysts(GTOreVeinWidget.getDimensionIcons(bedrockOre.dimensionFilter()))
                .build();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return GTBedrockOreEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return ClientProxy.CLIENT_BEDROCK_ORE_VEINS.inverse().get(bedrockOre).withPrefix("/bedrock_ore_diagram/");
    }

    @Override
    public int getDisplayWidth() {
        return GTOreVeinWidget.width;
    }

    @Override
    public int getDisplayHeight() {
        return 140;
    }
}
