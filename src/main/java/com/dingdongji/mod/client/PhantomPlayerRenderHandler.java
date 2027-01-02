package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 幻灵套"幻影"状态的玩家本体渲染：不隐身，全身以幻灵色半透明单 pass 绘制。
 *
 * <p>在 26.1.2 的 RenderState/SubmitNodeCollector 管线中：
 * <ol>
 *   <li>{@link RenderPlayerEvent.Pre} 拦截幻影玩家并记录其 {@link AvatarRenderState}、
 *       {@link AvatarRenderer} 与相机相对 {@link PoseStack.Pose}；</li>
 *   <li>{@link RenderLevelStageEvent.AfterTranslucentFeatures} 阶段使用独立
 *       {@link SubmitNodeStorage} 与 {@link #DDJ_PHANTOM_BODY} 刷写该玩家：若合并单层皮肤就绪，
 *       临时关闭 {@code showHat/showJacket/showLeftPants/showRightPants/showLeftSleeve/showRightSleeve}
 *       并用合并贴图单 pass 绘制，完全消除第二图层叠色与闪烁。</li>
 * </ol>
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = KryptonMod.MOD_ID)
public final class PhantomPlayerRenderHandler {
   private static boolean renderingPhantom;
   /** 幻影本体专用独立 buffer，不与主 BufferSource 的排序/共享行为耦合。 */
   private static final BufferSource DDJ_PHANTOM_BODY =
      MultiBufferSource.immediate(new ByteBufferBuilder(1 << 22));
   private static final SubmitNodeStorage PHANTOM_STORAGE = new SubmitNodeStorage();
   private static final List<PendingPhantom> PENDING = new ArrayList<>();

   private record PendingPhantom(
      AvatarRenderState state,
      AvatarRenderer<?> renderer,
      PoseStack.Pose pose,
      Identifier skinTexture,
      Identifier mergedSkin
   ) {
   }

   private PhantomPlayerRenderHandler() {
   }

   @SubscribeEvent
   public static void onRenderPlayerPre(RenderPlayerEvent.Pre<?> event) {
      if (renderingPhantom || AfterimageManager.isRenderingAfterimage()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return;
      }
      AvatarRenderState state = event.getRenderState();
      Entity raw = mc.level.getEntity(state.id);
      if (!(raw instanceof AbstractClientPlayer player) || !ClientAbilityState.isPhantom(player)) {
         return;
      }

      event.setCanceled(true);
      Identifier skinTexture = state.skin.body().texturePath();
      Identifier mergedSkin = PhantomSkinMerger.getMergedSkin(skinTexture);
      PENDING.add(new PendingPhantom(
         state,
         event.getRenderer(),
         event.getPoseStack().last().copy(),
         skinTexture,
         mergedSkin
      ));
   }

   @SubscribeEvent
   public static void onAfterTranslucentFeatures(RenderLevelStageEvent.AfterTranslucentFeatures event) {
      if (PENDING.isEmpty()) {
         return;
      }
      CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
      List<PendingPhantom> batch = List.copyOf(PENDING);
      PENDING.clear();

      for (PendingPhantom entry : batch) {
         renderPending(entry, camera);
      }
   }

   private static void renderPending(PendingPhantom entry, CameraRenderState camera) {
      AvatarRenderState state = entry.state;
      int savedLight = state.lightCoords;
      boolean savedHat = state.showHat;
      boolean savedJacket = state.showJacket;
      boolean savedLeftPants = state.showLeftPants;
      boolean savedRightPants = state.showRightPants;
      boolean savedLeftSleeve = state.showLeftSleeve;
      boolean savedRightSleeve = state.showRightSleeve;

      if (entry.mergedSkin != null) {
         state.showHat = false;
         state.showJacket = false;
         state.showLeftPants = false;
         state.showRightPants = false;
         state.showLeftSleeve = false;
         state.showRightSleeve = false;
      }
      state.lightCoords = 15728880;

      PoseStack pose = new PoseStack();
      pose.last().set(entry.pose);

      renderingPhantom = true;
      AfterimageManager.setRenderingAfterimage(true);
      AfterimageManager.setPhantomBody(true);
      PHANTOM_STORAGE.clear();
      try {
         entry.renderer.submit(state, pose, PHANTOM_STORAGE, camera);
         BufferSource tinted = AfterimageManager.phantomBodyTintBufferSource(
            DDJ_PHANTOM_BODY, entry.skinTexture, entry.mergedSkin
         );
         AfterimageManager.flushSubmitStorage(PHANTOM_STORAGE, tinted);
         DDJ_PHANTOM_BODY.endBatch();
      } finally {
         PHANTOM_STORAGE.clear();
         AfterimageManager.setPhantomBody(false);
         AfterimageManager.setRenderingAfterimage(false);
         renderingPhantom = false;
         state.lightCoords = savedLight;
         state.showHat = savedHat;
         state.showJacket = savedJacket;
         state.showLeftPants = savedLeftPants;
         state.showRightPants = savedRightPants;
         state.showLeftSleeve = savedLeftSleeve;
         state.showRightSleeve = savedRightSleeve;
      }
   }
}
