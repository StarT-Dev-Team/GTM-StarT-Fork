package com.gregtechceu.gtceu.integration.emi.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;

import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIContainerMenu;
import com.lowdragmc.lowdraglib2.gui.slot.ItemHandlerSlot;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class GTEmiRecipeHandler implements StandardRecipeHandler<ModularUIContainerMenu> {

    private static Set<Object> getInputHandlers(ModularUIContainerMenu menu) {
        var handlers = Collections.newSetFromMap(new IdentityHashMap<>());
        if (menu.uiHolder instanceof BlockUIMenuType.BlockUIHolder holder) {
            var machine = MetaMachine.getMachine(holder.player.level(), holder.pos);
            if (machine != null) {
                for (var trait : machine.getTraits()) {
                    if (trait instanceof NotifiableItemStackHandler itemHandler && itemHandler.handlerIO == IO.IN) {
                        handlers.add(itemHandler);
                        handlers.add(itemHandler.storage);
                    }
                }
            }
        }
        return handlers;
    }

    private static boolean isInputSlot(Slot slot, Set<Object> inputHandlers) {
        if (!(slot instanceof ItemHandlerSlot handlerSlot)) return false;
        var itemHandler = handlerSlot.getItemHandler();
        return inputHandlers.contains(itemHandler) ||
                (itemHandler instanceof NotifiableItemStackHandler handler && handler.handlerIO == IO.IN);
    }

    @Override
    public List<Slot> getInputSources(ModularUIContainerMenu handler) {
        var inputHandlers = getInputHandlers(handler);
        return handler.slots.stream()
                .filter(slot -> isInputSlot(slot, inputHandlers) || slot.container instanceof Inventory)
                .toList();
    }

    @Override
    public List<Slot> getCraftingSlots(ModularUIContainerMenu handler) {
        var inputHandlers = getInputHandlers(handler);
        return handler.slots.stream()
                .filter(slot -> isInputSlot(slot, inputHandlers))
                .toList();
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return recipe instanceof GTEmiRecipe;
    }
}
