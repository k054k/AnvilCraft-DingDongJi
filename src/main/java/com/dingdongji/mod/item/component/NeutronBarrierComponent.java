package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record NeutronBarrierComponent() {
   public static final NeutronBarrierComponent INSTANCE = new NeutronBarrierComponent();
   public static final Codec<NeutronBarrierComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, NeutronBarrierComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
