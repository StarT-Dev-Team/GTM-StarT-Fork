package com.gregtechceu.gtceu.core.mixins.ldlib2;

import com.gregtechceu.gtceu.core.mixins.client.BufferBuilderAccessor;

import com.lowdragmc.lowdraglib2.client.scene.WorldSceneRenderer;

import net.minecraft.core.BlockPos;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Mixin(value = WorldSceneRenderer.class, remap = false)
public abstract class WorldSceneRendererMixin {

    /**
     * {@link Set#copyOf} uses linear probing, and neighbouring {@link BlockPos}es have consecutive or equal hashes, so
     * copying the blocks of a large multiblock takes quadratic time.
     * {@link HashSet} isn't affected.
     */
    @WrapOperation(method = "addRenderedBlocks",
                   at = @At(value = "INVOKE", target = "Ljava/util/Set;copyOf(Ljava/util/Collection;)Ljava/util/Set;"),
                   require = 0)
    private Set<BlockPos> gtceu$copyToHashSet(Collection<BlockPos> blocks, Operation<Set<BlockPos>> original) {
        return Collections.unmodifiableSet(new HashSet<>(blocks));
    }

    /**
     * LDLib2 frees the memory of the builder here, but the builder keeps pointing to it. ModernFix frees the buffers of
     * garbage collected builders if they're still set, so the same memory would be freed twice, which crashes the JVM.
     */
    @Inject(method = "recycleBuilder", at = @At("TAIL"), require = 0)
    private void gtceu$dropFreedBuffer(BufferBuilder builder, boolean building, CallbackInfo ci) {
        ((BufferBuilderAccessor) builder).gtceu$setBuffer(null);
    }
}
