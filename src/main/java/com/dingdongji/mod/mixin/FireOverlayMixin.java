package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.ClientArmorChecks;
import com.dingdongji.mod.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class FireOverlayMixin {

   /** 火焰遮罩：余烬全套或超限全套免疫火焰时不再显示（0.1.0 改为全套判定）。 */
   @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
   private static void ddj$suppressFireOverlay(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
      if (ClientArmorChecks.hasFullEmberSet() || ClientArmorChecks.hasFullTranscendiumSet()) {
         ci.cancel();
      }
   }

   @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
   private static void ddj$suppressWaterOverlay(PlayerRenderState.WaterOverlay waterOverlay, PoseStack poseStack, SubmitNodeCollector collector, CallbackInfo ci) {
      Player player = Minecraft.getInstance().player;
      if (player != null
            && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TRANSCENDIUM_HELMET.get())) {
         ci.cancel();
      }
   }

   @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
   private static void ddj$suppressInWallOverlay(
      Identifier spriteId,
      float u0,
      float u1,
      float v0,
      float v1,
      PoseStack poseStack,
      SubmitNodeCollector collector,
      int color,
      CallbackInfo ci
   ) {
      Player player = Minecraft.getInstance().player;
      if (player != null
            && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TRANSCENDIUM_HELMET.get())) {
         ci.cancel();
      }
   }
}
