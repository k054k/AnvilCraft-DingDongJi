package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.block.ModBlocks;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import dev.anvilcraft.lib.v2.rendering.foundation.FeatureRendering;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.BlockRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * 附魔重质金块的世界附魔光效（完全独立于本体 EnchantedGoldBlockGlints）。
 *
 * <p>双 pass 剔除镂空光效：
 * <ul>
 *   <li>pass A：cutout 模型几何只写深度（WRITE_NONE + 多边形偏移 -4/-6）；</li>
 *   <li>pass B：SheetedDecal 贴 glint，EQUAL 深度测试 + 相同偏移，只在 pass A 写入深度的像素处显示。</li>
 * </ul>
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = KryptonMod.MOD_ID)
public final class EnchantedHeavyGoldGlints {
   private static final int FULL_LIGHT = 15728880;
   private static final float GLINT_TEXTURE_SCALE = 0.0078125F;
   private static final double RENDER_DISTANCE_SQR = 64.0 * 64.0;
   private static final int RESCAN_INTERVAL = 20;
   private static final int RESCAN_RADIUS_CHUNKS = 2;

   private static final LongSet POSITIONS = new LongOpenHashSet();
   private static final List<BlockStateModelPart> SCRATCH_PARTS = new ArrayList<>();
   private static final SubmitNodeStorage DEPTH_STORAGE = new SubmitNodeStorage();
   private static final SubmitNodeStorage GLINT_STORAGE = new SubmitNodeStorage();
   private static ClientLevel trackedLevel;
   private static int tickCounter;

