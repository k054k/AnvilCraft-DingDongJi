package com.dingdongji.mod.client.layer;

import com.dingdongji.mod.KryptonMod;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class GlowArmorRenderType {
   public static final RenderPipeline GLOW_ARMOR_PIPELINE = RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE.toBuilder()
      .withLocation(KryptonMod.of("pipeline/glow_armor"))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
      .build();

   private static final Function<Identifier, RenderType> GLOW_ARMOR = Util.memoize(texture ->
      RenderType.create(
         "ddj_glow_armor",
         RenderSetup.builder(GLOW_ARMOR_PIPELINE)
            .withTexture("Sampler0", texture)
            .useOverlay()
            .useLightmap()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .sortOnUpload()
            .createRenderSetup()
      )
   );

   private GlowArmorRenderType() {
   }

   public static RenderType glowArmor(Identifier texture) {
      return GLOW_ARMOR.apply(texture);
   }
}
