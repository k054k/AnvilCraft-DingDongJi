package com.dingdongji.mod.mixin;

import com.dingdongji.mod.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariants;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FallingBlockEntity.class})
public abstract class FallingBlockEntityMixin {
   private boolean ddj$isJiAnvil = false;

   @Shadow
   public abstract BlockState getBlockState();

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void checkJiAnvil(CallbackInfo ci) {
      BlockState bs = this.getBlockState();
      this.ddj$isJiAnvil = bs != null && bs.is(ModBlocks.JI_ANVIL.get());
   }

   // 26.4.1 落地放置调用的是 Level#setBlockAndUpdate(BlockPos, BlockState)（原版 flags=3），
   // 鸡安铁砧改用 flags=18（同步客户端但不触发邻居更新）
   @Redirect(
      method = {"tick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
         ordinal = 1
      )
   )
   private boolean silenceAnvilPlaceSound(Level level, BlockPos pos, BlockState state) {
      return this.ddj$isJiAnvil ? level.setBlock(pos, state, 18) : level.setBlockAndUpdate(pos, state);
   }

   @Inject(
      method = {"tick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Fallable;onLand(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/item/FallingBlockEntity;)V"
      )}
   )
   private void onJiAnvilLand(CallbackInfo ci) {
      if (this.ddj$isJiAnvil) {
         FallingBlockEntity self = (FallingBlockEntity)(Object)this;
         if (self.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
               null,
               self.blockPosition(),
               SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().orElseThrow().value(),
               SoundSource.BLOCKS,
               1.0F,
               1.0F
            );
         }
      }
   }

   // 注：鸡安铁砧的落地哐当声无需额外屏蔽——JiAnvilBlock#onLand 为空实现，
   // AnvilBlock 内的 levelEvent(1031) 本来就不会执行。
}
