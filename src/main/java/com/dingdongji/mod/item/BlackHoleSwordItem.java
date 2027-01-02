package com.dingdongji.mod.item;

import com.dingdongji.mod.item.component.DevourData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

public class BlackHoleSwordItem extends Item {
   public BlackHoleSwordItem(Properties properties) {
      super(
         properties
            .sword(ToolMaterial.WOOD, 0.0F, -2.4F)
            .stacksTo(1)
            .rarity(Rarity.EPIC)
            .fireResistant()
            .enchantable(22)
            .component(ModComponents.DEVOUR.get(), new DevourData(0))
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
      );
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
   }
}
