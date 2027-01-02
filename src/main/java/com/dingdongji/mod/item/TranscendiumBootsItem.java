package com.dingdongji.mod.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TranscendiumBootsItem extends Item {
   public TranscendiumBootsItem(Properties properties) {
      super(properties);
   }

   @Override
   public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
      return true;
   }
}
