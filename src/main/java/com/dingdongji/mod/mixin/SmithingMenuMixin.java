package com.dingdongji.mod.mixin;

import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SmithingMenu.class})
public abstract class SmithingMenuMixin {
   @Unique
   private ItemStack ddj$savedCreateTemplate = ItemStack.EMPTY;

   @Unique
   private static boolean ddj$isAlphaCreateTemplate(ItemStack stack) {
      if (!ModItems.isCreateTemplate(stack)) {
         return false;
      }
      CreateTemplateMode mode = stack.getOrDefault(
         ModComponents.CREATE_TEMPLATE_MODE.get(), CreateTemplateMode.DEFAULT
      );
      return CreateTemplateMode.ALPHA.equals(mode);
   }

   @Redirect(
      method = "createInputSlotDefinitions",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;withSlot(IIILjava/util/function/Predicate;)Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition$Builder;",
         ordinal = 0
      )
   )
   private static ItemCombinerMenuSlotDefinition.Builder ddj$allowCreateTemplateSlot(
      ItemCombinerMenuSlotDefinition.Builder builder, int slotIndex, int x, int y, Predicate<ItemStack> predicate
   ) {
      return builder.withSlot(slotIndex, x, y, stack -> predicate.test(stack) || ddj$isAlphaCreateTemplate(stack));
   }

   @ModifyExpressionValue(
      method = "canMoveIntoInputSlots",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/crafting/RecipePropertySet;test(Lnet/minecraft/world/item/ItemStack;)Z",
         ordinal = 0
      )
   )
   private boolean ddj$allowCreateTemplateQuickMove(boolean original, ItemStack stack) {
      return original || ddj$isAlphaCreateTemplate(stack);
   }

   @Inject(
      method = {"onTake"},
      at = {@At("HEAD")}
   )
   private void ddj$onTakeHead(Player player, ItemStack stack, CallbackInfo ci) {
      SmithingMenu self = (SmithingMenu)(Object)this;
      ItemStack template = self.getSlot(0).getItem();
      this.ddj$savedCreateTemplate = ModItems.isCreateTemplate(template) ? template.copy() : ItemStack.EMPTY;
   }

   @Inject(
      method = {"onTake"},
      at = {@At("TAIL")}
   )
   private void ddj$onTakeTail(Player player, ItemStack stack, CallbackInfo ci) {
      if (!this.ddj$savedCreateTemplate.isEmpty()) {
         SmithingMenu self = (SmithingMenu)(Object)this;
         self.getSlot(0).set(this.ddj$savedCreateTemplate.copy());
      }

      this.ddj$savedCreateTemplate = ItemStack.EMPTY;
   }
}
