package com.dingdongji.mod.client.accessor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;

/**
 * 鸭子接口：暴露 HumanoidArmorLayer 的成人/幼年护甲模型集。
 * 实现由 {@code HumanoidArmorLayerRenderTypeMixin} 提供（客户端 mixin）。
 */
public interface HumanoidArmorLayerAccess {
   ArmorModelSet<? extends HumanoidModel<?>> ddj$getModelSet();

   ArmorModelSet<? extends HumanoidModel<?>> ddj$getBabyModelSet();
}
