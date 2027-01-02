package com.dingdongji.mod.mixin;

import com.dingdongji.mod.client.AfterimageManager;
import com.dingdongji.mod.client.ClientAbilityState;
import com.dingdongji.mod.client.PhantomSkinMerger;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 幻影状态第一人称手臂（MC 26.1.2 {@link AvatarRenderer#renderHand}）：
 * 单 pass 提交——使用合并后的单层皮肤贴图（隐藏袖子几何防重叠）并染幻灵色。
 */
@Mixin(AvatarRenderer.class)
public abstract class PhantomArmMixin {
   @Inject(
      method = "renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void ddj$phantomArmPasses(
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      Identifier skinTexture,
      ModelPart arm,
      boolean hasSleeve,
      CallbackInfo ci
   ) {
      if (!ClientAbilityState.isPhantom(Minecraft.getInstance().player)) {
         return;
      }
      ci.cancel();
      AvatarRenderer<?> self = (AvatarRenderer<?>) (Object) this;
      PlayerModel model = self.getModel();
      Identifier mergedSkin = PhantomSkinMerger.getMergedSkin(skinTexture);
      boolean showSleeve = mergedSkin == null && hasSleeve;
      arm.resetPose();
      arm.visible = true;
      model.leftSleeve.visible = showSleeve;
      model.rightSleeve.visible = showSleeve;
      model.leftArm.zRot = -0.1F;
      model.rightArm.zRot = 0.1F;
      Identifier texture = mergedSkin != null ? mergedSkin : skinTexture;
      submitNodeCollector.submitModelPart(
         arm,
         poseStack,
         RenderTypes.entityTranslucent(texture),
         lightCoords,
         OverlayTexture.NO_OVERLAY,
         null,
         AfterimageManager.PHANTOM_SKIN_COLOR,
         null
      );
   }
}
