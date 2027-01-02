package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.ClientArmorChecks;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({LightmapRenderStateExtractor.class})
public abstract class LightTextureNightVisionMixin {
   @Redirect(
      method = {"extract"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z",
         ordinal = 0
      )
   )
   private boolean ddj$helmetNightVision(LocalPlayer player, Holder<MobEffect> effect) {
      return ClientArmorChecks.helmetNightVision() ? true : player.hasEffect(effect);
   }
}
