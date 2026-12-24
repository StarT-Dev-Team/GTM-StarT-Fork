package com.gregtechceu.gtceu.api.gui.widget.preview;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;

import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.lowdraglib2.utils.data.ItemStackKey;
import com.lowdragmc.lowdraglib2.utils.virtuallevel.TrackedDummyWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PartInfo {

    private static final Comparator<PartInfo> DISPLAY_ORDER = Comparator
            .comparingInt((PartInfo p) -> p.isController ? 0 : 1)
            .thenComparingInt(p -> p.isTile ? 0 : 1)
            .thenComparing((a, b) -> Integer.compare(b.blockId, a.blockId))
            .thenComparing((a, b) -> Integer.compare(b.amount, a.amount));

    public final ItemStackKey itemStackKey;
    public final boolean isController;
    public final boolean isTile;
    public final int blockId;
    public int amount = 0;

    public PartInfo(final ItemStackKey itemStackKey, final BlockInfo blockInfo) {
        this.itemStackKey = itemStackKey;
        this.blockId = Block.getId(blockInfo.getBlockState());
        this.isTile = blockInfo.hasBlockEntity();
        this.isController = blockInfo.getBlockState().getBlock() instanceof MetaMachineBlock block &&
                block.definition instanceof MultiblockMachineDefinition;
    }

    public List<ItemStack> getItemStack() {
        return Arrays.stream(itemStackKey.getItemStack())
                .map(stack -> stack.copyWithCount(amount))
                .filter(item -> !item.isEmpty())
                .toList();
    }

    public static Map<ItemStackKey, PartInfo> gather(Map<BlockPos, BlockInfo> blocks) {
        TrackedDummyWorld level = PreviewLevel.get();
        Map<ItemStackKey, PartInfo> partsMap = new Object2ObjectOpenHashMap<>();
        for (Map.Entry<BlockPos, BlockInfo> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState blockState = level.getBlockState(pos);
            ItemStack itemStack = blockState.getBlock().getCloneItemStack(level, pos, blockState);

            if (itemStack.isEmpty() && !blockState.getFluidState().isEmpty()) {
                Fluid fluid = blockState.getFluidState().getType();
                itemStack = fluid.getBucket().getDefaultInstance();
            }

            ItemStackKey itemStackKey = ItemStackKey.of(itemStack);
            partsMap.computeIfAbsent(itemStackKey, key -> new PartInfo(key, entry.getValue())).amount++;
        }
        return partsMap;
    }

    public static Map<ItemStackKey, PartInfo> gather(MultiblockShapeInfo shape) {
        Map<ItemStackKey, PartInfo> partsMap = new Object2ObjectOpenHashMap<>();
        for (BlockInfo[][] aisle : shape.getBlocks()) {
            for (BlockInfo[] column : aisle) {
                for (BlockInfo info : column) {
                    if (info == null) continue;

                    BlockState blockState = info.getBlockState();
                    ItemStack itemStack = new ItemStack(blockState.getBlock());

                    if (itemStack.isEmpty() && !blockState.getFluidState().isEmpty()) {
                        itemStack = blockState.getFluidState().getType().getBucket().getDefaultInstance();
                    }

                    if (itemStack.isEmpty()) continue;

                    partsMap.computeIfAbsent(ItemStackKey.of(itemStack), key -> new PartInfo(key, info)).amount++;
                }
            }
        }

        return partsMap;
    }

    public static List<List<ItemStack>> toSortedStacks(Collection<PartInfo> parts) {
        return parts.stream()
                .sorted(DISPLAY_ORDER)
                .map(PartInfo::getItemStack)
                .filter(list -> !list.isEmpty())
                .collect(Collectors.toList());
    }
}
