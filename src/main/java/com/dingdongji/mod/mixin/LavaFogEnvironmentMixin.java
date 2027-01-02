package com.dingdongji.mod.mixin;

import com.dingdongji.mod.item.ModItems;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 余烬头盔熔岩视野（借旁观者判定扩展熔岩雾视野距离）。
 * MC 26.1.2 中熔岩雾计算拆分到了 {@link LavaFogEnvironment#setupFog}。
 */
@Mixin(LavaFogEnvironment.class)
public abstract class LavaFogEnvironmentMixin {

   @Redirect(
      method = "setupFog",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;isSpectator()Z",
         ordinal = 0
      )
   )
   private boolean ddj$lavaVision(Entity entity) {
      if (entity instanceof Player player
            && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.EMBER_METAL_HELMET.get())) {
         return true;
      }
      return entity.isSpectator();
   }
}
