package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/**
 * 幻灵套盔甲渲染类型，实现“半透明表面 + 自身重叠面剔除”。
 *
 * <p>深度预渲染双 pass：
 * <ul>
 *   <li>pass A spectral_armor_depth：cutout 镂空丢弃，不写颜色（WRITE_NONE）、只写深度；</li>
 *   <li>pass B spectral_armor_translucent：半透明混合、不写深度、LEQUAL 深度测试剔除自身背面。</li>
 * </ul>
 */
public final class SpectralArmorRenderTypes {
   private SpectralArmorRenderTypes() {
   }

   public static final RenderPipeline DEPTH_PIPELINE = RenderPipelines.entity(
         new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, null)
      )
      .toBuilder()
      .withLocation(KryptonMod.of("pipeline/spectral_armor_depth"))
      .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
      .withCull(false)
      .build();

   public static final RenderPipeline TRANSLUCENT_PIPELINE = RenderPipelines.entity(
         new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT, null)
      )
      .toBuilder()
      .withLocation(KryptonMod.of("pipeline/spectral_armor_translucent"))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
      .withCull(false)
      .build();

   /** pass A：只写深度。 */
   private static final Function<Identifier, RenderType> DEPTH_PREPASS = Util.memoize(texture ->
      RenderType.create(
         "spectral_armor_depth",
         RenderSetup.nonOitBuilder(DEPTH_PIPELINE)
            .withTexture("Sampler0", texture)
            .useLightmap()
            .useOverlay()
            .createRenderSetup()
      )
   );

   /** pass B：半透明 + 深度测试，重叠背面被 pass A 写入的深度剔除。 */
   private static final Function<Identifier, RenderType> TRANSLUCENT = Util.memoize(texture ->
      RenderType.create(
         "spectral_armor_translucent",
         RenderSetup.nonOitBuilder(TRANSLUCENT_PIPELINE)
            .withTexture("Sampler0", texture)
            .useLightmap()
            .useOverlay()
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup()
      )
   );

   /** pass A：深度预渲染 buffer。 */
   public static RenderType spectralArmorDepth(Identifier texture) {
      return DEPTH_PREPASS.apply(texture);
   }

   /** pass B：半透明 buffer。 */
   public static RenderType spectralArmor(Identifier texture) {
      return TRANSLUCENT.apply(texture);
   }
}
