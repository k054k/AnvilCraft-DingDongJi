package com.dingdongji.mod.integration.jei;

import com.dingdongji.mod.block.ModBlocks;
import com.dingdongji.mod.client.render.AnchoredBeaconRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.math.Axis;
import dev.anvilcraft.lib.v2.rendering.gui.GuiRenderExtras;
import dev.dubhe.anvilcraft.client.init.ModRenderTypes;
import dev.dubhe.anvilcraft.client.support.RenderSupport;
import dev.dubhe.anvilcraft.integration.jei.util.JeiRenderHelper;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * "时定"JEI 分类：信标在下、被时定的方块在上方隔 3 格，中间光柱连接；
 * 左侧槽位放被时定方块的物品形式；上方方块剔除纹理名含 outline 的面片。
 */
public class TimeAnchorCategory implements IRecipeCategory<TimeAnchorRecipe> {

   public static final IRecipeType<TimeAnchorRecipe> RECIPE_TYPE =
      IRecipeType.create("dingdongji", "time_anchor", TimeAnchorRecipe.class);

   private static final int WIDTH = 162;
   private static final int HEIGHT = 64;

   private static final int SLOT_X = 25;
   private static final int SLOT_Y = 22;

   /** 信标中心锚点 y。 */
   private static final int BEACON_Y = 50;
   /** 上方时定方块中心锚点 y；方块底边约在 y=10。 */
   private static final int BEAM_GAP_Y = 10;
   /** 光柱高（缩放单位/格）：(50-10)/12 ≈ 3.34，柱尖正好没入方块底边。 */
   private static final float BEAM_HEIGHT = (BEACON_Y - BEAM_GAP_Y) / 12.0F;

   private final IDrawable icon;
   private final IDrawable slotDefault;
   private final Component title;
   private final BlockState beaconState;

   public TimeAnchorCategory(IGuiHelper helper) {
      this.icon = helper.createDrawableIngredient(
         VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.ANCHORED_BEACON.get()));
      this.slotDefault = JeiRenderHelper.getSlotDefault(helper);
      this.title = Component.translatable("jei.category.dingdongji.time_anchor");
      this.beaconState = ModBlocks.ANCHORED_BEACON.get().defaultBlockState();
   }

   @Override
   public IRecipeType<TimeAnchorRecipe> getRecipeType() {
      return RECIPE_TYPE;
   }

   @Override
   public Component getTitle() {
      return title;
   }

   @Override
   public IDrawable getIcon() {
      return icon;
   }

   @Override
   public int getWidth() {
      return WIDTH;
   }

   @Override
   public int getHeight() {
      return HEIGHT;
   }

   @Override
   public void setRecipe(IRecipeLayoutBuilder builder, TimeAnchorRecipe recipe, IFocusGroup focuses) {
      builder.addSlot(RecipeIngredientRole.INPUT, SLOT_X, SLOT_Y)
         .addItemStack(recipe.stack());
   }

   @Override
   public void draw(
      TimeAnchorRecipe recipe,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphicsExtractor gui,
      double mouseX,
      double mouseY
   ) {
      this.slotDefault.draw(gui, SLOT_X - 1, SLOT_Y - 1);
      RenderSupport.renderBlockAt(gui, this.beaconState, 81, BEACON_Y, 12);
      renderBeaconBeam(gui);
      renderBlockWithoutOutline(gui, recipe.state(), 81, BEAM_GAP_Y, 12);
   }

   /** 剔除 outline 光带面片，只渲染切面主体（避免光带层糊住方块），坐标与 RenderSupport.renderBlockAt 同源。 */
   private static void renderBlockWithoutOutline(GuiGraphicsExtractor gui, BlockState state, float x, float y, float scale) {
      Minecraft mc = Minecraft.getInstance();
      List<BlockStateModelPart> parts = new ArrayList<>();
      mc.getModelManager().getBlockStateModelSet().get(state)
         .collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state, RandomSource.create(42L), parts);
      List<BakedQuad> filteredQuads = new ArrayList<>();
      for (BlockStateModelPart part : parts) {
         for (Direction direction : Direction.values()) {
            collectNonOutlineQuads(part.getQuads(direction), filteredQuads);
         }
         collectNonOutlineQuads(part.getQuads(null), filteredQuads);
      }

      PoseStack previewPose = new PoseStack();
      previewPose.scale(-1.0F, 1.0F, -1.0F);
      previewPose.translate(-0.5, -0.5, 0.0);
      previewPose.mulPose(Axis.XP.rotationDegrees(-30.0F));
      previewPose.translate(0.5, 0.0, -0.5);
      previewPose.mulPose(Axis.YP.rotationDegrees(45.0F));
      previewPose.translate(-0.5, 0.0, 0.5);
      previewPose.translate(0.5, 0.5, -0.5);

      float resolution = Math.max(1.0F, Math.max(
         (float) Math.hypot(gui.pose().m00(), gui.pose().m01()),
         (float) Math.hypot(gui.pose().m10(), gui.pose().m11())));
      float extent = scale * 4.0F;
      gui.pose().pushMatrix();
      gui.pose().scale(1.0F / resolution, 1.0F / resolution);
      GuiRenderExtras.submitStructure(
         gui, BlockAndTintGetter.EMPTY, BlockPos.ZERO, BlockPos.ZERO,
         (x - extent) * resolution, (y - extent) * resolution,
         (x + extent) * resolution, (y + extent) * resolution,
         scale * resolution, false, false, previewPose,
         (collector, matrices) -> collector.submitCustomGeometry(
            matrices, ModRenderTypes.CUTOUT_BLOCK,
            (last, consumer) -> {
               QuadInstance instance = new QuadInstance();
               instance.setColor(-1);
               instance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
               instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
               for (BakedQuad quad : filteredQuads) {
                  consumer.putBakedQuad(last, quad, instance);
               }
            }
         )
      );
      gui.pose().popMatrix();
   }

   private static void collectNonOutlineQuads(List<BakedQuad> source, List<BakedQuad> out) {
      for (BakedQuad quad : source) {
         if (!quad.materialInfo().sprite().contents().name().getPath().contains("outline")) {
            out.add(quad);
         }
      }
   }

   /** 与本体 MobTransformCategory.renderBeaconBeam 同款：通过 GuiRenderExtras 提交尖体光柱。 */
   private static void renderBeaconBeam(GuiGraphicsExtractor gui) {
      PoseStack pose = new PoseStack();
      pose.translate(0.0F, (20.0F - BEACON_Y) / 12.0F, 0.0F);
      GuiRenderExtras.submitStructure(
         gui, BlockAndTintGetter.EMPTY, BlockPos.ZERO, BlockPos.ZERO,
         70, -12, 92, 52, 12, false, false, pose,
         (collector, matrices) -> {
            matrices.pushPose();
            matrices.translate(0.5, 0.5, 0.5);
            collector.submitCustomGeometry(
               matrices, ModRenderTypes.CORRUPTED_BEACON_BEAM,
               (last, vertices) -> AnchoredBeaconRenderer.renderBeam(
                  vertices, last, 0.0F, 0.0F, 0.0F, BEAM_HEIGHT, 0.65F)
            );
            matrices.popPose();
         }
      );
   }
}
