package com.dingdongji.mod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record GlowingVisionTogglePacket() implements CustomPacketPayload {
   public static final Type<GlowingVisionTogglePacket> TYPE = new Type(Identifier.fromNamespaceAndPath("dingdongji", "glowing_vision_toggle"));
   public static final StreamCodec<FriendlyByteBuf, GlowingVisionTogglePacket> STREAM_CODEC = StreamCodec.unit(new GlowingVisionTogglePacket());

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
