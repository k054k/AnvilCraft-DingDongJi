package com.dingdongji.mod.item;

import dev.dubhe.anvilcraft.item.abnormal.IAbnormal;
import dev.dubhe.anvilcraft.item.abnormal.IEnchantedGold;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public class EnchantedHeavyGoldBlockItem extends BlockItem implements IEnchantedGold {
   public EnchantedHeavyGoldBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   @Override
   public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
      super.inventoryTick(stack, level, entity, slot);
      if (!(entity instanceof Player player)) {
         return;
      }
      if (player.getAbilities().instabuild || player.getAbilities().invulnerable) {
         return;
      }
      if (IEnchantedGold.getEnchantedGoldCount(player) >= 64) {
         player.addEffect(IAbnormal.makeEffectInstance(MobEffects.LUCK, 1));
      }
      player.removeEffect(MobEffects.WEAKNESS);
      player.removeEffect(MobEffects.SLOWNESS);
      player.removeEffect(MobEffects.HUNGER);
   }

   @Override
   public boolean isFoil(ItemStack stack) {
      return true;
   }

   @Override
   public boolean isPiglinCurrency(ItemStack stack) {
      return true;
   }
}
