package com.dingdongji.mod.util;

import com.dingdongji.mod.KryptonMod;
import com.mojang.datafixers.util.Unit;
import java.lang.reflect.Field;
import javax.annotation.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class AnvilCraftCompat {
   private static final ResourceLocation REFORGING_ID = ResourceLocation.parse("anvilcraft:reforging");
   private static final ResourceLocation ETERNAL_ID = ResourceLocation.parse("anvilcraft:eternal");
   private static final ResourceLocation PROVIDENCE_ID = ResourceLocation.parse("anvilcraft:providence");
   @Nullable
   private static DataComponentType<?> cachedReforging = null;
   @Nullable
   private static DataComponentType<?> cachedEternal = null;
   @Nullable
   private static DataComponentType<?> cachedProvidence = null;
   private static boolean initialized = false;
   @Nullable
   private static Object eternalInstance = null;
   @Nullable
   private static Object providenceInstance = null;

   public static void init(RegistryAccess access) {
      if (!initialized) {
         initialized = true;
         Registry<DataComponentType<?>> registry = access.registryOrThrow(Registries.DATA_COMPONENT_TYPE);
         cachedReforging = registry.get(REFORGING_ID);
         cachedEternal = registry.get(ETERNAL_ID);
         cachedProvidence = registry.get(PROVIDENCE_ID);
         if (cachedEternal != null) {
            try {
               Class<?> eternalClass = Class.forName("dev.dubhe.anvilcraft.item.property.component.Eternal");
               Field instanceField = eternalClass.getDeclaredField("INSTANCE");
               instanceField.setAccessible(true);
               eternalInstance = instanceField.get(null);
            } catch (Exception var5) {
                KryptonMod.LOGGER.warn("无法反射获取 Eternal.INSTANCE", var5);
            }
         }

         if (cachedProvidence != null) {
            try {
               Class<?> providenceClass = Class.forName("dev.dubhe.anvilcraft.item.property.component.Providence");
               Field instanceField = providenceClass.getDeclaredField("INSTANCE");
               instanceField.setAccessible(true);
               providenceInstance = instanceField.get(null);
            } catch (Exception var4) {
                KryptonMod.LOGGER.warn("无法反射获取 Providence.INSTANCE", var4);
            }
         }
      }
   }

   public static boolean isLoaded() {
      return cachedReforging != null || cachedProvidence != null;
   }

    @SuppressWarnings("unchecked")
    private static <T> void applyIfAbsent(ItemStack stack, DataComponentType<?> type, T value) {
        if (type != null && value != null && !stack.has(type)) {
            stack.set((DataComponentType<T>) type, value);
        }
    }

    public static void setReforging(ItemStack stack) {
        applyIfAbsent(stack, cachedReforging, Unit.INSTANCE);
    }

    public static void setEternal(ItemStack stack) {
        applyIfAbsent(stack, cachedEternal, eternalInstance);
    }

    public static void setFortune(ItemStack stack) {
        applyIfAbsent(stack, cachedProvidence, providenceInstance);
    }

}
