package com.dingdongji.mod.client.render;

import com.dingdongji.mod.client.AfterimageManager;
import com.dingdongji.mod.entity.PhantomDecoyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;

/**
 * 幻灵替身渲染：直接借用主人玩家自己的 {@link AvatarRenderer} 在替身位置提取并提交渲染状态。
 * 皮肤（含 slim 模型/第二图层）、护甲、手持物、鞘翅、肩上鹦鹉与所有 AddLayers 挂件全部原样呈现；
 * 披风通过 {@code ownerState.showCape = false} 隐藏，不随本体移动飘动。
 * 主人不在线（换维度/退出）时回退到本地 {@link PlayerModel} 渲染。
 */
public class PhantomDecoyRenderer extends HumanoidMobRenderer<PhantomDecoyEntity, AvatarRenderState, PlayerModel> {
   private final PlayerModel wideModel;
   private final PlayerModel slimModel;

   public PhantomDecoyRenderer(EntityRendererProvider.Context context) {
      super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
      this.wideModel = this.model;
      this.slimModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> new PlayerModel(part, false)),
            context.getEquipmentRenderer()
         )
      );
   }

   @Override
   public AvatarRenderState createRenderState() {
      return new DecoyRenderState();
   }

   @Override
   public void extractRenderState(PhantomDecoyEntity entity, AvatarRenderState baseState, float partialTicks) {
      super.extractRenderState(entity, baseState, partialTicks);
      if (!(baseState instanceof DecoyRenderState state)) {
         return;
      }
      UUID ownerId = entity.getOwner();
      AbstractClientPlayer owner = resolveOwner(ownerId);
      if (owner == null) {
         state.ownerState = null;
         state.ownerRenderer = null;
         state.skin = resolveSkin(ownerId);
         state.showCape = false;
         state.slim = state.skin.model() == PlayerModelType.SLIM;
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      var rawRenderer = mc.getEntityRenderDispatcher().getRenderer(owner);
      if (!(rawRenderer instanceof AvatarRenderer<?> rawAvatarRenderer)) {
         state.ownerState = null;
         state.ownerRenderer = null;
         state.skin = resolveSkin(ownerId);
         state.showCape = false;
         state.slim = state.skin.model() == PlayerModelType.SLIM;
         return;
      }
      @SuppressWarnings("unchecked")
      AvatarRenderer<AbstractClientPlayer> playerRenderer = (AvatarRenderer<AbstractClientPlayer>) rawAvatarRenderer;

      int savedHurtTime = owner.hurtTime;
      int savedHurtDuration = owner.hurtDuration;
      var savedPicked = mc.getEntityRenderDispatcher().crosshairPickEntity;
      float savedYRot = owner.getYRot();
      float savedXRot = owner.getXRot();
      float savedYRotO = owner.yRotO;
      float savedXRotO = owner.xRotO;
      float savedYHeadRot = owner.yHeadRot;
      float savedYHeadRotO = owner.yHeadRotO;
      float savedYBodyRot = owner.yBodyRot;
      float savedYBodyRotO = owner.yBodyRotO;
      Pose savedPose = owner.getPose();
      Object[] savedWalk = AfterimageManager.freezeWalkAnimation(owner, 0.0F, 0.0F);

      try {
         owner.hurtTime = entity.hurtTime;
         owner.hurtDuration = entity.hurtDuration;
         owner.setYRot(entity.getYRot());
         owner.yRotO = entity.yRotO;
         owner.setXRot(entity.getXRot());
         owner.xRotO = entity.xRotO;
         owner.yHeadRot = entity.yHeadRot;
         owner.yHeadRotO = entity.yHeadRotO;
         owner.yBodyRot = entity.yBodyRot;
         owner.yBodyRotO = entity.yBodyRotO;
         if (savedPose != Pose.STANDING) {
            owner.setPose(Pose.STANDING);
         }
         mc.getEntityRenderDispatcher().crosshairPickEntity = null;

         AvatarRenderState ownerState = playerRenderer.createRenderState(owner, partialTicks);
         ownerState.showCape = false;
         ownerState.nameTag = null;
         state.ownerState = ownerState;
         state.ownerRenderer = playerRenderer;
         state.skin = ownerState.skin;
         state.slim = ownerState.skin.model() == PlayerModelType.SLIM;
      } finally {
         mc.getEntityRenderDispatcher().crosshairPickEntity = savedPicked;
         owner.hurtTime = savedHurtTime;
         owner.hurtDuration = savedHurtDuration;
         owner.setYRot(savedYRot);
         owner.yRotO = savedYRotO;
         owner.setXRot(savedXRot);
         owner.xRotO = savedXRotO;
         owner.yHeadRot = savedYHeadRot;
         owner.yHeadRotO = savedYHeadRotO;
         owner.yBodyRot = savedYBodyRot;
         owner.yBodyRotO = savedYBodyRotO;
         owner.setPose(savedPose);
         AfterimageManager.restoreWalkAnimation(owner, savedWalk);
      }
   }

   @Override
   public void submit(AvatarRenderState baseState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      if (baseState instanceof DecoyRenderState state) {
         if (state.ownerState != null && state.ownerRenderer != null) {
            AfterimageManager.setRenderingAfterimage(true);
            try {
               state.ownerRenderer.submit(state.ownerState, poseStack, collector, camera);
            } finally {
               AfterimageManager.setRenderingAfterimage(false);
            }
            return;
         }

         this.model = state.slim ? this.slimModel : this.wideModel;
      }
      super.submit(baseState, poseStack, collector, camera);
   }

   /** 与本体 AvatarRenderer 一致的 0.9375 缩放（仅回退路径使用）。 */
   @Override
   protected void scale(AvatarRenderState state, PoseStack poseStack) {
      poseStack.scale(0.9375F, 0.9375F, 0.9375F);
   }

   private static @Nullable AbstractClientPlayer resolveOwner(@Nullable UUID owner) {
      if (owner == null) {
         return null;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return null;
      }
      for (AbstractClientPlayer player : mc.level.players()) {
         if (player.getUUID().equals(owner)) {
            return player;
         }
      }
      return null;
   }

   private static PlayerSkin resolveSkin(@Nullable UUID owner) {
      if (owner != null) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(owner);
            if (info != null) {
               return info.getSkin();
            }
         }
         return DefaultPlayerSkin.get(owner);
      }
      return DefaultPlayerSkin.get(Util.NIL_UUID);
   }

   @Override
   public Identifier getTextureLocation(AvatarRenderState state) {
      return state.skin.body().texturePath();
   }

   public static final class DecoyRenderState extends AvatarRenderState {
      public @Nullable AvatarRenderState ownerState;
      public @Nullable AvatarRenderer<AbstractClientPlayer> ownerRenderer;
      public boolean slim;
   }
}
