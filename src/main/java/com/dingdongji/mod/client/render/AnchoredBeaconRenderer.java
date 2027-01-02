package com.dingdongji.mod.client.render;

import com.dingdongji.mod.block.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.dubhe.anvilcraft.client.init.ModRenderTypes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 铭化信标光柱渲染器：替换原版信标方块实体渲染器（原版信标委托给原版
 * {@link BeaconRenderer}，行为不变）。
 */
public class AnchoredBeaconRenderer implements BlockEntityRenderer<BeaconBlockEntity, AnchoredBeaconRenderer.AnchoredBeaconRenderState> {
   /** 光柱核心：偏白色。 */
   private static final float CORE_R = 1.00F;
   private static final float CORE_G = 1.00F;
   private static final float CORE_B = 0.95F;
   /** 光柱边缘辉光：金色。 */
   private static final float GLOW_R = 1.00F;
   private static final float GLOW_G = 0.85F;
   private static final float GLOW_B = 0.30F;
   /** 玻璃罩：黄偏紫。 */
   private static final int GLASS_COLOR = ARGB.colorFromFloat(0.30F, 1.00F, 0.75F, 0.82F);
   private static final int GLOW_LAYERS = 4;
   private static Block enchantedGold;

   private final BeaconRenderer<BeaconBlockEntity> vanilla;
   private final BlockState glassState;

   public AnchoredBeaconRenderer(BlockEntityRendererProvider.Context context) {
      this.vanilla = new BeaconRenderer<>();
      this.glassState = Blocks.CONCRETE.white().defaultBlockState();
   }

   @Override
   public AnchoredBeaconRenderState createRenderState() {
      return new AnchoredBeaconRenderState();
   }

   @Override
   public void extractRenderState(
      BeaconBlockEntity beacon,
      AnchoredBeaconRenderState state,
      float partialTicks,
      Vec3 cameraPosition,
      ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
   ) {
      BlockEntityRenderer.super.extractRenderState(beacon, state, partialTicks, cameraPosition, breakProgress);
      boolean anchored = beacon.getBlockState().is(ModBlocks.ANCHORED_BEACON.get());
      state.anchored = anchored;
      if (!anchored) {
         this.vanilla.extractRenderState(beacon, state, partialTicks, cameraPosition, breakProgress);
         state.glassQuads = List.of();
         state.hasBase = false;
         state.beamHeight = 0.0F;
         return;
      }

      List<BakedQuad> quads = new ArrayList<>();
      Minecraft client = Minecraft.getInstance();
      Level level = beacon.getLevel();
      if (client.level != null && level != null) {
         var model = client.getModelManager().getBlockStateModelSet().get(this.glassState);
         List<BlockStateModelPart> parts = new ArrayList<>();
         model.collectParts(client.level, beacon.getBlockPos(), this.glassState, client.level.getRandom(), parts);
         for (BlockStateModelPart part : parts) {
            for (Direction direction : Direction.values()) {
               quads.addAll(part.getQuads(direction));
            }
         }
      }
      state.glassQuads = List.copyOf(quads);

      if (level != null && hasEnchantedGoldBase(level, beacon.getBlockPos())) {
         state.hasBase = true;
         BlockPos pos = beacon.getBlockPos();
         state.beamHeight = (float) (scanBeamTop(level, pos) - pos.getY()) - 0.5F;
      } else {
         state.hasBase = false;
         state.beamHeight = 0.0F;
      }
   }

   @Override
   public void submit(
      AnchoredBeaconRenderState state,
      PoseStack pose,
      SubmitNodeCollector collector,
      CameraRenderState camera
   ) {
      if (!state.anchored) {
         this.vanilla.submit(state, pose, collector, camera);
         return;
      }
      if (!state.glassQuads.isEmpty()) {
         int light = state.lightCoords;
         pose.pushPose();
         pose.translate(0.005F, 0.005F, 0.005F);
         pose.scale(0.99F, 0.99F, 0.99F);
         collector.submitCustomGeometry(pose, ModRenderTypes.BEACON_GLASS, (last, consumer) -> {
            QuadInstance instance = new QuadInstance();
            instance.setColor(GLASS_COLOR);
            instance.setLightCoords(light);
            for (BakedQuad quad : state.glassQuads) {
               consumer.putBakedQuad(last, quad, instance);
            }
         });
         pose.popPose();
      }
      if (!state.hasBase || state.beamHeight <= 0.0F) {
         return;
      }
      float height = state.beamHeight;
      collector.submitCustomGeometry(
         pose,
         ModRenderTypes.CORRUPTED_BEACON_BEAM,
         (last, consumer) -> renderBeam(consumer, last, 0.5F, 0.5F, 0.5F, height)
      );
   }

