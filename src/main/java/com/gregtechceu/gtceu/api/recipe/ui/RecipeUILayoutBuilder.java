package com.gregtechceu.gtceu.api.recipe.ui;

import com.gregtechceu.gtceu.api.gui.widget.ProgressTextureBar;

import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.FillDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Scripts should register this rather than a function, as recipe viewers may create layouts off the main thread.
 */
public class RecipeUILayoutBuilder implements Supplier<RecipeUILayout> {

    private final int width, height;
    private final List<Supplier<UIElement>> elements = new ArrayList<>();

    public RecipeUILayoutBuilder(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public RecipeUILayoutBuilder itemSlot(String id, int x, int y, int width, int height, IGuiTexture background) {
        elements.add(() -> CustomRecipeTypeUIs.place(CustomRecipeTypeUIs.itemSlot(id, x, y, background), x, y, width,
                height));
        return this;
    }

    public RecipeUILayoutBuilder fluidSlot(String id, int x, int y, int width, int height, IGuiTexture background) {
        elements.add(() -> CustomRecipeTypeUIs.place(CustomRecipeTypeUIs.fluidSlot(id, x, y, background), x, y, width,
                height));
        return this;
    }

    public RecipeUILayoutBuilder progressBar(int x, int y, int width, int height, SpriteTexture sheet,
                                             FillDirection direction) {
        elements.add(() -> {
            var bar = ProgressTextureBar.of(sheet, direction, width, height);
            bar.setId("progress");
            return CustomRecipeTypeUIs.place(bar, x, y, width, height);
        });
        return this;
    }

    public RecipeUILayoutBuilder image(int x, int y, int width, int height, IGuiTexture texture) {
        elements.add(() -> CustomRecipeTypeUIs.image(x, y, width, height, texture));
        return this;
    }

    @Override
    public RecipeUILayout get() {
        var root = new UIElement();
        root.layout(layout -> layout.width(width).height(height));
        for (var element : elements) {
            root.addChild(element.get());
        }
        return new RecipeUILayout(root, width, height);
    }
}
