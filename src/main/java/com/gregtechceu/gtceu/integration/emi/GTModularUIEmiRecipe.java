package com.gregtechceu.gtceu.integration.emi;

import com.gregtechceu.gtceu.api.GTValues;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEventDispatcher;
import com.lowdragmc.lowdraglib2.integration.xei.emi.EMIUIEvents;
import com.lowdragmc.lowdraglib2.integration.xei.emi.ModularUIEMIWidget;
import com.lowdragmc.lowdraglib2.integration.xei.emi.handler.EMIRecipeWidgetHandler;

import net.minecraft.client.gui.GuiGraphics;

import com.google.common.base.Ticker;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.TimeUnit;

public abstract class GTModularUIEmiRecipe implements EmiRecipe {

    private static final LoadingCache<GTModularUIEmiRecipe, ModularUI> UI_CACHE = CacheBuilder.newBuilder()
            .concurrencyLevel(1)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .ticker(new Ticker() {

                @Override
                public long read() {
                    return TimeUnit.SECONDS.toNanos(GTValues.CLIENT_TIME) / 20;
                }
            })
            .maximumSize(64)
            .<GTModularUIEmiRecipe, ModularUI>removalListener(notification -> {
                var modularUI = notification.getValue();

                if (modularUI != null) modularUI.onRemoved();
            })
            .build(new CacheLoader<>() {

                @Override
                public @NotNull ModularUI load(@NotNull GTModularUIEmiRecipe recipe) {
                    return DataBindingBuilder.local(() -> {
                        var modularUI = recipe.createModularUI();
                        modularUI.setTickWhileRending(true);
                        modularUI.setAllowDebugMode(false);
                        modularUI.setDrawTooltips(false);
                        modularUI.init(recipe.getDisplayWidth(), recipe.getDisplayHeight());
                        return modularUI;
                    });
                }
            });

    @Nullable
    private volatile EmiRecipeIngredients ingredients;

    protected abstract ModularUI createModularUI();

    protected abstract EmiRecipeIngredients collectIngredients();

    private EmiRecipeIngredients getIngredients() {
        var result = ingredients;
        if (result == null) {
            ingredients = result = collectIngredients();
        }
        return result;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return this.getIngredients().inputs();
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return this.getIngredients().catalysts();
    }

    @Override
    public List<EmiStack> getOutputs() {
        return this.getIngredients().outputs();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        var modularUI = UI_CACHE.getUnchecked(this);
        var uiWidget = new RecipeUIWidget(this, modularUI);

        addSlotWidgets(widgets, uiWidget);
        widgets.add(uiWidget);
    }

    protected void addSlotWidgets(WidgetHolder widgets, ModularUIEMIWidget uiWidget) {
        var handler = new EMIRecipeWidgetHandler(uiWidget::getLocalToWorld);
        var event = UIEvent.create(EMIUIEvents.RECIPE_WIDGET);

        event.target = uiWidget.modularUI.ui.rootElement;
        event.customData = handler;
        UIEventDispatcher.dispatchAllChildren(event);

        for (var slot : handler.slots) {
            widgets.add(slot);

            if (slot instanceof SlotWidget slotWidget) slotWidget.recipeContext(this);
        }
    }

    private static class RecipeUIWidget extends ModularUIEMIWidget {

        private final GTModularUIEmiRecipe recipe;

        private RecipeUIWidget(GTModularUIEmiRecipe recipe, ModularUI modularUI) {
            super(modularUI);
            this.recipe = recipe;
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            UI_CACHE.getIfPresent(recipe);
            super.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}
