package com.dingdongji.mod.mixin;

import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import com.dingdongji.mod.item.component.PouchCapacityComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ItemStack.class})
public abstract class ItemStackMixin {
   /**
    * 覆写 {@code TypedInstance#is(Object)} 的接口默认实现（MC 26.1.2 中 {@link ItemStack}
    * 不再声明 {@code is(Item)}，而是继承 {@code TypedInstance#is(T)}）：
    * delta 模式的万用锻造模板同样视作 {@code anvilcraft:eight_to_one_smithing_template}。
    */
   public boolean is(Object rawType) {
      ItemStack self = (ItemStack)(Object)this;
      if (!(rawType instanceof Item item)) {
         return false;
      }
      if (self.typeHolder().value() == item) {
         return true;
      }
      Identifier targetId = BuiltInRegistries.ITEM.getKey(item);
      if (targetId.equals(Identifier.parse("anvilcraft:eight_to_one_smithing_template"))) {
         Identifier selfId = BuiltInRegistries.ITEM.getKey(self.getItem());
         if (selfId.equals(Identifier.parse("dingdongji:create_template"))) {
            CreateTemplateMode mode = self.get(ModComponents.CREATE_TEMPLATE_MODE.get());
            if (mode != null && "delta".equals(mode.mode())) {
               return true;
            }
         }
      }
      return false;
   }

   /**
    * 口袋返还（总兼容）：覆写 {@code ItemInstanceExtension#getCraftingRemainder} 的接口默认实现。
    * <p>
    * 优先保留物品自身声明的剩余物（铁桶→空桶、玻璃瓶→空瓶等，不覆盖其他模组逻辑）；
    * 无自身剩余物且带口袋组件时，按组件容量返还对应口袋
    * （容量 ≥12 → 深口袋，否则小口袋）。
    */
   public @Nullable ItemStackTemplate getCraftingRemainder() {
      ItemStack self = (ItemStack)(Object)this;
      ItemStackTemplate original = self.getItem().getCraftingRemainder(self);
      if (original != null) {
         return original;
      }
      PouchCapacityComponent pouch = self.get(ModComponents.POUCH_CAPACITY.get());
      if (pouch == null) {
         return null;
      }
      Item returned = pouch.capacity() >= 12 ? ModItems.BIG_POUCH.get() : ModItems.SMALL_POUCH.get();
      return new ItemStackTemplate(returned);
   }
}
