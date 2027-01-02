package com.dingdongji.mod.mixin;

import com.dingdongji.mod.KryptonMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

/**
 * 1.6.0 起 AnvilCraft 的 PocketInventory 已改为 MAX_SIZE = 32 的动态容量
 * （pocket_count 属性 + PocketLayout/PocketSlot 负责槽位和布局）。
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
   private static boolean ddj$checkedWornLeggings;
   private static Field ddj$wornLeggingsField;

   // TODO 这里治标不治本,等下再来修.有东西在重建护甲,我还没有找到是那里的雷霆弄的。
    @Inject(method = "tick", at = @At("HEAD"))
    private void ddj$fixDiffRef(Player player, CallbackInfo ci) {
        if (!ddj$checkedWornLeggings) {
            ddj$checkedWornLeggings = true;
            try {
                Field f = this.getClass().getDeclaredField("wornLeggings");
                f.setAccessible(true);
                ddj$wornLeggingsField = f;
            } catch (NoSuchFieldException ignored) {
                ddj$wornLeggingsField = null;
            }
        }
        if (ddj$wornLeggingsField == null) {
            return;
        }
        try {
            ItemStack worn = (ItemStack) ddj$wornLeggingsField.get(this);
            ItemStack equipped = player.getItemBySlot(
                net.minecraft.world.entity.EquipmentSlot.LEGS);

            if (worn != null && worn != equipped && ItemStack.matches(worn, equipped)) {
                // 内容相同但引用不同 -> 提前把 wornLeggings 对齐，避免 tick 里的清空
                ddj$wornLeggingsField.set(this, equipped);
                KryptonMod.LOGGER.warn("[口袋] 检测到护腿引用重建，已对齐 wornLeggings");
            }
        } catch (Throwable ignored) {
        }
    }
}
