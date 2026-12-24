package com.gregtechceu.gtceu.integration.emi.orevein;

import com.gregtechceu.gtceu.api.data.worldgen.bedrockfluid.BedrockFluidDefinition;
import com.gregtechceu.gtceu.client.ClientProxy;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.integration.xei.widgets.GTOreVeinWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidType;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import org.jetbrains.annotations.Nullable;

public class GTBedrockFluid extends GTModularUIEmiRecipe {

    private final BedrockFluidDefinition fluid;

    public GTBedrockFluid(BedrockFluidDefinition fluid) {
        this.fluid = fluid;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTXEIUI.of(new GTOreVeinWidget(fluid));
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        return EmiRecipeIngredients.builder()
                .output(EmiStack.of(fluid.getStoredFluid().get(), FluidType.BUCKET_VOLUME))
                .catalysts(GTOreVeinWidget.getDimensionIcons(fluid.getDimensionFilter()))
                .build();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return GTBedrockFluidEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return ClientProxy.CLIENT_FLUID_VEINS.inverse().get(fluid).withPrefix("/bedrock_fluid_diagram/");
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
