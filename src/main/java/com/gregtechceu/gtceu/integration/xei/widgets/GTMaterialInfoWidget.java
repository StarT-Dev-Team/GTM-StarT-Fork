package com.gregtechceu.gtceu.integration.xei.widgets;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.integration.emi.GTOreByProductPrefixHelper;
import com.gregtechceu.gtceu.integration.xei.entry.fluid.FluidEntryList;
import com.gregtechceu.gtceu.integration.xei.entry.fluid.FluidStackList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemEntryList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemStackList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemTagList;
import com.gregtechceu.gtceu.integration.xei.handlers.fluid.CycleFluidEntryHandler;
import com.gregtechceu.gtceu.integration.xei.handlers.item.CycleItemEntryHandler;

import com.lowdragmc.lowdraglib2.gui.slot.ItemHandlerSlot;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.SupplierDataSource;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.FillDirection;
import com.lowdragmc.lowdraglib2.gui.ui.elements.FluidSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import dev.vfyjxf.taffy.style.TaffyPosition;
import lombok.Getter;

import java.util.*;
import java.util.regex.Pattern;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;

public class GTMaterialInfoWidget extends UIElement {

    private static final int SLOT = 18, PAD = 3, PER_ROW = 10;

    public enum Section {
        RAW,
        MATERIALS,
        PARTS
    }

    private static final Map<Section, List<List<TagPrefix>>> SLOTS = new EnumMap<>(Section.class);

    static {
        SLOTS.put(Section.RAW, slots(
                slot(rawOreBlock),
                slot(crushed, crushedPurified, crushedRefined),
                slot(dustImpure, dustPure),
                slot(dust, dustSmall, dustTiny)));

        SLOTS.put(Section.MATERIALS, slots(
                slot(block),
                slot(ingot),
                slot(ingotHot),
                slot(nugget),
                slot(gem, gemChipped, gemFlawed, gemFlawless, gemExquisite)));

        SLOTS.put(Section.PARTS, slots(
                slot(plate, plateDouble, plateDense),
                slot(foil),
                slot(round),
                slot(rod, rodLong),
                slot(bolt),
                slot(screw),
                slot(ring),
                slot(spring, springSmall),
                slot(wireFine),
                slot(gear, gearSmall),
                slot(rotor),
                slot(lens),
                slot(turbineBlade),
                slot(frameGt),
                slot(wireGtSingle, wireGtDouble, wireGtQuadruple, wireGtOctal, wireGtHex),
                slot(cableGtSingle, cableGtDouble, cableGtQuadruple, cableGtOctal, cableGtHex),
                slot(pipeTinyFluid, pipeSmallFluid, pipeNormalFluid, pipeLargeFluid, pipeHugeFluid,
                        pipeQuadrupleFluid, pipeNonupleFluid),
                slot(pipeSmallItem, pipeNormalItem, pipeLargeItem, pipeHugeItem),
                slot(pipeSmallRestrictive, pipeNormalRestrictive, pipeLargeRestrictive, pipeHugeRestrictive),
                slot(toolHeadDrill, toolHeadChainsaw, toolHeadBuzzSaw, toolHeadScrewdriver, toolHeadWrench,
                        toolHeadWireCutter)));
    }

    private static List<TagPrefix> slot(TagPrefix... prefixes) {
        return new ArrayList<>(Arrays.asList(prefixes));
    }

    @SafeVarargs
    private static List<List<TagPrefix>> slots(List<TagPrefix>... slots) {
        return new ArrayList<>(Arrays.asList(slots));
    }

    public static List<TagPrefix> getSlot(Section section, TagPrefix member) {
        for (List<TagPrefix> slot : SLOTS.get(section)) {
            if (slot.contains(member)) return slot;
        }

        return null;
    }

    public static void addSlot(Section section, TagPrefix... prefixes) {
        SLOTS.get(section).add(slot(prefixes));
    }

    public static void addSlotAfter(Section section, TagPrefix anchor, TagPrefix... prefixes) {
        List<List<TagPrefix>> slots = SLOTS.get(section);
        List<TagPrefix> at = getSlot(section, anchor);

        slots.add(at == null ? slots.size() : slots.indexOf(at) + 1, slot(prefixes));
    }

    public static void removeSlot(Section section, TagPrefix member) {
        SLOTS.get(section).removeIf(slot -> slot.contains(member));
    }

    public static void addToSlot(Section section, TagPrefix member, TagPrefix... added) {
        List<TagPrefix> slot = getSlot(section, member);

        if (slot != null) slot.addAll(Arrays.asList(added));
    }

