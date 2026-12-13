package com.gregtechceu.gtceu.core.mixins.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.nio.ByteBuffer;

@Mixin(BufferBuilder.class)
public interface BufferBuilderAccessor {

    @Accessor("buffer")
    void gtceu$setBuffer(@Nullable ByteBuffer buffer);
}
