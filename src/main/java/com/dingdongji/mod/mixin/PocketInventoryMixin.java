package com.dingdongji.mod.mixin;

import com.dingdongji.mod.util.AnvilCraftCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.6.0 起 AnvilCraft 的 PocketInventory 已改为 MAX_SIZE = 32 的动态容量
 * （pocket_count 属性 + PocketLayout/PocketSlot 负责槽位与布局）。
 * 本类只保留两件事：
 * <ul>
 *   <li>capacity()：把 DDJ 护腿的口袋组件加成叠加到上游容量上；</li>
 *   <li>构造器的 SimpleContainer 尺寸：保留旧行为，向上取到至少 24 格。</li>
 * </ul>
 * 旧版针对硬编码 12 的 @ModifyConstant（List 反序列化 / STREAM_CODEC / snapshot /
 * syncChanges / tick / dropAll）在上游已无对应常量，保留会导致注入失败并使整个
 * mod 在 RegisterEvent 阶段崩溃。
 */
@Mixin(targets = "dev.dubhe.anvilcraft.inventory.PocketInventory", remap = false)
public class PocketInventoryMixin {

   @Inject(method = "capacity", at = @At("RETURN"), cancellable = true, require = 1)
   private static void ddj$extendCapacity(Player player, CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(AnvilCraftCompat.getPocketCapacity(player));
   }

   @ModifyArg(
      method = "<init>()V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/SimpleContainer;<init>(I)V"),
      index = 0,
      require = 1
   )
   private static int ddj$expandContainerSize(int original) {
      return Math.max(original, 24);
   }

   // 1.6.0 起上游 PocketInventory 已是 MAX_SIZE = 32 的动态容量（pocket_count 属性），
   // 下列针对旧版「硬编码 12」的 @ModifyConstant 注入点已不存在，必须移除，否则
   // Mixin 在 RegisterEvent 阶段抛 InjectionError 导致整个 mod 加载失败。
}
