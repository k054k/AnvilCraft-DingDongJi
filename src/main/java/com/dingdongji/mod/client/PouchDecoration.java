package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.component.PouchCapacityComponent;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.ItemDecoratorHandler;

/**
 * 带口袋组件的护腿：在物品图标右下角绘制口袋角标。
 * <ul>
 *   <li>容量 ≥12 → 大口袋贴图</li>
 *   <li>其他（6）→ 小口袋贴图</li>
 * </ul>
 * 物品格为 16×16，角标区域为右下角 8×8，用 pose 缩放 0.5 绘制原 16×16 贴图。
 */
public class PouchDecoration implements IItemDecorator {
   public static final PouchDecoration INSTANCE = new PouchDecoration();

   private static final Identifier SMALL_TEXTURE =
      Identifier.fromNamespaceAndPath("dingdongji", "textures/item/small_pouch_badge.png");
   private static final Identifier BIG_TEXTURE =
      Identifier.fromNamespaceAndPath("dingdongji", "textures/item/big_pouch_badge.png");

   private static Field decoratorListField;

   private PouchDecoration() {
   }

   @Override
   public boolean render(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
      PouchCapacityComponent comp = stack.get(ModComponents.POUCH_CAPACITY.get());
      if (comp == null || comp.capacity() <= 0) {
         return false;
      }
      if (ddj$shouldYield(stack)) {
         return false;
      }
      Identifier texture = comp.capacity() >= 12 ? BIG_TEXTURE : SMALL_TEXTURE;
      var pose = guiGraphics.pose();
      pose.pushMatrix();
      pose.translate(xOffset + 9.0F, yOffset + 9.0F);
      pose.scale(0.5F, 0.5F);
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, 16, 16, 16, 16);
      pose.popMatrix();
      return false;
   }

   /**
    * 同一物品上是否存在其他模组的物品装饰器。注册期结束后列表为不可变
    * 结构，渲染期只读安全。反射失败 fail-open（返回 false 照常绘制）。
    */
   private boolean ddj$shouldYield(ItemStack stack) {
      try {
         if (decoratorListField == null) {
            decoratorListField = ItemDecoratorHandler.class.getDeclaredField("itemDecorators");
            decoratorListField.setAccessible(true);
         }
         ItemDecoratorHandler handler = ItemDecoratorHandler.of(stack);
         @SuppressWarnings("unchecked")
         List<IItemDecorator> all =
            (List<IItemDecorator>) decoratorListField.get(handler);
         for (IItemDecorator other : all) {
            if (other != INSTANCE) {
               return true;
            }
         }
      } catch (ReflectiveOperationException e) {
         KryptonMod.LOGGER.warn("[角标] 枚举装饰器失败，按默认绘制", e);
      }
      return false;
   }
}
