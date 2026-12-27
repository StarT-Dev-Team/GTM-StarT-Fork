package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerGroupColor;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.ResearchData;
import com.gregtechceu.gtceu.api.recipe.chance.boost.ChanceBoostFunction;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.content.SerializerIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntCircuitIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.RangedDisplay;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.item.*;
import com.gregtechceu.gtceu.api.recipe.loot.LootTableOutputs;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.ui.GTRecipeTypeUI;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;
import com.gregtechceu.gtceu.common.valueprovider.*;
import com.gregtechceu.gtceu.common.valueprovider.StatisticalInt;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.core.mixins.IngredientAccessor;
import com.gregtechceu.gtceu.core.mixins.TagValueAccessor;
import com.gregtechceu.gtceu.core.mixins.forge.IntersectionIngredientAccessor;
import com.gregtechceu.gtceu.integration.xei.XeiIngredientCollector;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemEntryList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemStackList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemTagList;
import com.gregtechceu.gtceu.integration.xei.handlers.item.CycleItemEntryHandler;
import com.gregtechceu.gtceu.integration.xei.handlers.item.CycleItemStackHandler;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;
import com.gregtechceu.gtceu.utils.*;

import com.lowdragmc.lowdraglib2.gui.slot.ItemHandlerSlot;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.HoverTooltips;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;
import com.lowdragmc.lowdraglib2.integration.xei.XEITooltipContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IntersectionIngredient;
import net.minecraftforge.items.IItemHandlerModifiable;

import it.unimi.dsi.fastutil.objects.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerGroupDistinctness.BUS_DISTINCT;
import static com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerGroupDistinctness.BYPASS_DISTINCT;
import static com.gregtechceu.gtceu.api.recipe.RecipeHelper.addToRecipeHandlerMap;

public class ItemRecipeCapability extends RecipeCapability<Ingredient> {

    public final static ItemRecipeCapability CAP = new ItemRecipeCapability();

    protected ItemRecipeCapability() {
        super("item", 0xFFD96106, true, 0, SerializerIngredient.INSTANCE);
    }

    @Override
    public Ingredient copyInner(Ingredient content) {
        return SizedIngredient.copy(content);
    }

    @Override
    public Ingredient copyWithModifier(Ingredient content, ContentModifier modifier) {
        if (content instanceof SizedIngredient sizedIngredient) {
            return SizedIngredient.create(sizedIngredient.getInner(),
                    modifier.apply(sizedIngredient.getAmount()));
        } else if (content instanceof IntProviderIngredient provider) {
            return IntProviderIngredient.of(provider.getInner(),
                    ModifiedIntProvider.of(provider.getCountProvider(), modifier));
        }
        return SizedIngredient.create(content, modifier.apply(1));
    }

    @Override
    public Ingredient copyWithTierDiff(Ingredient content, int tierDiff) {
        if (tierDiff != 0 && content instanceof IntProviderIngredient provider &&
                provider.getCountProvider() instanceof StatisticalInt statistical && statistical.hasTierWeightBoost()) {
            return IntProviderIngredient.of(provider.getInner(), statistical.withTierDiff(tierDiff));
        }

        return content;
    }

