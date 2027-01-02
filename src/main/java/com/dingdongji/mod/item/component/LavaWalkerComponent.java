package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record LavaWalkerComponent() {
   public static final LavaWalkerComponent INSTANCE = new LavaWalkerComponent();
   public static final Codec<LavaWalkerComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, LavaWalkerComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
