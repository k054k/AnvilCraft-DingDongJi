package com.dingdongji.mod.item.template;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.SmithingTemplateItem;

public class JiUpgradeTemplateItem extends SmithingTemplateItem {
   private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;
   private static final Component APPLIES_TO = Component.translatable("screen.dingdongji.smithing_template.ji_upgrade.applies_to")
      .withStyle(DESCRIPTION_FORMAT);
   private static final Component UPGRADE_INGREDIENTS = Component.translatable("screen.dingdongji.smithing_template.ji_upgrade.upgrade_ingredients")
      .withStyle(DESCRIPTION_FORMAT);
   private static final Component BASE_SLOT_DESCRIPTION = Component.translatable("screen.dingdongji.smithing_template.ji_upgrade.base_slot_description");
   private static final Component ADDITIONS_SLOT_DESCRIPTION = Component.translatable(
      "screen.dingdongji.smithing_template.ji_upgrade.additions_slot_description"
   );
   private static final Identifier EMPTY_SLOT_SWORD = Identifier.fromNamespaceAndPath("minecraft", "container/slot/sword");
   private static final Identifier EMPTY_SLOT_PICKAXE = Identifier.fromNamespaceAndPath("minecraft", "container/slot/pickaxe");
   private static final Identifier EMPTY_SLOT_INGOT = Identifier.fromNamespaceAndPath("minecraft", "container/slot/ingot");

   public JiUpgradeTemplateItem(Properties properties) {
      super(
         APPLIES_TO,
         UPGRADE_INGREDIENTS,
         BASE_SLOT_DESCRIPTION,
         ADDITIONS_SLOT_DESCRIPTION,
         List.of(EMPTY_SLOT_SWORD, EMPTY_SLOT_PICKAXE),
         List.of(EMPTY_SLOT_INGOT),
         properties
      );
   }
}