    @Override
    public List<Object> compressIngredients(Collection<Object> ingredients) {
        List<Object> list = new ObjectArrayList<>(ingredients.size());
        for (Object item : ingredients) {
            if (item instanceof Ingredient ingredient) {
                boolean isEqual = false;
                for (Object obj : list) {
                    if (obj instanceof Ingredient ingredient1) {
                        if (IngredientEquality.ingredientEquals(ingredient, ingredient1)) {
                            isEqual = true;
                            break;
                        }
                    } else if (obj instanceof ItemStack stack) {
                        if (ingredient.test(stack)) {
                            isEqual = true;
                            break;
                        }
                    }
                }
                if (isEqual) continue;
                // spotless:off
                if (ingredient instanceof IntCircuitIngredient) {
                    list.add(0, ingredient);
                } else if (ingredient instanceof SizedIngredient sized &&
                        sized.getInner() instanceof IntCircuitIngredient) {
                    list.add(0, ingredient);
                } else if (ingredient instanceof IntProviderIngredient intProvider &&
                        intProvider.getInner() instanceof IntCircuitIngredient) {
                    list.add(0, ingredient);
                } else {
                    list.add(ingredient);
                }
                // spotless:on
            } else if (item instanceof ItemStack stack) {
                boolean isEqual = false;
                for (Object obj : list) {
                    if (obj instanceof Ingredient ingredient) {
                        if (ingredient.test(stack)) {
                            isEqual = true;
                            break;
                        }
                    } else if (obj instanceof ItemStack stack1) {
                        if (GTUtil.isSameItemSameTags(stack, stack1)) {
                            isEqual = true;
                            break;
                        }
                    }
                }
                if (isEqual) continue;
                list.add(stack);
            }
        }
        return list;
    }

    @Override
    public @Nullable List<AbstractMapIngredient> getDefaultMapIngredient(Object object) {
        if (object instanceof Ingredient ingredient) {
            return CustomMapIngredient.from(ingredient);
        } else {
            return Collections.emptyList();
        }
    }

    @Override
    public boolean isRecipeSearchFilter() {
        return true;
    }

    @Override
    public int limitMaxParallelByOutput(IRecipeCapabilityHolder holder, GTRecipe recipe, int multiplier, boolean tick) {
        if (holder instanceof ICustomParallel p) return p.limitItemParallel(recipe, multiplier, tick);
        var outputContents = (tick ? recipe.tickOutputs : recipe.outputs).get(this);
        if (outputContents == null || outputContents.isEmpty()) return multiplier;

        if (!holder.hasCapabilityProxies()) return 0;

        var handlers = holder.getCapabilitiesFlat(IO.OUT, this);
        if (handlers.isEmpty()) return 0;

        int minMultiplier = 0;
        int maxMultiplier = multiplier;

        int maxCount = 0;
        List<Ingredient> ingredients = new ArrayList<>(outputContents.size());
        for (var content : outputContents) {
            var ing = of(content.content);

            int count;
            if (ing instanceof SizedIngredient sized) count = sized.getAmount();
            else if (ing instanceof IntProviderIngredient provider) count = provider.getCountProvider().getMaxValue();
            else count = 1;

            maxCount = Math.max(maxCount, count);
            ingredients.add(ing);
        }

        if (maxCount == 0) return multiplier;
        if (multiplier > Integer.MAX_VALUE / maxCount) {
            maxMultiplier = multiplier = Integer.MAX_VALUE / maxCount;
        }

        while (minMultiplier != maxMultiplier) {
            List<Ingredient> copied = new ArrayList<>();
            for (final var ing : ingredients) {
                copied.add(copyWithModifier(ing, ContentModifier.multiplier(multiplier)));
            }
            for (var handler : handlers) {
                // noinspection unchecked
                copied = (List<Ingredient>) handler.handleRecipe(IO.OUT, recipe, copied, true);
                if (copied == null) break;
            }
            int[] bin = ParallelLogic.adjustMultiplier(copied == null, minMultiplier, multiplier, maxMultiplier);
            minMultiplier = bin[0];
            multiplier = bin[1];
            maxMultiplier = bin[2];
        }

        return multiplier;
    }

