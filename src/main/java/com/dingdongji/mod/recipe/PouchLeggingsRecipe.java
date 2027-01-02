package com.dingdongji.mod.recipe;

import com.dingdongji.mod.init.ModRecipes;
import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.item.component.PouchCapacityComponent;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;

public class PouchLeggingsRecipe extends CustomRecipe {
   public static final PouchLeggingsRecipe INSTANCE = new PouchLeggingsRecipe();
   public static final RecipeSerializer<PouchLeggingsRecipe> SERIALIZER = new RecipeSerializer<>(
      MapCodec.unit(INSTANCE),
      StreamCodec.unit(INSTANCE)
   );

   public PouchLeggingsRecipe() {
   }

   @Override
   public boolean matches(CraftingInput input, Level level) {
      int nonEmptyCount = 0;
      int leggingsCount = 0;
      int pouchCount = 0;
      ItemStack loneLeggings = ItemStack.EMPTY;
      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (stack.isEmpty()) {
            continue;
         }
         nonEmptyCount++;
         if (isLegArmor(stack)) {
            leggingsCount++;
            loneLeggings = stack;
         } else if (isPouch(stack)) {
            pouchCount++;
         } else {
            return false;
         }
      }
      return leggingsCount == 1 && pouchCount == 1
         || nonEmptyCount == 1 && leggingsCount == 1 && hasPouchComponent(loneLeggings);
   }

   @Override
   public ItemStack assemble(CraftingInput input) {
      ItemStack leggings = ItemStack.EMPTY;
      ItemStack pouch = ItemStack.EMPTY;
      for (int i = 0; i < input.size(); i++) {
         ItemStack stack = input.getItem(i);
         if (stack.isEmpty()) {
            continue;
         }
         if (isLegArmor(stack)) {
            leggings = stack;
         } else if (isPouch(stack)) {
            pouch = stack;
         }
      }
      if (leggings.isEmpty() || pouch.isEmpty()) {
         if (!leggings.isEmpty() && hasPouchComponent(leggings)) {
            ItemStack stripped = leggings.copy();
            stripped.remove(ModComponents.POUCH_CAPACITY.get());
            return stripped;
         }
         return ItemStack.EMPTY;
      }

      ItemStack result = leggings.copy();
      boolean isBigPouch = pouch.is(ModItems.BIG_POUCH.get());
      int capacity = isBigPouch ? 12 : 6;
      result.set(ModComponents.POUCH_CAPACITY.get(), new PouchCapacityComponent(capacity));
      return result;
   }

   @Override
   public RecipeSerializer<PouchLeggingsRecipe> getSerializer() {
      return ModRecipes.POUCH_LEGGINGS_SERIALIZER.get();
   }

   private static boolean isLegArmor(ItemStack stack) {
      Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.slot() == EquipmentSlot.LEGS;
   }

   private static boolean isPouch(ItemStack stack) {
      return stack.is(ModItems.SMALL_POUCH.get())
         || stack.is(ModItems.BIG_POUCH.get());
   }

   private static boolean hasPouchComponent(ItemStack stack) {
      return !stack.isEmpty() && stack.has(ModComponents.POUCH_CAPACITY.get());
   }
}
