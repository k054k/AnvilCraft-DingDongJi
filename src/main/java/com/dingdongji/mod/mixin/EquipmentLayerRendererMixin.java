package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.AfterimageManager;
import com.dingdongji.mod.client.SpectralArmorRenderTypes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 幻灵套盔甲渲染重定向（MC 26.1.2 {@link EquipmentLayerRenderer} 管线）：
 * <ul>
 *   <li>幻影本体渲染期间直接取消幻灵装备资产的提交（人体本身即为幻影）；</li>
 *   <li>正常渲染（含替身，非残影染色）下，幻灵贴图提交为深度预 pass + 半透明 pass 双批次，
 *       实现半透明表面与自身重叠面剔除。</li>
 * </ul>
 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
   @Unique
   private static final String RENDER_LAYERS_DESC =
      "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
         + "Lnet/minecraft/resources/ResourceKey;"
         + "Lnet/minecraft/client/model/Model;"
         + "Ljava/lang/Object;"
         + "Lnet/minecraft/world/item/ItemStack;"
         + "Lcom/mojang/blaze3d/vertex/PoseStack;"
         + "Lnet/minecraft/client/renderer/SubmitNodeCollector;"
         + "ILnet/minecraft/resources/Identifier;II)V";

   @Unique
   private @Nullable Identifier ddj$lastLayerTexture;

   @Unique
   private static boolean ddj$isSpectralId(Identifier id) {
      return "dingdongji".equals(id.getNamespace()) && id.getPath().contains("spectral");
   }

   @Inject(method = RENDER_LAYERS_DESC, at = @At("HEAD"), cancellable = true, require = 1)
   private <S> void ddj$skipSpectralOnPhantomBody(
      EquipmentClientInfo.LayerType layerType,
      ResourceKey<EquipmentAsset> equipmentAssetId,
      Model<? super S> model,
      S state,
      ItemStack itemStack,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      @Nullable Identifier playerTextureOverride,
      int outlineColor,
      int order,
      CallbackInfo ci
   ) {
      this.ddj$lastLayerTexture = null;
      if (AfterimageManager.isPhantomBody() && ddj$isSpectralId(equipmentAssetId.identifier())) {
         ci.cancel();
      }
   }

   @ModifyExpressionValue(
      method = RENDER_LAYERS_DESC,
      at = @At(
         value = "INVOKE",
         target = "Lnet/neoforged/neoforge/client/ClientHooks;getArmorTexture(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;Lnet/minecraft/resources/Identifier;)Lnet/minecraft/resources/Identifier;"
      )
   )
   private Identifier ddj$captureArmorTexture(Identifier texture) {
      this.ddj$lastLayerTexture = texture;
      return texture;
   }

   @Redirect(
      method = RENDER_LAYERS_DESC,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
         ordinal = 0
      ),
      require = 1
   )
   private <S> void ddj$spectralArmorDualPass(
      OrderedSubmitNodeCollector collector,
      Model<? super S> model,
      S state,
      PoseStack poseStack,
      RenderType renderType,
      int lightCoords,
      int overlayCoords,
      int tintedColor,
      @Nullable TextureAtlasSprite sprite,
      int outlineColor,
      ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay
   ) {
      Identifier tex = this.ddj$lastLayerTexture;
      if (tex != null && ddj$isSpectralId(tex) && !AfterimageManager.isTintingRender()) {
         collector.submitModel(
            model, state, poseStack,
            SpectralArmorRenderTypes.spectralArmorDepth(tex),
            lightCoords, overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay
         );
         collector.submitModel(
            model, state, poseStack,
            SpectralArmorRenderTypes.spectralArmor(tex),
            lightCoords, overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay
         );
         return;
      }
      collector.submitModel(
         model, state, poseStack, renderType,
         lightCoords, overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay
      );
   }
}