    public static void removeFromSlot(Section section, TagPrefix member) {
        List<TagPrefix> slot = getSlot(section, member);

        if (slot == null) return;

        slot.remove(member);

        if (slot.isEmpty()) SLOTS.get(section).remove(slot);
    }

    public static final String MATERIAL_CONTENT_GROUP_ID = "materialContentGroup";
    public static final Pattern MATERIAL_CONTENT_GROUP_ID_REGEX = Pattern.compile("^materialContentGroup$");

    private final Material material;

    public GTMaterialInfoWidget(Material material) {
        this.material = material;

        setSize(166);
        setMaterial();
    }

    public static final int WIDTH = PER_ROW * 18 + PAD * 2;

    @Getter
    private int infoHeight;

    private void setSize(int height) {
        this.infoHeight = height;
        layout(layout -> layout.width(WIDTH).height(height));
    }

    private static <T extends UIElement> T place(T element, int x, int y) {
        element.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(x).top(y));
        return element;
    }

    public void setMaterial() {
        clearAllChildren();

        var group = new UIElement();
        group.setId(MATERIAL_CONTENT_GROUP_ID);
        group.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(0).top(0).widthPercent(100)
                .heightPercent(100));

        addChild(group);

        int y = addWrappedText(group, material.getLocalizedName().getString(), PAD, -1, true);

        String formula = material.getChemicalFormula();
        if (formula != null && !formula.isEmpty()) {
            y = addWrappedText(group, formula, y, 0xFF404040, false);
        }

        y += PAD;

        MaterialEntries entries = collectEntries(material);

        y = addItemRow(group, entries.topRow(), y);
        y = addFluidRow(group, entries.fluids(), y);
        y = addItemRow(group, entries.parts(), y);
        y = addItemRow(group, entries.tools(), y);
        y = addItemRow(group, entries.poweredTools(), y);

        setSize(y);
    }

    public record MaterialEntries(List<ItemEntryList> topRow, List<FluidEntryList> fluids, List<ItemEntryList> parts,
                                  List<ItemEntryList> tools, List<ItemEntryList> poweredTools) {

        public List<List<ItemEntryList>> itemRows() {
            return List.of(topRow, parts, tools, poweredTools);
        }
    }

    public static MaterialEntries collectEntries(Material material) {
        List<ItemEntryList> topRow = new ArrayList<>();

        if (material.hasProperty(PropertyKey.ORE)) {
            topRow.add(GTOreByProductPrefixHelper.getOreByProductPrefix(material));
        }

        topRow.addAll(fromSlots(material, SLOTS.get(Section.RAW)));

        List<ItemEntryList> materials = fromSlots(material, SLOTS.get(Section.MATERIALS));

        if (!topRow.isEmpty() && !materials.isEmpty()) topRow.add(null);

        topRow.addAll(materials);

        List<FluidEntryList> fluids = new ArrayList<>();

        if (material.hasProperty(PropertyKey.FLUID)) {
            for (FluidStorageKey key : FluidStorageKey.allKeys()) {
                Fluid fluid = material.getFluid(key);

                if (fluid != null) fluids.add(FluidStackList.of(new FluidStack(fluid, 1000)));
            }
        }

        List<ItemEntryList> tools = new ArrayList<>();
        List<ItemEntryList> poweredTools = new ArrayList<>();
        collectTools(material, tools, poweredTools);

        return new MaterialEntries(topRow, fluids, fromSlots(material, SLOTS.get(Section.PARTS)), tools, poweredTools);
    }

    public static int calculateHeight(Material material) {
        int lines = wrapText(material.getLocalizedName().getString()).size();
        String formula = material.getChemicalFormula();
        if (formula != null && !formula.isEmpty()) lines += wrapText(formula).size();

        MaterialEntries entries = collectEntries(material);

        int height = PAD + lines * getLineHeight() + PAD;
        for (List<ItemEntryList> row : entries.itemRows()) height += getRowHeight(row.size());

        return height + (entries.fluids().isEmpty() ? 0 : SLOT + PAD);
    }

    private static int getRowHeight(int slots) {
        return slots == 0 ? 0 : ((slots + PER_ROW - 1) / PER_ROW) * SLOT + PAD;
    }

    private static List<ItemEntryList> fromSlots(Material material, List<List<TagPrefix>> slots) {
        List<ItemEntryList> list = new ArrayList<>();

        for (List<TagPrefix> slot : slots) {
            if (slot.isEmpty()) continue;

            if (slot.get(0).hasItemTable()) {
                ItemStackList stacks = new ItemStackList();

                for (TagPrefix p : slot) {
                    ItemStack s = ChemicalHelper.get(p, material);

                    if (!s.isEmpty()) stacks.add(s);
                }

                if (!stacks.isEmpty()) list.add(stacks);
            } else {
                ItemTagList tags = new ItemTagList();

                for (TagPrefix p : slot) {
                    var tag = ChemicalHelper.getTag(p, material);

                    if (tag != null && (p.doGenerateItem(material) || p.doGenerateBlock(material))) {
                        tags.add(tag, 1, null);
                    }
                }

                if (!tags.isEmpty()) list.add(tags);
            }
        }

        return list;
    }

    private static void collectTools(Material material, List<ItemEntryList> plain, List<ItemEntryList> powered) {
        if (!material.hasProperty(PropertyKey.TOOL)) return;

        Map<String, List<GTToolType>> electric = new TreeMap<>();

        GTToolType.getTypes().values().stream()
                .sorted(Comparator.comparing(type -> type.name))
                .forEach(type -> {
                    if (type.electricTier < 0) {
                        ItemStack stack = toolStack(material, type);

                        if (!stack.isEmpty()) plain.add(ItemStackList.of(stack));
                    } else {
                        electric.computeIfAbsent(toolFamily(type), k -> new ArrayList<>()).add(type);
                    }
                });

        for (List<GTToolType> family : electric.values()) {
            family.sort(Comparator.comparingInt(type -> type.electricTier));

            ItemStackList stacks = new ItemStackList();

            for (GTToolType type : family) {
                ItemStack stack = toolStack(material, type);

                if (!stack.isEmpty()) stacks.add(stack);
            }

            if (!stacks.isEmpty()) powered.add(stacks);
        }
    }

    private static String toolFamily(GTToolType type) {
        return type.name.replaceFirst("^" + GTValues.VN[type.electricTier].toLowerCase() + "_", "");
    }

    private static ItemStack toolStack(Material material, GTToolType type) {
        var entry = GTMaterialItems.TOOL_ITEMS.get(material, type);

        return entry == null ? ItemStack.EMPTY : entry.asStack();
    }

    private int addItemRow(UIElement group, List<ItemEntryList> row, int y) {
        if (row.isEmpty()) return y;

        CycleItemEntryHandler handler = new CycleItemEntryHandler(row);

        for (int i = 0; i < row.size(); i++) {
            if (row.get(i) == null) continue;

            int x = PAD + (i % PER_ROW) * SLOT, yy = y + (i / PER_ROW) * SLOT;

            var entry = row.get(i);
            var slot = new ItemSlot();
            slot.bind(new ItemHandlerSlot(handler, i).setCanTake(player -> false).setCanPlace(stack -> false));
            slot.xeiRecipeIngredient(IngredientIO.INPUT, () -> entry.getStacks().stream())
                    .xeiRecipeSlot(IngredientIO.INPUT, 1, 1, () -> entry.getStacks().stream());
            group.addChild(place(slot, x, yy));
        }

        return y + getRowHeight(row.size());
    }

    private int addFluidRow(UIElement group, List<FluidEntryList> row, int y) {
        if (row.isEmpty()) return y;

        CycleFluidEntryHandler handler = new CycleFluidEntryHandler(row);

        for (int i = 0; i < row.size(); i++) {
            var index = i;
            var entry = row.get(i);
            var tank = new FluidSlot();
            tank.bindDataSource(SupplierDataSource.of(() -> handler.getFluidInTank(index)));
            tank.xeiRecipeIngredient(IngredientIO.INPUT, () -> entry.getStacks().stream())
                    .xeiRecipeSlot(IngredientIO.INPUT, 1, 1, () -> entry.getStacks().stream());
            tank.slotStyle(style -> style.fillDirection(FillDirection.ALWAYS_FULL));
            tank.style(style -> style.backgroundTexture(GuiTextures.FLUID_SLOT));
            tank.amountLabel.setDisplay(false);
            group.addChild(place(tank, PAD + i * SLOT, y));
        }

        return y + SLOT + PAD;
    }

    private int addWrappedText(UIElement group, String text, int y, int color, boolean shadow) {
        for (FormattedText line : wrapText(text)) {
            group.addChild(GTRecipeWidget.createLabel(PAD, y, Component.literal(line.getString()), color, shadow));

            y += getLineHeight();
        }

        return y;
    }

    private static List<FormattedText> wrapText(String text) {
        return Minecraft.getInstance().font.getSplitter().splitLines(text, PER_ROW * 18, Style.EMPTY);
    }

    private static int getLineHeight() {
        return Minecraft.getInstance().font.lineHeight + 1;
    }
}
