package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.accessor.HumanoidArmorLayerAccess;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露 MC 26.1.2 {@link HumanoidArmorLayer} 的 {@code modelSet} 与 {@code babyModelSet}，
 * 供发光护甲层等客户端层复用原版烘焙的护甲模型集。
 * 幻灵盔甲的双 pass 半透明渲染与幻影本体隐藏已迁移至 {@link EquipmentLayerRendererMixin}。
 */
@Mixin(HumanoidArmorLayer.class)
public interface HumanoidArmorLayerRenderTypeMixin extends HumanoidArmorLayerAccess {
   @Accessor("modelSet")
   @Override
   ArmorModelSet<? extends HumanoidModel<?>> ddj$getModelSet();

   @Accessor("babyModelSet")
   @Override
   ArmorModelSet<? extends HumanoidModel<?>> ddj$getBabyModelSet();
}
