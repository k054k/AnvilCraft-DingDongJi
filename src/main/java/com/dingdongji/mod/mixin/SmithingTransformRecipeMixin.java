package com.dingdongji.mod.mixin;

import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({SmithingTransformRecipe.class})
public abstract class SmithingTransformRecipeMixin implements SmithingRecipe {
   @Override
   public boolean matches(SmithingRecipeInput input, Level level) {
      return ddj$testTemplate(this.templateIngredient(), input.template())
         && this.baseIngredient().test(input.base())
         && Ingredient.testOptionalIngredient(this.additionIngredient(), input.addition());
   }

   @Unique
   private static boolean ddj$testTemplate(Optional<Ingredient> templateOpt, ItemStack stack) {
      if (!ModItems.isCreateTemplate(stack)) {
         return Ingredient.testOptionalIngredient(templateOpt, stack);
      }
      if (templateOpt.isEmpty()) {
         return false;
      }
      CreateTemplateMode mode = stack.getOrDefault(
         ModComponents.CREATE_TEMPLATE_MODE.get(), CreateTemplateMode.DEFAULT
      );
      if (CreateTemplateMode.ALPHA.equals(mode)) {
         return true;
      }
      String targetId = mode.getTargetTemplateId();
      if (targetId == null) {
         return true;
      }
      Item targetItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(targetId));
      if (targetItem == Items.AIR) {
         return false;
      }
      return templateOpt.get().acceptsItem(targetItem.builtInRegistryHolder());
   }
}
