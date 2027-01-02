package com.dingdongji.mod.mixin;

import com.dingdongji.mod.item.ModItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.function.Predicate;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 皇家锻造台（MC 26.1.2 改为 {@code RecipePropertySet.SMITHING_TEMPLATE} 判定模板槽）：
 * 放行万用锻造模板手动拖入或 Shift 移入 0 号模板槽。
 */
@Pseudo
@Mixin(
   targets = {"dev.dubhe.anvilcraft.inventory.RoyalSmithingMenu"},
   remap = false
)
public abstract class RoyalSmithingMenuMixin {
   @Redirect(
      method = "createInputSlotDefinitions",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;withSlot(IIILjava/util/function/Predicate;)Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;",
         ordinal = 0
      ),
      remap = false
   )
   private static ItemCombinerMenuSlotDefinition.Builder ddj$allowCreateTemplateSlot(
      ItemCombinerMenuSlotDefinition.Builder builder, int slotIndex, int x, int y, Predicate<ItemStack> predicate
   ) {
      return builder.withSlot(slotIndex, x, y, stack -> predicate.test(stack) || ModItems.isCreateTemplate(stack));
   }

   @ModifyExpressionValue(
      method = "canMoveIntoInputSlots",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/crafting/RecipePropertySet;test(Lnet/minecraft/world/item/ItemStack;)Z",
         ordinal = 0
      ),
      remap = false
   )
   private boolean ddj$allowCreateTemplateQuickMove(boolean original, ItemStack stack) {
      return original || ModItems.isCreateTemplate(stack);
   }
}
