package com.dingdongji.mod.item;

import com.dingdongji.mod.item.component.AccumulateData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import org.jspecify.annotations.Nullable;

public class WhiteHoleSwordItem extends Item {
   private static final int MAX_TICKS = 2147000000;

   public WhiteHoleSwordItem(Properties properties, int attackDamage) {
      super(
         properties
            .sword(ToolMaterial.WOOD, attackDamage, -2.4F)
            .stacksTo(1)
            .rarity(Rarity.EPIC)
            .fireResistant()
            .enchantable(22)
            .component(ModComponents.ACCUMULATE.get(), AccumulateData.DEFAULT)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   @Override
   public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
      if (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND && entity instanceof Player) {
         AccumulateData data = stack.get(ModComponents.ACCUMULATE.get());
         if (data != null) {
            int ticks = data.ticks();
            if (ticks < MAX_TICKS) {
               stack.set(ModComponents.ACCUMULATE.get(), new AccumulateData(ticks + 1));
            }
         }
      }
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      AccumulateData data = stack.get(ModComponents.ACCUMULATE.get());
      if (data != null && data.ticks() > 0) {
         int totalTicks = data.ticks();
         stack.set(ModComponents.ACCUMULATE.get(), new AccumulateData(totalTicks / 2));
         float bonusDamage = (float) totalTicks * 0.01F;
         if (bonusDamage > 0.0F && target.isAlive()) {
            float newHealth = target.getHealth() - bonusDamage;
            target.setHealth(Math.max(newHealth, 0.0F));
            if (newHealth <= 0.0F && target.level() instanceof ServerLevel serverLevel) {
               target.hurtServer(serverLevel, target.damageSources().genericKill(), 0.0F);
            }
         }
      }
   }
}
