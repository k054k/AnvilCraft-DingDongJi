package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record FrostWalkComponent() {
   public static final FrostWalkComponent INSTANCE = new FrostWalkComponent();
   public static final Codec<FrostWalkComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, FrostWalkComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