    @Override
    public int getMaxParallelByInput(IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick) {
        if (!holder.hasCapabilityProxies()) return 0;

        var inputs = (tick ? recipe.tickInputs : recipe.inputs).get(this);
        if (inputs == null || inputs.isEmpty()) return limit;

        // Find all the items in the combined Item Input inventories and create oversized ItemStacks
        List<Object2LongMap<ItemStack>> inventoryGroups = getInputContents(holder);
        if (inventoryGroups.isEmpty()) return 0;

        // map the recipe ingredients to account for duplicated and notConsumable ingredients.
        // notConsumable ingredients are not counted towards the max ratio
        var nonConsumables = new Object2LongOpenHashMap<Ingredient>();
        var consumables = new Object2LongOpenHashMap<Ingredient>();
        for (Content content : inputs) {
            Ingredient ing = of(content.content);
            if (ing instanceof IntCircuitIngredient) continue;

            int count;
            if (ing instanceof SizedIngredient sized) count = sized.getAmount();
            else if (ing instanceof IntProviderIngredient provider) count = provider.getCountProvider().getMaxValue();
            else count = 1;

            if (content.chance == 0) {
                nonConsumables.addTo(ing, count);
            } else {
                boolean has = false;
                for (var recipeIng : consumables.object2LongEntrySet()) {
                    var stack = ing.getItems()[0];
                    if (recipeIng.getKey().test(stack)) {
                        recipeIng.setValue(recipeIng.getLongValue() + stack.getCount());
                        has = true;
                        break;
                    }
                }
                if (!has) {
                    consumables.addTo(ing, count);
                }
            }
        }

        // is this even possible
        if (consumables.isEmpty() && nonConsumables.isEmpty()) return limit;

        int maxMultiplier = 0;
        // Check every inventory group
        for (var group : inventoryGroups) {
            // Check for enough NC in inventory group
            boolean satisfied = true;
            for (var ncEntry : Object2LongMaps.fastIterable(nonConsumables)) {
                Ingredient ingredient = ncEntry.getKey();
                long needed = ncEntry.getLongValue();
                for (var stackEntry : Object2LongMaps.fastIterable(group)) {
                    if (ingredient.test(stackEntry.getKey())) {
                        long count = stackEntry.getLongValue();
                        long lesser = Math.min(needed, count);
                        count -= lesser;
                        needed -= lesser;
                        stackEntry.setValue(count);
                        if (needed == 0) break;
                    }
                }
                if (needed > 0) {
                    satisfied = false;
                    break;
                }
            }
            // Not enough NC -> skip this inventory
            if (!satisfied) continue;
            // Satisfied NC + no consumables -> early return
            if (consumables.isEmpty()) return limit;

            int invMultiplier = Integer.MAX_VALUE;
            // Loop over all consumables
            for (var cEntry : Object2LongMaps.fastIterable(consumables)) {
                Ingredient ingredient = cEntry.getKey();
                final long needed = cEntry.getLongValue();
                final long maxNeeded = needed * limit;
                long available = 0;
                // Search stacks in our inventory group, summing them up
                for (var stackEntry : Object2LongMaps.fastIterable(group)) {
                    if (ingredient.test(stackEntry.getKey())) {
                        available += stackEntry.getLongValue();
                        // We can stop if we already have enough for max parallel
                        if (available >= maxNeeded) break;
                    }
                }
                // ratio will equal 0 if available < needed
                int ratio = GTMath.saturatedCast(Math.min(limit, available / needed));
                invMultiplier = Math.min(invMultiplier, ratio);
                // Not enough of this ingredient in this group -> skip inventory
                if (ratio == 0) break;
            }
            // We found an inventory group that can do max parallel -> early return
            if (invMultiplier == limit) return limit;
            maxMultiplier = Math.max(maxMultiplier, invMultiplier);
        }

        return maxMultiplier;
    }

