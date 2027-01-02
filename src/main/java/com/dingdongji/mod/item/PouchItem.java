package com.dingdongji.mod.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class PouchItem extends Item {
   public PouchItem(Properties properties) {
      super(properties);
   }

   @Override
   public void appendHoverText(
      ItemStack stack,
      TooltipContext context,
      TooltipDisplay display,
      Consumer<Component> tooltip,
      TooltipFlag flag
   ) {
      tooltip.accept(Component.translatable("tooltip.dingdongji.pouch.swap").withStyle(ChatFormatting.GRAY));
      tooltip.accept(Component.translatable("tooltip.dingdongji.pouch.clear").withStyle(ChatFormatting.GRAY));
   }
}
