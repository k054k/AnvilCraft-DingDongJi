package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record BarrierIIComponent() {
   public static final BarrierIIComponent INSTANCE = new BarrierIIComponent();
   public static final Codec<BarrierIIComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, BarrierIIComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