    private static List<Object2LongMap<ItemStack>> getInputContents(IRecipeCapabilityHolder holder) {
        var handlerLists = holder.getCapabilitiesForIO(IO.IN);
        if (handlerLists.isEmpty()) return Collections.emptyList();

        var handlerGroups = new HashMap<RecipeHandlerGroup, List<RecipeHandlerList>>();
        for (var handler : handlerLists) {
            if (!handler.hasCapability(ItemRecipeCapability.CAP)) continue;
            addToRecipeHandlerMap(handler.getGroup(), handler, handlerGroups);
        }

        var bypassHandlerList = handlerGroups.getOrDefault(BYPASS_DISTINCT, Collections.emptyList());
        var undyedHandlerList = handlerGroups.getOrDefault(RecipeHandlerGroupColor.UNDYED, Collections.emptyList());

        var invs = new ArrayList<Object2LongMap<ItemStack>>(handlerGroups.size() + 1);

        if (!bypassHandlerList.isEmpty() || !undyedHandlerList.isEmpty()) {
            var inv = getRecipeHandlerInputContents(undyedHandlerList.stream(), bypassHandlerList.stream());
            if (!inv.isEmpty()) invs.add(inv);
        }

        for (var handlerListEntry : handlerGroups.entrySet()) {
            var key = handlerListEntry.getKey();
            if (!(key instanceof RecipeHandlerGroupColor) || key.equals(RecipeHandlerGroupColor.UNDYED)) continue;

            var inv = getRecipeHandlerInputContents(handlerListEntry.getValue().stream(), bypassHandlerList.stream());
            if (!inv.isEmpty()) invs.add(inv);
        }

        for (var distinctHandler : handlerGroups.getOrDefault(BUS_DISTINCT, Collections.emptyList())) {
            var inv = getRecipeHandlerInputContents(Stream.of(distinctHandler), undyedHandlerList.stream(),
                    bypassHandlerList.stream());
            if (!inv.isEmpty()) invs.add(inv);
        }

        return invs;
    }

    @SafeVarargs
    private static Object2LongOpenCustomHashMap<ItemStack> getRecipeHandlerInputContents(Stream<RecipeHandlerList>... streams) {
        var strat = ItemStackHashStrategy.comparingAllButCount();
        var inv = new Object2LongOpenCustomHashMap<>(strat);

        if (streams.length == 0) return inv;

        Stream.of(streams).reduce(Stream::concat).get().forEach(handlerList -> {
            for (var handler : handlerList.getCapability(ItemRecipeCapability.CAP)) {
                for (var content : handler.getContents()) {
                    if (content instanceof ItemStack stack && !stack.isEmpty()) {
                        inv.addTo(stack, stack.getCount());
                    }
                }
            }
        });
        return inv;
    }

    @Override
    public void collectXeiIngredients(@NotNull XeiIngredientCollector collector, @NotNull GTRecipe recipe,
                                      @NotNull List<Content> contents, @NotNull IO io) {
        for (Content content : contents) {
            var ingredient = of(content.content);
            var ingredientIO = (io == IO.OUT) ? IngredientIO.OUTPUT :
                    (content.chance == 0 || ingredient instanceof IntCircuitIngredient) ? IngredientIO.CATALYST :
                            IngredientIO.INPUT;
            collector.item(ingredientIO, ingredient);
        }
    }

    @Override
    public @NotNull List<Object> createXEIContainerContents(List<Content> contents, GTRecipe recipe, IO io) {
        List<Object> entryLists = contents.stream()
                .map(Content::getContent)
                .map(this::of)
                .map(ItemRecipeCapability::mapItem)
                .collect(Collectors.toList());

        if (io == IO.OUT && recipe.recipeType.isScanner()) {
            List<Object> scannerPossibilities = new ArrayList<>();
            // Scanner Output replacing, used for cycling research outputs
            ResearchManager.ResearchItem researchData = null;
            for (Content stack : recipe.getOutputContents(this)) {
                ItemStack[] stacks = this.of(stack.content).getItems();
                if (stacks.length == 0 || stacks[0].isEmpty()) continue;

                researchData = ResearchManager.readResearchId(stacks[0]);
                if (researchData != null) break;
            }
            if (researchData != null) {
                Collection<GTRecipe> possibleRecipes = researchData.recipeType()
                        .getDataStickEntry(researchData.researchId());
                Set<ItemStack> cache = new ObjectOpenCustomHashSet<>(ItemStackHashStrategy.comparingItem());
                if (possibleRecipes != null) {
                    for (GTRecipe r : possibleRecipes) {
                        var outputs = r.getOutputContents(this);
                        if (outputs.isEmpty()) continue;

                        Content outputContent = outputs.get(0);
                        ItemStack[] stacks = this.of(outputContent.content).getItems();
                        if (stacks.length == 0) continue;

                        ItemStack researchStack = stacks[0];
                        if (!researchStack.isEmpty() && !cache.contains(researchStack)) {
                            cache.add(researchStack);
                            scannerPossibilities.add(ItemStackList.of(researchStack.copyWithCount(1)));
                        }
                    }
                }
                scannerPossibilities.add(entryLists.get(0));
                entryLists = scannerPossibilities;
            }
        }

        while (entryLists.size() < recipe.recipeType.getMaxOutputs(this)) entryLists.add(null);
        return entryLists;
    }

