package com.gregtechceu.gtceu.integration.emi.materialinfo;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.integration.xei.widgets.GTMaterialInfoWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GTEmiMaterialInfo extends GTModularUIEmiRecipe {

    final Material material;
    private int height = -1;

    public GTEmiMaterialInfo(Material material) {
        this.material = material;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTXEIUI.of(new GTMaterialInfoWidget(material));
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        var builder = EmiRecipeIngredients.builder();
        var entries = GTMaterialInfoWidget.collectEntries(material);
        for (var row : entries.itemRows()) builder.itemInputs(row);
        builder.fluidInputs(entries.fluids());

        var inputs = builder.build().inputs();
        return new EmiRecipeIngredients(inputs, List.of(),
                inputs.stream().flatMap(ingredient -> ingredient.getEmiStacks().stream()).toList());
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return GTMaterialInfoEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return material.getResourceLocation().withPrefix("/material_info/");
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return GTMaterialInfoWidget.WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        if (height < 0) height = GTMaterialInfoWidget.calculateHeight(material);

        return height;
    }
}
