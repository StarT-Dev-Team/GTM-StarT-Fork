package com.gregtechceu.gtceu.integration.emi.oreprocessing;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.integration.xei.widgets.GTOreByProduct;
import com.gregtechceu.gtceu.integration.xei.widgets.GTOreByProductWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import org.jetbrains.annotations.Nullable;

public class GTEmiOreProcessing extends GTModularUIEmiRecipe {

    final Material material;

    public GTEmiOreProcessing(Material material) {
        this.material = material;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTXEIUI.of(new GTOreByProductWidget(material));
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        var ore = new GTOreByProduct(material);

        return EmiRecipeIngredients.builder()
                .itemInputs(ore.getItemInputs())
                .fluidInputs(ore.getFluidInputs())
                .outputs(ore.getItemOutputs())
                .build();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return GTOreProcessingEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return material.getResourceLocation().withPrefix("/");
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return 176;
    }

    @Override
    public int getDisplayHeight() {
        return 166;
    }
}
