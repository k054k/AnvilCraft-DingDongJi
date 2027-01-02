package com.dingdongji.mod.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record FrostWardComponent() {
   public static final FrostWardComponent INSTANCE = new FrostWardComponent();
   public static final Codec<FrostWardComponent> CODEC = MapCodec.unit(INSTANCE).codec();
   public static final StreamCodec<ByteBuf, FrostWardComponent> STREAM_CODEC = StreamCodec.unit(INSTANCE);
}