    public Object createXEIContainer(List<?> contents) {
        // cast is safe if you don't pass the wrong thing.
        // noinspection unchecked
        return new CycleItemEntryHandler((List<ItemEntryList>) contents);
    }

    @Override
    public boolean isTickSlot(int index, IO io, GTRecipe recipe) {
        if (io == IO.IN) return super.isTickSlot(index, io, recipe);
        return index >= LootTableOutputs.displaySize(recipe, recipe.getOutputContents(this).size());
    }

    @NotNull
    @Override
    public UIElement createWidget() {
        return new ItemSlot();
    }

    @NotNull
    @Override
    public Class<? extends UIElement> getWidgetClass() {
        return ItemSlot.class;
    }

    @Override
    public void applyWidgetInfo(@NotNull UIElement widget,
                                int index,
                                boolean isXEI,
                                IO io,
                                GTRecipeTypeUI.@UnknownNullability("null when storage == null") RecipeHolder recipeHolder,
                                @NotNull GTRecipeType recipeType,
                                @UnknownNullability("null when content == null") GTRecipe recipe,
                                @Nullable Content content,
                                @Nullable Object storage, int recipeTier, int chanceTier) {
        if (!(widget instanceof ItemSlot slot)) {
            return;
        }

        var ingredientIO = io == IO.IN ? IngredientIO.INPUT : IngredientIO.OUTPUT;
        float chance = 1;

        if (storage instanceof IItemHandlerModifiable items) {
            if (index >= 0 && index < items.getSlots()) {
                slot.bind(new ItemHandlerSlot(items, index)
                        .setCanTake(player -> !isXEI)
                        .setCanPlace(stack -> !isXEI && io.support(IO.IN)));
            }
            // 1 over container size.
            // If in a recipe viewer and a research slot can be added, add it.
            if (isXEI && recipeType.isHasResearchSlot() && index == items.getSlots()) {
                if (ConfigHolder.INSTANCE.machines.enableResearch) {
                    ResearchCondition condition = recipeHolder.conditions().stream()
                            .filter(ResearchCondition.class::isInstance).findAny()
                            .map(ResearchCondition.class::cast).orElse(null);
                    if (condition != null) {
                        List<ItemStack> dataItems = new ArrayList<>();
                        for (ResearchData.ResearchEntry entry : condition.data) {
                            ItemStack dataStick = entry.getDataItem().copy();
                            ResearchManager.writeResearchToNBT(dataStick.getOrCreateTag(), entry.getResearchId(),
                                    recipeType);
                            dataItems.add(dataStick);
                        }
                        CycleItemStackHandler handler = new CycleItemStackHandler(List.of(dataItems));
                        slot.bind(new ItemHandlerSlot(handler, 0)
                                .setCanTake(player -> false)
                                .setCanPlace(stack -> false));
                        ingredientIO = IngredientIO.CATALYST;
                    }
                }
            }
        }

        if (content != null) {
            boolean isMacerator = recipeType == GTRecipeTypes.MACERATOR_RECIPES;
            boolean hideOC = isMacerator && chanceTier < GTValues.HV && io == IO.OUT &&
                    content.chance < content.maxChance;
            int boostedChance = hideOC ? 0 :
                    recipeType.getChanceFunction().getBoostedChance(content, recipeTier, chanceTier);
            chance = (float) boostedChance / content.maxChance;
            int tooltipTierDiff = hideOC ? 0 : recipeType.getChanceFunction().getTierDiff(recipeTier, chanceTier);

            slot.removeEventListener(UIEvents.HOVER_TOOLTIPS, slot.getBubbleListeners(UIEvents.HOVER_TOOLTIPS).get(0));
            slot.addEventListener(UIEvents.HOVER_TOOLTIPS, event -> {
                var item = slot.getValue();
                if (item.isEmpty()) return;

                List<Component> tooltips;
                // an XEI recipe slot renders the vanilla tooltip and the tooltip image itself, do not repeat them there
                if (event.customData == XEITooltipContext.RECIPE_SLOT) {
                    tooltips = slot.getFullTooltipTexts(false);
                    event.hoverTooltips = new HoverTooltips(tooltips, null, null, null);
                } else {
                    tooltips = slot.getFullTooltipTexts();
                    event.hoverTooltips = new HoverTooltips(tooltips, item.getTooltipImage().orElse(null), null, item);
                }

                var shown = content;
                if (shown instanceof LootTableOutputs.LootTableContent loot) {
                    tooltips.add(Component.translatable("gtceu.gui.content.loot_table", loot.table.toString())
                            .withStyle(ChatFormatting.GRAY));
                    shown = loot.entryFor(slot.getValue());
                    if (shown == null) return;
                }

                GTRecipeWidget.setConsumedChance(io == IO.IN, shown,
                        recipe.getChanceLogicForCapability(this, io, isTickSlot(index, io, recipe)),
                        tooltips, recipeTier, chanceTier,
                        hideOC ? ChanceBoostFunction.fixed(boostedChance) : recipeType.getChanceFunction());

                if (this.of(shown.content) instanceof IntProviderIngredient ingredient) {
                    IntProvider countProvider = ingredient.getCountProvider();

                    tooltips.add(Component.translatable("gtceu.gui.content.count_range",
                            countProvider.getMinValue(), countProvider.getMaxValue())
                            .withStyle(ChatFormatting.GOLD));
                    tooltips.addAll(RangedDisplay.viewerLines(countProvider, tooltipTierDiff));
                } else if (this.of(shown.content) instanceof SizedIngredient sizedIngredient &&
                        sizedIngredient.getInner() instanceof IntProviderIngredient ingredient) {
                            IntProvider countProvider = ingredient.getCountProvider();

                            tooltips.add(Component.translatable("gtceu.gui.content.count_range",
                                    countProvider.getMinValue(), countProvider.getMaxValue())
                                    .withStyle(ChatFormatting.GOLD));
                            tooltips.addAll(RangedDisplay.viewerLines(countProvider, tooltipTierDiff));
                        }

                if (isTickSlot(index, io, recipe)) {
                    int period = recipe.getTickPeriod();

                    tooltips.add(period > 1 ?
                            Component.translatable("gtceu.gui.content.per_n_ticks", period) :
                            Component.translatable("gtceu.gui.content.per_tick"));
                }
            });

            if (io == IO.IN && (content.chance == 0 || this.of(content.content) instanceof IntCircuitIngredient)) {
                ingredientIO = IngredientIO.CATALYST;
            }
        }

        if (isXEI) {
            if (content != null) {
                Ingredient ingredient = this.of(content.content);
                final Ingredient shown;
                final int amount;
                if (ingredient instanceof SizedIngredient sized) {
                    amount = sized.getAmount();
                    shown = sized.getInner() instanceof IntProviderIngredient ?
                            SizedIngredient.getInner(sized) : sized;
                } else {
                    amount = 1;
                    shown = ingredient instanceof IntProviderIngredient ?
                            SizedIngredient.getInner(ingredient) : ingredient;
                }
                Supplier<Stream<ItemStack>> candidates = () -> Arrays.stream(shown.getItems());
                slot.xeiRecipeIngredient(ingredientIO, candidates);
                slot.xeiRecipeSlot(ingredientIO, chance, amount, candidates);
            } else {
                slot.xeiRecipeSlot(ingredientIO, chance);
            }
        }
    }

