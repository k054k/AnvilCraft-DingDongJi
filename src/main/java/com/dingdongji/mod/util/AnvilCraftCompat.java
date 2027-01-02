package com.dingdongji.mod.util;

import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.item.property.component.Eternal;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

public class AnvilCraftCompat {
   public static void init(RegistryAccess access) {
      // Components are resolved directly from AnvilCraft's ModComponents.
   }

   public static boolean isLoaded() {
      return true;
   }

   private static <T> void applyIfAbsent(ItemStack stack, DataComponentType<T> type, T value) {
      if (!stack.has(type)) {
         stack.set(type, value);
      }
   }

   public static void setReforging(ItemStack stack) {
      applyIfAbsent(stack, ModComponents.FIRE_REFORGING, Unit.INSTANCE);
   }

   public static void setEternal(ItemStack stack) {
      applyIfAbsent(stack, ModComponents.ETERNAL, Eternal.DEFAULT);
   }

   public static void setFortune(ItemStack stack) {
      applyIfAbsent(stack, ModComponents.PROVIDENCE, Unit.INSTANCE);
   }
}