   private static boolean hasEnchantedGoldBase(Level level, BlockPos pos) {
      BlockPos baseCenter = pos.below();
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            BlockState state = level.getBlockState(baseCenter.offset(dx, 0, dz));
            if (!state.is(ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get()) && !state.is(enchantedGoldBlock())) {
               return false;
            }
         }
      }
      return true;
   }

   /** 本体附魔金块（懒加载缓存，客户端使用时注册表已冻结）。 */
   private static Block enchantedGoldBlock() {
      if (enchantedGold == null) {
         enchantedGold = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("anvilcraft", "enchanted_gold_block"));
      }
      return enchantedGold;
   }

   private static int scanBeamTop(Level level, BlockPos pos) {
      int maxY = level.getMaxY();
      BlockPos.MutableBlockPos cursor = pos.above().mutable();
      while (cursor.getY() <= maxY) {
         BlockState state = level.getBlockState(cursor);
         if (state.getBeaconColorMultiplier(level, cursor, pos) == null
            && state.getLightDampening() >= 15
            && !state.is(Blocks.BEDROCK)) {
            return cursor.getY();
         }
         cursor.move(Direction.UP);
      }
      return maxY;
   }

   /** 与腐化信标一致：4 层辉光由外到内 + 1 层核心，顶点上乘 topAlphaFactor 在柱顶淡出。 */
   public static void renderBeam(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float height) {
      renderBeam(buffer, pose, x, y, z, height, 1.0F);
   }

   /** 与腐化信标一致：4 层辉光由外到内 + 1 层核心，顶点淡出在柱顶。 */
   public static void renderBeam(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float height, float scale) {
      float topY = y + height;
      for (int i = GLOW_LAYERS; i >= 1; i--) {
         float half = 0.08F + 0.06F * i * scale;
         float fade = 1.0F / (i + 1);
         fade *= fade;
         emitBeamPyramid(buffer, pose, x, y, z, half, topY, 0.45F * fade, 0.3F * fade, GLOW_R, GLOW_G, GLOW_B);
      }
      emitBeamPyramid(buffer, pose, x, y, z, 0.08F, topY, 0.82F, 0.25F, CORE_R, CORE_G, CORE_B);
   }

   /** 每面一个三角形：底部方形相邻两角 + 柱顶中心点，顶点上乘 topAlphaFactor。 */
   private static void emitBeamPyramid(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float half, float topY, float alpha, float topAlphaFactor, float r, float g, float b) {
      float[][] corners = {{x - half, z - half}, {x + half, z - half}, {x + half, z + half}, {x - half, z + half}};
      float topAlpha = alpha * topAlphaFactor;
      for (int i = 0; i < 4; i++) {
         float[] c0 = corners[i];
         float[] c1 = corners[(i + 1) % 4];
         buffer.addVertex(pose, c0[0], y, c0[1]).setColor(r, g, b, alpha);
         buffer.addVertex(pose, c1[0], y, c1[1]).setColor(r, g, b, alpha);
         buffer.addVertex(pose, x, topY, z).setColor(r, g, b, topAlpha);
      }
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   @Override
   public int getViewDistance() {
      return 256;
   }

   @Override
   public boolean shouldRender(BeaconBlockEntity beacon, Vec3 cameraPos) {
      return Vec3.atCenterOf(beacon.getBlockPos()).multiply(1.0, 0.0, 1.0)
         .closerThan(cameraPos.multiply(1.0, 0.0, 1.0), this.getViewDistance());
   }

   @Override
   public AABB getRenderBoundingBox(BeaconBlockEntity beacon) {
      BlockPos pos = beacon.getBlockPos();
      Level level = beacon.getLevel();
      int top = level != null ? level.getMaxY() + 1 : pos.getY() + 1;
      return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, top, pos.getZ() + 1);
   }

   public static final class AnchoredBeaconRenderState extends BeaconRenderState {
      public boolean anchored;
      public boolean hasBase;
      public float beamHeight;
      public List<BakedQuad> glassQuads = List.of();
   }
}