    // Maps ingredients to an ItemEntryList for XEI: either an ItemTagList or an ItemStackList
    private static ItemEntryList mapItem(final Ingredient ingredient) {
        if (ingredient instanceof SizedIngredient sizedIngredient) {
            final int amount = sizedIngredient.getAmount();
            var mapped = tryMapInner(sizedIngredient.getInner(), amount);
            if (mapped != null) return mapped;

            if (sizedIngredient.getInner() instanceof IntProviderIngredient intProvider) {
                ItemStackList stackList = new ItemStackList();
                for (ItemStack i : intProvider.getInner().getItems()) {
                    stackList.add(i);
                }
                return stackList;
            }
        } else if (ingredient instanceof IntProviderIngredient intProvider) {
            final int amount = 1;
            var mapped = tryMapInner(intProvider.getInner(), amount);
            if (mapped != null) return mapped;

            ItemStackList stackList = new ItemStackList();
            for (ItemStack i : intProvider.getInner().getItems()) {
                stackList.add(i);
            }
            return stackList;
        } else if (ingredient instanceof IntersectionIngredient intersection) {
            return mapIntersection(intersection, -1);
        } else {
            var tagList = tryMapTag(ingredient, 1);
            if (tagList != null) return tagList;
        }

        ItemStackList stackList = new ItemStackList();
        for (ItemStack i : ingredient.getItems()) {
            stackList.add(i);
        }
        return stackList;
    }

