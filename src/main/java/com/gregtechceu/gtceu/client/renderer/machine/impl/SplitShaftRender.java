package com.gregtechceu.gtceu.client.renderer.machine.impl;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.gregtechceu.gtceu.common.blockentity.KineticMachineBlockEntity;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.common.machine.kinetic.KineticMachineDefinition;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;

public class SplitShaftRender extends DynamicRender<IKineticMachine, SplitShaftRender> {

    public static final Codec<SplitShaftRender> CODEC = Codec.unit(SplitShaftRender::new);
    public static final DynamicRenderType<IKineticMachine, SplitShaftRender> TYPE = new DynamicRenderType<>(
            SplitShaftRender.CODEC);

    public SplitShaftRender() {}

    @Override
    public DynamicRenderType<IKineticMachine, SplitShaftRender> getType() {
        return TYPE;
    }

    @Override
    public void render(IKineticMachine machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        KineticMachineBlockEntity be = machine.getKineticHolder();
        if (VisualizationManager.supportsVisualization(be.getLevel())) return;

        Block block = be.getBlockState().getBlock();
        if (!(block instanceof IRotate rotate)) return;
        final Direction.Axis boxAxis = rotate.getRotationAxis(be.getBlockState());
        final BlockPos pos = be.getBlockPos();
        float time = AnimationTickHolder.getRenderTime(be.getLevel());

        for (Direction direction : Iterate.directionsInAxis(boxAxis)) {
            Direction.Axis axis = direction.getAxis();
            float offset = KineticBlockEntityRenderer.getRotationOffsetForPosition(be, pos, axis);
            float angle = (time * be.getSpeed() * 3f / 10) % 360;
            float modifier = be.getRotationSpeedModifier(direction);

            angle *= modifier;
            angle += offset;
            angle = angle / 180f * (float) Math.PI;

            SuperByteBuffer superByteBuffer = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF,
                    be.getBlockState(), direction);
            KineticBlockEntityRenderer.kineticRotationTransform(superByteBuffer, be, axis, angle, packedLight);
            superByteBuffer.renderInto(poseStack, buffer.getBuffer(RenderType.solid()));
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (getDefinition() instanceof KineticMachineDefinition definition) {
            Direction.Axis boxAxis = definition.isFrontRotation() ? Direction.Axis.Z : Direction.Axis.X;
            var defaultState = definition.getBlock().defaultBlockState();
            for (Direction direction : Iterate.directionsInAxis(boxAxis)) {
                SuperByteBuffer superByteBuffer = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF,
                        defaultState, direction);
                superByteBuffer.light(packedLight).overlay(packedOverlay)
                        .renderInto(poseStack, buffer.getBuffer(RenderType.solid()));
            }
        }
        super.renderByItem(stack, displayContext, poseStack, buffer, packedLight, packedOverlay);
    }
}
