package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ComfortableComponent() {
   public static final ComfortableComponent INSTANCE = new ComfortableComponent();
   public static final Codec<ComfortableComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, ComfortableComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