    private static @Nullable ItemEntryList tryMapInner(final Ingredient inner, int amount) {
        if (inner instanceof IntersectionIngredient intersection) return mapIntersection(intersection, amount);
        return tryMapTag(inner, amount);
    }

    // Map intersection ingredients to the items inside, as recipe viewers don't support them.
    private static ItemEntryList mapIntersection(final IntersectionIngredient intersection, int amount) {
        List<Ingredient> children = ((IntersectionIngredientAccessor) intersection).getChildren();
        if (children.isEmpty()) return new ItemStackList();

        var childList = mapItem(children.get(0));
        ItemStackList stackList = new ItemStackList();
        for (var stack : childList.getStacks()) {
            if (children.stream().skip(1).allMatch(child -> child.test(stack))) {
                if (amount > 0) stackList.add(stack.copyWithCount(amount));
                else stackList.add(stack.copy());
            }
        }
        return stackList;
    }

    private static @Nullable ItemTagList tryMapTag(final Ingredient ingredient, int amount) {
        var values = ((IngredientAccessor) ingredient).getValues();
        if (values.length > 0 && values[0] instanceof Ingredient.TagValue tagValue) {
            return ItemTagList.of(((TagValueAccessor) tagValue).getTag(), amount, null);
        }
        return null;
    }

    @Override
    public Object2IntMap<Ingredient> makeChanceCache() {
        return new Object2IntOpenCustomHashMap<>(IngredientEquality.IngredientHashStrategy.INSTANCE);
    }

    public interface ICustomParallel {

        /**
         * Custom impl of the parallel limiter used by ParallelLogic to limit by outputs
         *
         * @param recipe     Recipe
         * @param multiplier Initial multiplier
         * @param tick       Tick or not
         * @return Limited multiplier
         */
        int limitItemParallel(GTRecipe recipe, int multiplier, boolean tick);
    }

    // Items should be respected for distinct checks
    @Override
    public boolean shouldBypassDistinct() {
        return false;
    }
}
