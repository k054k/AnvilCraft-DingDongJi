package com.dingdongji.mod.client;

import com.dingdongji.mod.client.model.SquatGeneratorModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 蹲起式发电器客户端扩展：负责提供自定义穿戴模型；贴图路径由装备资产
 * {@code assets/dingdongji/equipment/squat_generator.json} 提供。
 */
public class SquatGeneratorClientExtensions implements IClientItemExtensions {
   private SquatGeneratorModel model;

   @Override
   public Model<?> getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
      if (model == null) {
         EntityModelSet models = Minecraft.getInstance().getEntityModels();
         model = new SquatGeneratorModel(models.bakeLayer(SquatGeneratorModel.LAYER));
      }
      return model;
   }
}