   /** pass A：cutout 模型几何只写深度，镂空像素随 shader discard 不写深度。 */
   public static final RenderPipeline DEPTH_MASK_PIPELINE = RenderPipelines.block(
         new RenderPipelines.BlockParameters(BlockRenderPipelineVariant.CUTOUT, null)
      )
      .toBuilder()
      .withLocation(KryptonMod.of("pipeline/enchanted_heavy_gold_depth"))
      .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
      .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true, -4.0F, -6.0F))
      .build();

   /** pass B：glint 贴片，EQUAL 深度测试——只在 pass A 写入了深度的像素上显示。 */
   public static final RenderPipeline GLINT_PIPELINE = RenderPipelines.GLINT.toBuilder()
      .withLocation(KryptonMod.of("pipeline/enchanted_heavy_gold_glint"))
      .withCull(false)
      .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false, -4.0F, -6.0F))
      .build();

   private static RenderType depthMask;
   private static RenderType glint;

   private static RenderType depthMaskRenderType() {
      if (depthMask == null) {
         depthMask = RenderType.create(
            "ddj_enchanted_heavy_gold_depth",
            RenderSetup.nonOitBuilder(DEPTH_MASK_PIPELINE)
               .withTexture("Sampler0", Sheets.BLOCKS_MAPPER.sheet())
               .useLightmap()
               .createRenderSetup()
         );
      }
      return depthMask;
   }

   private static RenderType glintRenderType() {
      if (glint == null) {
         glint = RenderType.create(
            "ddj_enchanted_heavy_gold_glint",
            RenderSetup.nonOitBuilder(GLINT_PIPELINE)
               .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
               .setTextureTransform(TextureTransform.GLINT_TEXTURING)
               .createRenderSetup()
         );
      }
      return glint;
   }

   private EnchantedHeavyGoldGlints() {
   }

   @SubscribeEvent
   public static void onChunkLoad(ChunkEvent.Load event) {
      if (event.getLevel() instanceof ClientLevel clientLevel && event.getChunk() instanceof LevelChunk chunk) {
         ensureLevel(clientLevel);
         scanChunk(clientLevel, chunk);
      }
   }

   /** 玩家放下附魔重质金块：立即收录位置，不等下一个 20 tick 重扫周期。 */
   @SubscribeEvent
   public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
      if (event.getLevel() instanceof ClientLevel clientLevel
         && event.getPlacedBlock().is(ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get())) {
         ensureLevel(clientLevel);
         POSITIONS.add(event.getPos().asLong());
      }
   }

   @SubscribeEvent
   public static void onClientLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ClientLevel clientLevel)) {
         return;
      }
      ensureLevel(clientLevel);
      if (++tickCounter % RESCAN_INTERVAL != 0) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return;
      }
      ChunkPos center = ChunkPos.containing(mc.player.blockPosition());
      for (int dx = -RESCAN_RADIUS_CHUNKS; dx <= RESCAN_RADIUS_CHUNKS; dx++) {
         for (int dz = -RESCAN_RADIUS_CHUNKS; dz <= RESCAN_RADIUS_CHUNKS; dz++) {
            int cx = center.x() + dx;
            int cz = center.z() + dz;
            if (clientLevel.getChunkSource().hasChunk(cx, cz)) {
               LevelChunk chunk = clientLevel.getChunk(cx, cz);
               scanChunk(clientLevel, chunk);
            }
         }
      }
   }

   private static void ensureLevel(ClientLevel level) {
      if (trackedLevel != level) {
         trackedLevel = level;
         POSITIONS.clear();
      }
   }

   /**
    * 供客户端 LevelChunk.setBlockState Mixin 在方块写入同帧调用：玩家放下附魔
    * 重质金块的当帧即收录位置，本帧渲染就出现光效，不必等 20 tick 增量重扫。
    */
   public static void addPosition(ClientLevel level, BlockPos pos) {
      ensureLevel(level);
      POSITIONS.add(pos.asLong());
   }

   /** section 调色盘预判：只有可能包含重金块的段才逐方块遍历。 */
   private static void scanChunk(ClientLevel level, LevelChunk chunk) {
      Block block = ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get();
      int minSectionY = level.getMinSectionY();
      LevelChunkSection[] sections = chunk.getSections();
      for (int i = 0; i < sections.length; i++) {
         LevelChunkSection section = sections[i];
         if (section == null || section.hasOnlyAir() || !section.maybeHas(state -> state.is(block))) {
            continue;
         }
         int baseX = chunk.getPos().getMinBlockX();
         int baseZ = chunk.getPos().getMinBlockZ();
         int baseY = (minSectionY + i) << 4;
         for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  if (section.getBlockState(x, y, z).is(block)) {
                     POSITIONS.add(BlockPos.asLong(baseX + x, baseY + y, baseZ + z));
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent.AfterLevel event) {
      if (POSITIONS.isEmpty()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level == null) {
         return;
      }
      Block block = ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get();
      Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
      RandomSource random = RandomSource.create(42L);
      QuadInstance quadInstance = new QuadInstance();
      quadInstance.setColor(-1);
      quadInstance.setLightCoords(FULL_LIGHT);
      quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);

      var matrices = RenderSystem.getModelViewStack();
      matrices.pushMatrix().set(event.getModelViewMatrix());
      PoseStack pose = new PoseStack();

      try {
         RenderType depthMaskType = depthMaskRenderType();
         RenderType glintType = glintRenderType();
         LongOpenHashSet removed = new LongOpenHashSet();
         boolean hasSubmitted = false;

         for (long posLong : POSITIONS) {
            BlockPos pos = BlockPos.of(posLong);
            BlockState state = level.getBlockState(pos);
            if (!state.is(block)) {
               removed.add(posLong);
               continue;
            }
            if (Vec3.atCenterOf(pos).distanceToSqr(camPos) > RENDER_DISTANCE_SQR) {
               continue;
            }

            SCRATCH_PARTS.clear();
            random.setSeed(42L);
            mc.getModelManager().getBlockStateModelSet().get(state)
               .collectParts(level, pos, state, random, SCRATCH_PARTS);
            List<BlockStateModelPart> snapshot = List.copyOf(SCRATCH_PARTS);

            pose.pushPose();
            pose.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);

            DEPTH_STORAGE.submitCustomGeometry(pose, depthMaskType, (matrix, depthConsumer) ->
               forEachVisibleQuad(snapshot, state, level, pos,
                  quad -> depthConsumer.putBakedQuad(matrix, quad, quadInstance))
            );
            GLINT_STORAGE.submitCustomGeometry(pose, glintType, (matrix, buffer) -> {
               VertexConsumer glintConsumer = new SheetedDecalTextureGenerator(buffer, matrix, GLINT_TEXTURE_SCALE);
               forEachVisibleQuad(snapshot, state, level, pos,
                  quad -> emitGlintQuad(matrix, glintConsumer, quad));
            });

            pose.popPose();
            hasSubmitted = true;
         }

         POSITIONS.removeAll(removed);
         if (hasSubmitted) {
            FeatureRendering.draw(mc.gameRenderer.featureRenderDispatcher(), DEPTH_STORAGE, mc.gameRenderer.mainRenderTarget());
            FeatureRendering.draw(mc.gameRenderer.featureRenderDispatcher(), GLINT_STORAGE, mc.gameRenderer.mainRenderTarget());
         }
      } finally {
         matrices.popMatrix();
      }
   }

   private interface QuadConsumer {
      void accept(BakedQuad quad);
   }

   private static void forEachVisibleQuad(
      List<BlockStateModelPart> parts,
      BlockState state,
      ClientLevel level,
      BlockPos pos,
      QuadConsumer out
   ) {
      for (BlockStateModelPart part : parts) {
         for (Direction direction : Direction.values()) {
            if (!Block.shouldRenderFace(level, pos, state, level.getBlockState(pos.relative(direction)), direction)) {
               continue;
            }
            for (BakedQuad quad : part.getQuads(direction)) {
               out.accept(quad);
            }
         }
         for (BakedQuad quad : part.getQuads(null)) {
            out.accept(quad);
         }
      }
   }

   private static void emitGlintQuad(PoseStack.Pose pose, VertexConsumer vertices, BakedQuad quad) {
      var normal = quad.direction().getUnitVec3i();
      for (int index = 0; index < 4; index++) {
         var point = quad.position(index);
         vertices.addVertex(pose, point.x(), point.y(), point.z())
            .setNormal(pose, normal.getX(), normal.getY(), normal.getZ());
      }
   }
}
