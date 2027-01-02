package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import dev.anvilcraft.lib.v2.rendering.foundation.FeatureRendering;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;

@EventBusSubscriber(value = Dist.CLIENT, modid = KryptonMod.MOD_ID)
public final class AfterimageManager {
   private static final int LIFETIME = 10;
   /** 幻灵色：取模组既定幻灵相位蓝 0x7187F5（偏蓝，非紫色）。 */
   private static final int TINT_R = 113;
   private static final int TINT_G = 135;
   private static final int TINT_B = 245;
   /** 幻影状态本体渲染透明度：比飞行虚影略高（本体需要持续可见）。 */
   private static final int PHANTOM_SKIN_ALPHA = 100;
   private static final int PHANTOM_GEAR_ALPHA = 160;
   /** 供第一人称手臂（PhantomArmMixin）直接提交染色模型部件使用（ARGB）。 */
   public static final int PHANTOM_SKIN_COLOR =
      (PHANTOM_SKIN_ALPHA << 24) | (TINT_R << 16) | (TINT_G << 8) | TINT_B;

   public static final RenderPipeline AFTERIMAGE_PIPELINE = RenderPipelines.entity(
         new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE, null)
      )
      .toBuilder()
      .withLocation(KryptonMod.of("pipeline/afterimage"))
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withCull(true)
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
      .build();

   private static final Function<Identifier, RenderType> AFTERIMAGE_SKIN =
      Util.memoize(tex -> createAfterimageType("ddj_afterimage_skin", tex, false));
   private static final Function<Identifier, RenderType> AFTERIMAGE_GEAR =
      Util.memoize(tex -> createAfterimageType("ddj_afterimage_gear", tex, true));
   private static final Function<Identifier, RenderType> PHANTOM_ENTITY = Util.memoize(tex ->
      RenderType.create(
         "ddj_phantom_entity",
         RenderSetup.nonOitBuilder(
               RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_CULL, null))
            )
            .withTexture("Sampler0", tex)
            .useLightmap()
            .useOverlay()
            .sortOnUpload()
            .createRenderSetup()
      )
   );

   private static final List<AfterimageManager.Snapshot> SNAPSHOTS = new ArrayList<>();
   private static final SubmitNodeStorage TEMP_STORAGE = new SubmitNodeStorage();

   private static boolean renderingAfterimage;
   private static boolean tintingRender;
   private static boolean phantomBody;
   private static long lastCaptureMs;
   private static ClientLevel trackedLevel;
   private static Field walkSpeedOldField;
   private static Field walkSpeedField;
   private static Field walkPositionField;
   private static boolean walkReflectionFailed;
   private static Field renderTypeStateField;
   private static Field renderSetupTexturesField;
   private static Field textureBindingLocationField;
   private static boolean textureReflectionFailed;

   private AfterimageManager() {
   }

   public static boolean isRenderingAfterimage() {
      return renderingAfterimage;
   }

   public static void setRenderingAfterimage(boolean value) {
      renderingAfterimage = value;
   }

   public static boolean isTintingRender() {
      return tintingRender;
   }

   public static boolean isPhantomBody() {
      return phantomBody;
   }

   public static void setPhantomBody(boolean value) {
      phantomBody = value;
   }

   /** 幻影本体单 pass 染色收集器封装（供 26.4.1 SubmitNodeCollector 管线使用）。 */
   public static SubmitNodeCollector phantomBodyCollector(
      SubmitNodeCollector delegate,
      Identifier skinTexture,
      Identifier mergedSkin
   ) {
      return new TintedSubmitCollector(
         delegate, skinTexture, mergedSkin, TINT_R, TINT_G, TINT_B, PHANTOM_SKIN_ALPHA, PHANTOM_GEAR_ALPHA, true
      );
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level != null && !mc.isPaused() && mc.player != null) {
         if (!KryptonMod.CLIENT_CONFIG.flightAfterImage) {
            if (!SNAPSHOTS.isEmpty()) {
               SNAPSHOTS.clear();
            }
            return;
         }

         if (level != trackedLevel) {
            SNAPSHOTS.clear();
            trackedLevel = level;
         }

         long now = Util.getMillis();
         SNAPSHOTS.removeIf(img -> now - img.bornAt > 500L || level.getEntity(img.ownerId) == null);
         if (now - lastCaptureMs >= 100L) {
            lastCaptureMs = now;
            for (Player player : level.players()) {
               if (player instanceof AbstractClientPlayer
                  && !player.isCreative()
                  && !player.isSpectator()
                  && player.isAlive()
                  && player.tickCount >= 20
                  && IonocraftBootsClientHandler.getSyncedMode(player.getId()) == 2
                  && !(player.distanceToSqr(mc.player) > 9216.0)) {
                  Vec3 mv = player.getDeltaMovement();
                  if (!(mv.x * mv.x + mv.z * mv.z < 9.0E-4)) {
                     SNAPSHOTS.add(new AfterimageManager.Snapshot(player, now));
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent.AfterLevel event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null || SNAPSHOTS.isEmpty()) {
         return;
      }

      boolean firstPerson = mc.options.getCameraType() == CameraType.FIRST_PERSON;
      int localId = mc.player.getId();
      long now = Util.getMillis();
      float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      CameraRenderState cameraState = event.getLevelRenderState().cameraRenderState;
      Vec3 camPos = cameraState.pos;
      List<AfterimageManager.RenderEntry> entries = new ArrayList<>();

      for (AfterimageManager.Snapshot snap : SNAPSHOTS) {
         if (snap.ownerId != localId || !firstPerson) {
            Entity raw = mc.level.getEntity(snap.ownerId);
            if (raw instanceof AbstractClientPlayer player) {
               float age = (float)(now - snap.bornAt) / 50.0F;
               float lifeFactor = Math.max(0.0F, 1.0F - age / (float) LIFETIME);
               if (lifeFactor > 0.0F) {
                  Vec3 cur = player.getPosition(partialTick);
                  Vec3 off = snap.vel.scale(age);
                  double rx = cur.x - off.x;
                  double ry = cur.y - off.y;
                  double rz = cur.z - off.z;
                  double distSqr = (rx - camPos.x) * (rx - camPos.x) + (ry - camPos.y) * (ry - camPos.y) + (rz - camPos.z) * (rz - camPos.z);
                  entries.add(new AfterimageManager.RenderEntry(snap, player, rx, ry, rz, lifeFactor, distSqr));
               }
            }
         }
      }

      if (entries.isEmpty()) {
         return;
      }

      entries.sort((a, b) -> Double.compare(b.distSqr, a.distSqr));

      var matrices = RenderSystem.getModelViewStack();
      matrices.pushMatrix().set(event.getModelViewMatrix());
      PoseStack pose = new PoseStack();

      try {
         for (AfterimageManager.RenderEntry e : entries) {
            float lifeFactor = e.lifeFactor;
            int skinAlpha = (int)(80.0F * lifeFactor);
            int gearAlpha = (int)(150.0F * Math.pow(lifeFactor, 1.5));
            SubmitNodeCollector tinted = new TintedSubmitCollector(
               TEMP_STORAGE, e.player.getSkin().body().texturePath(), null, 170, 80, 255, skinAlpha, gearAlpha, false
            );
            pose.pushPose();
            pose.translate(e.rx - camPos.x, e.ry - camPos.y, e.rz - camPos.z);
            renderFrozen(mc, e.player, e.snap, pose, cameraState, tinted);
            pose.popPose();
            FeatureRendering.draw(mc.gameRenderer.featureRenderDispatcher(), TEMP_STORAGE, mc.gameRenderer.mainRenderTarget());
         }
      } finally {
         matrices.popMatrix();
      }
   }

   private static void renderFrozen(
      Minecraft mc,
      AbstractClientPlayer player,
      AfterimageManager.Snapshot snap,
      PoseStack pose,
      CameraRenderState cameraState,
      SubmitNodeCollector collector
   ) {
      int savedTickCount = player.tickCount;
      float yRot = player.getYRot();
      float xRot = player.getXRot();
      float yRotO = player.yRotO;
      float xRotO = player.xRotO;
      float yHeadRot = player.yHeadRot;
      float yHeadRotO = player.yHeadRotO;
      float yBodyRot = player.yBodyRot;
      float yBodyRotO = player.yBodyRotO;
      int hurtTime = player.hurtTime;
      int deathTime = player.deathTime;
      Pose poseEnum = player.getPose();
      Object[] savedWalk = freezeWalkAnimation(player, snap.limbPos, snap.limbSpeed);
      Entity savedPicked = mc.getEntityRenderDispatcher().crosshairPickEntity;

      try {
         player.tickCount = snap.tickCount;
         player.setYRot(snap.yRot);
         player.yRotO = snap.yRot;
         player.setXRot(snap.xRot);
         player.xRotO = snap.xRot;
         player.yHeadRot = snap.yHeadRot;
         player.yHeadRotO = snap.yHeadRot;
         player.yBodyRot = snap.yBodyRot;
         player.yBodyRotO = snap.yBodyRot;
         player.hurtTime = 0;
         player.deathTime = 0;
         if (poseEnum != Pose.STANDING) {
            player.setPose(Pose.STANDING);
         }

         mc.getEntityRenderDispatcher().crosshairPickEntity = null;
         var rawRenderer = mc.getEntityRenderDispatcher().getRenderer(player);
         if (!(rawRenderer instanceof AvatarRenderer<?> rawAvatarRenderer)) {
            return;
         }
         @SuppressWarnings("unchecked")
         AvatarRenderer<AbstractClientPlayer> renderer = (AvatarRenderer<AbstractClientPlayer>) rawAvatarRenderer;
         AvatarRenderState state = renderer.createRenderState(player, 0.0F);
         state.lightCoords = 15728880;
         state.shadowPieces.clear();
         state.outlineColor = 0;
         state.nameTag = null;
         if (snap.helmet) {
            state.showHat = false;
         }
         if (snap.chestplate) {
            state.showJacket = false;
            state.showLeftSleeve = false;
            state.showRightSleeve = false;
         }
         if (snap.leggings || snap.boots) {
            state.showLeftPants = false;
            state.showRightPants = false;
         }

         renderingAfterimage = true;
         tintingRender = true;
         try {
            renderer.submit(state, pose, collector, cameraState);
         } finally {
            renderingAfterimage = false;
            tintingRender = false;
         }
      } finally {
         player.tickCount = savedTickCount;
         player.setYRot(yRot);
         player.yRotO = yRotO;
         player.setXRot(xRot);
         player.xRotO = xRotO;
         player.yHeadRot = yHeadRot;
         player.yHeadRotO = yHeadRotO;
         player.yBodyRot = yBodyRot;
         player.yBodyRotO = yBodyRotO;
         player.hurtTime = hurtTime;
         player.deathTime = deathTime;
         player.setPose(poseEnum);
         mc.getEntityRenderDispatcher().crosshairPickEntity = savedPicked;
         restoreWalkAnimation(player, savedWalk);
      }
   }

   private static boolean hasArmorInSlot(Player player, EquipmentSlot slot) {
      ItemStack stack = player.getItemBySlot(slot);
      if (stack.isEmpty()) {
         return false;
      }
      Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
      return equippable != null && equippable.slot() == slot;
   }

   private static void initWalkReflection() {
      if (!walkReflectionFailed) {
         try {
            Class<?> cls = Class.forName("net.minecraft.world.entity.WalkAnimationState");
            walkSpeedOldField = cls.getDeclaredField("speedOld");
            walkSpeedField = cls.getDeclaredField("speed");
            walkPositionField = cls.getDeclaredField("position");
            walkSpeedOldField.setAccessible(true);
            walkSpeedField.setAccessible(true);
            walkPositionField.setAccessible(true);
         } catch (Exception var1) {
            walkReflectionFailed = true;
         }
      }
   }

   /** 冻结走路动画到指定帧（残影/替身重绘复用）。返回保存的旧状态。 */
   public static Object[] freezeWalkAnimation(Player player, float limbPos, float limbSpeed) {
      initWalkReflection();
      if (walkReflectionFailed) {
         return null;
      } else {
         try {
            Object state = player.walkAnimation;
            Object[] old = new Object[]{walkSpeedOldField.get(state), walkSpeedField.get(state), walkPositionField.get(state)};
            walkSpeedOldField.setFloat(state, limbSpeed);
            walkSpeedField.setFloat(state, limbSpeed);
            walkPositionField.setFloat(state, limbPos);
            return old;
         } catch (Exception var5) {
            walkReflectionFailed = true;
            return null;
         }
      }
   }

   /** 恢复 {@link #freezeWalkAnimation} 保存的走路动画状态。 */
   public static void restoreWalkAnimation(Player player, Object[] saved) {
      if (saved != null && !walkReflectionFailed) {
         try {
            Object state = player.walkAnimation;
            walkSpeedOldField.setFloat(state, (Float)saved[0]);
            walkSpeedField.setFloat(state, (Float)saved[1]);
            walkPositionField.setFloat(state, (Float)saved[2]);
         } catch (Exception var3) {
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static Identifier textureOf(RenderType type) {
      if (textureReflectionFailed) {
         return null;
      }
      try {
         if (renderTypeStateField == null) {
            renderTypeStateField = RenderType.class.getDeclaredField("state");
            renderTypeStateField.setAccessible(true);
            renderSetupTexturesField = RenderSetup.class.getDeclaredField("textures");
            renderSetupTexturesField.setAccessible(true);
            Class<?> bindingClass = Class.forName("net.minecraft.client.renderer.rendertype.RenderSetup$TextureBinding");
            textureBindingLocationField = bindingClass.getDeclaredField("location");
            textureBindingLocationField.setAccessible(true);
         }

         Object setup = renderTypeStateField.get(type);
         if (setup == null) {
            return null;
         }
         Map<String, Object> textures = (Map<String, Object>) renderSetupTexturesField.get(setup);
         if (textures == null || textures.isEmpty()) {
            return null;
         }
         Object binding = textures.get("Sampler0");
         if (binding == null) {
            binding = textures.values().iterator().next();
         }
         return (Identifier) textureBindingLocationField.get(binding);
      } catch (Throwable t) {
         textureReflectionFailed = true;
         return null;
      }
   }

   private static RenderType createAfterimageType(String name, Identifier tex, boolean polygonOffset) {
      RenderSetup.RenderSetupBuilder b = RenderSetup.nonOitBuilder(AFTERIMAGE_PIPELINE)
         .withTexture("Sampler0", tex)
         .useOverlay()
         .useLightmap()
         .sortOnUpload();
      if (polygonOffset) {
         b.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING);
      }
      return RenderType.create(name, b.createRenderSetup());
   }

   private static final class RenderEntry {
      final AfterimageManager.Snapshot snap;
      final AbstractClientPlayer player;
      final double rx;
      final double ry;
      final double rz;
      final float lifeFactor;
      final double distSqr;

      RenderEntry(AfterimageManager.Snapshot snap, AbstractClientPlayer player, double rx, double ry, double rz, float lifeFactor, double distSqr) {
         this.snap = snap;
         this.player = player;
         this.rx = rx;
         this.ry = ry;
         this.rz = rz;
         this.lifeFactor = lifeFactor;
         this.distSqr = distSqr;
      }
   }

   public static final class Snapshot {
      final double x;
      final double y;
      final double z;
      final int ownerId;
      final long bornAt;
      final int tickCount;
      final float yRot;
      final float xRot;
      final float yHeadRot;
      final float yBodyRot;
      final float limbPos;
      final float limbSpeed;
      final Pose pose;
      final Vec3 vel;
      final boolean helmet;
      final boolean chestplate;
      final boolean leggings;
      final boolean boots;

      Snapshot(Player p, long bornAt) {
         Vec3 pos = p.getPosition(1.0F);
         this.x = pos.x;
         this.y = pos.y;
         this.z = pos.z;
         this.ownerId = p.getId();
         this.bornAt = bornAt;
         this.vel = p.getDeltaMovement();
         this.tickCount = p.tickCount;
         this.yRot = p.getYRot();
         this.xRot = p.getXRot();
         this.yHeadRot = p.yHeadRot;
         this.yBodyRot = p.yBodyRot;
         this.limbPos = p.walkAnimation.position(1.0F);
         this.limbSpeed = p.walkAnimation.speed(1.0F);
         this.pose = p.getPose();
         this.helmet = hasArmorInSlot(p, EquipmentSlot.HEAD);
         this.chestplate = hasArmorInSlot(p, EquipmentSlot.CHEST);
         this.leggings = hasArmorInSlot(p, EquipmentSlot.LEGS);
         this.boots = hasArmorInSlot(p, EquipmentSlot.FEET);
      }
   }

   private static class TintedOrderedCollector implements OrderedSubmitNodeCollector {
      protected final OrderedSubmitNodeCollector target;
      protected final Identifier skinTexture;
      protected final Identifier mergedSkin;
      protected final int r;
      protected final int g;
      protected final int b;
      protected final int skinAlpha;
      protected final int gearAlpha;
      protected final boolean phantomMode;

      TintedOrderedCollector(
         OrderedSubmitNodeCollector target,
         Identifier skinTexture,
         Identifier mergedSkin,
         int r,
         int g,
         int b,
         int skinAlpha,
         int gearAlpha,
         boolean phantomMode
      ) {
         this.target = target;
         this.skinTexture = skinTexture;
         this.mergedSkin = mergedSkin;
         this.r = r;
         this.g = g;
         this.b = b;
         this.skinAlpha = skinAlpha;
         this.gearAlpha = gearAlpha;
         this.phantomMode = phantomMode;
      }

      private RenderType rewriteType(RenderType original, boolean isSkin, Identifier tex) {
         if (tex == null) {
            return original;
         }
         if (this.phantomMode) {
            Identifier outTex = (isSkin && this.mergedSkin != null) ? this.mergedSkin : tex;
            return PHANTOM_ENTITY.apply(outTex);
         }
         return isSkin ? AFTERIMAGE_SKIN.apply(tex) : AFTERIMAGE_GEAR.apply(tex);
      }

      private int tintColor(boolean isSkin) {
         int alpha = isSkin ? this.skinAlpha : this.gearAlpha;
         return ((alpha & 0xFF) << 24) | ((this.r & 0xFF) << 16) | ((this.g & 0xFF) << 8) | (this.b & 0xFF);
      }

      @Override
      public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
      }

      @Override
      public void submitNameTag(PoseStack poseStack, Vec3 offset, int yOffset, Component text, boolean seeThrough, int light, CameraRenderState camera) {
      }

      @Override
      public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence text, boolean dropShadow, Font.DisplayMode displayMode, int light, int color, int backgroundColor, int outlineColor) {
      }

      @Override
      public void submitTextBackground(PoseStack poseStack, float x0, float y0, float x1, float y1, int backgroundColor, Font.DisplayMode displayMode, int light) {
      }

      @Override
      public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {
      }

      @Override
      public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState state) {
      }

      @Override
      public <S> void submitModel(
         Model<? super S> model,
         S state,
         PoseStack poseStack,
         RenderType renderType,
         int lightCoords,
         int overlayCoords,
         int tintColor,
         UvMapping uvMapping,
         int outlineColor
      ) {
         Identifier tex = textureOf(renderType);
         boolean isSkin = tex != null && tex.equals(this.skinTexture);
         RenderType outType = rewriteType(renderType, isSkin, tex);
         this.target.submitModel(model, state, poseStack, outType, 15728880, overlayCoords, tintColor(isSkin), uvMapping, 0);
      }

      @Override
      public <S> void submitCrumblingOverlay(
         Model<? super S> model,
         S state,
         PoseStack poseStack,
         RenderType renderType,
         int lightCoords,
         int overlayCoords,
         int tintColor,
         ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
      ) {
      }

      @Override
      public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state, int lightCoords) {
         this.target.submitMovingBlock(poseStack, state, 15728880);
      }

      @Override
      public void submitBlockModel(
         PoseStack poseStack,
         RenderType renderType,
         List<BlockStateModelPart> parts,
         int[] tintLayers,
         int lightCoords,
         int overlayCoords,
         int outlineColor
      ) {
         Identifier tex = textureOf(renderType);
         RenderType outType = rewriteType(renderType, false, tex);
         this.target.submitBlockModel(poseStack, outType, parts, tintLayers, 15728880, overlayCoords, 0);
      }

      @Override
      public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, int progress, boolean isTranslucent) {
      }

      @Override
      public void submitShapeOutline(PoseStack poseStack, VoxelShape shape, RenderType renderType, int color, float lineWidth, boolean seeThrough) {
      }

      @Override
      public void submitItem(
         PoseStack poseStack,
         ItemDisplayContext displayContext,
         int lightCoords,
         int overlayCoords,
         int outlineColor,
         int[] tintLayers,
         ItemQuads quads,
         ItemStackRenderState.FoilType foilType
      ) {
         this.target.submitItem(poseStack, displayContext, 15728880, overlayCoords, 0, tintLayers, quads, foilType);
      }

      @Override
      public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
         Identifier tex = textureOf(renderType);
         boolean isSkin = tex != null && tex.equals(this.skinTexture);
         RenderType outType = rewriteType(renderType, isSkin, tex);
         int alpha = isSkin ? this.skinAlpha : this.gearAlpha;
         this.target.submitCustomGeometry(poseStack, outType, (pose, consumer) ->
            renderer.render(pose, new TintedVertexConsumer(consumer, this.r, this.g, this.b, alpha))
         );
      }

      @Override
      public void submitQuadParticleGroup(QuadParticleRenderState state) {
      }

      @Override
      public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState camera, boolean seeThrough) {
      }
   }

   private static final class TintedSubmitCollector extends TintedOrderedCollector implements SubmitNodeCollector {
      private final SubmitNodeCollector collector;

      TintedSubmitCollector(
         SubmitNodeCollector collector,
         Identifier skinTexture,
         Identifier mergedSkin,
         int r,
         int g,
         int b,
         int skinAlpha,
         int gearAlpha,
         boolean phantomMode
      ) {
         super(collector, skinTexture, mergedSkin, r, g, b, skinAlpha, gearAlpha, phantomMode);
         this.collector = collector;
      }

      @Override
      public OrderedSubmitNodeCollector order(int order) {
         return new TintedOrderedCollector(
            this.collector.order(order),
            this.skinTexture,
            this.mergedSkin,
            this.r,
            this.g,
            this.b,
            this.skinAlpha,
            this.gearAlpha,
            this.phantomMode
         );
      }
   }

   private static final class TintedVertexConsumer implements VertexConsumer {
      private final VertexConsumer delegate;
      private final int r;
      private final int g;
      private final int b;
      private final int a;

      TintedVertexConsumer(VertexConsumer delegate, int r, int g, int b, int a) {
         this.delegate = delegate;
         this.r = r;
         this.g = g;
         this.b = b;
         this.a = a;
      }

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         return this;
      }

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         this.delegate.setColor(
            (red * this.r) / 255,
            (green * this.g) / 255,
            (blue * this.b) / 255,
            (alpha * this.a) / 255
         );
         return this;
      }

      @Override
      public VertexConsumer setColor(int color) {
         int srcA = (color >>> 24) & 0xFF;
         int srcR = (color >>> 16) & 0xFF;
         int srcG = (color >>> 8) & 0xFF;
         int srcB = color & 0xFF;
         return this.setColor(srcR, srcG, srcB, srcA);
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         this.delegate.setUv1(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         this.delegate.setUv2(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv3(float u, float v) {
         this.delegate.setUv3(u, v);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         this.delegate.setNormal(x, y, z);
         return this;
      }

      @Override
      public VertexConsumer setLineWidth(float lineWidth) {
         this.delegate.setLineWidth(lineWidth);
         return this;
      }
   }
}
