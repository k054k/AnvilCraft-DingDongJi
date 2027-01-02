package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.ClientArmorChecks;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 超限头盔流体雾清除（水下/岩浆内贴脸雾，保留距离雾与维度背景雾）。
 * MC 26.1.2 中 FogRenderer 的颜色与距离计算均通过 {@code getFogType(Camera)}
 * 读取相机内流体类型；余烬头盔的熔岩视野已拆分至 {@link LavaFogEnvironmentMixin}。
 */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

   @Redirect(
      method = "getFogType",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;getFluidInCamera()Lnet/minecraft/world/level/material/FogType;"
      )
   )
   private FogType ddj$noFluidFog(Camera camera) {
      return ClientArmorChecks.shouldClearFog() ? FogType.NONE : camera.getFluidInCamera();
   }
}
