package com.dingdongji.mod.item.template;

import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import com.dingdongji.mod.platform.ClientViews;
import dev.dubhe.anvilcraft.inventory.TranscendenceSmithingMenu;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class CreateTemplateItem extends Item {
   public CreateTemplateItem(Properties properties) {
      super(properties);
   }

   @Override
   public Component getName(ItemStack stack) {
      CreateTemplateMode mode = stack.get(ModComponents.CREATE_TEMPLATE_MODE.get());
      if (mode == null) {
         mode = CreateTemplateMode.DEFAULT;
      }
      return Component.literal(mode.getDisplayName());
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      if (!level.isClientSide()) {
         player.openMenu(
            new SimpleMenuProvider(
               (id, inv, p) -> new TranscendenceSmithingMenu(id, inv, ContainerLevelAccess.NULL),
               Component.translatable("block.anvilcraft.transcendence_smithing_table")
            )
         );
      }
      return InteractionResult.SUCCESS;
   }

   @Override
   public void appendHoverText(
      ItemStack stack,
      TooltipContext context,
      TooltipDisplay display,
      Consumer<Component> tooltip,
      TooltipFlag flag
   ) {
      CreateTemplateMode mode = stack.get(ModComponents.CREATE_TEMPLATE_MODE.get());
      if (mode == null) {
         mode = CreateTemplateMode.DEFAULT;
      }

      tooltip.accept(
         Component.translatable("tooltip.dingdongji.create_template.desc")
            .withStyle(style -> style.withColor(TextColor.fromRgb(0x7A1AFF)))
            .append(Component.literal(mode.getDescription()).withStyle(style -> style.withColor(TextColor.fromRgb(12353791))))
      );
      tooltip.accept(Component.translatable("tooltip.dingdongji.create_template.switch", ClientViews.get().switchToolModeKey()).withStyle(ChatFormatting.GRAY));
      tooltip.accept(Component.translatable("screen.dingdongji.create_template").withStyle(ChatFormatting.GRAY));
      tooltip.accept(Component.empty());
      tooltip.accept(Component.translatable("tooltip.dingdongji.create_template.applies").withStyle(ChatFormatting.GRAY));
      tooltip.accept(Component.translatable("screen.dingdongji.create_template.applies_to").withStyle(ChatFormatting.BLUE));
      tooltip.accept(Component.empty());
      tooltip.accept(Component.translatable("tooltip.dingdongji.create_template.material").withStyle(ChatFormatting.GRAY));
      tooltip.accept(Component.translatable("screen.dingdongji.create_template.upgrade_ingredients").withStyle(ChatFormatting.BLUE));
   }
}
