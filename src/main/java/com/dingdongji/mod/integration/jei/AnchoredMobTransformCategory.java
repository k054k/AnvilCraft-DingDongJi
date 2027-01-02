package com.dingdongji.mod.integration.jei;

import com.dingdongji.mod.block.ModBlocks;
import com.dingdongji.mod.client.render.AnchoredBeaconRenderer;
import com.dingdongji.mod.recipe.AnchoredMobTransformRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lib.v2.rendering.gui.GuiRenderExtras;
import dev.dubhe.anvilcraft.client.init.ModRenderTypes;
import dev.dubhe.anvilcraft.client.support.RenderSupport;
import dev.dubhe.anvilcraft.integration.jei.util.JeiRenderHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

/**
 * "铭化信标内的生物转化"独立 JEI 分类（注册自己的配方类型与配方数据，
 * 完全不复用本体"腐化信标内的生物转化"配方）。
 */
public class AnchoredMobTransformCategory implements IRecipeCategory<RecipeHolder<AnchoredMobTransformRecipe>> {
   public static final IRecipeHolderType<AnchoredMobTransformRecipe> RECIPE_TYPE =
      IRecipeHolderType.create(
         Identifier.fromNamespaceAndPath("dingdongji", "anchored_mob_transform"));

   private static final int WIDTH = 162;
   private static final int HEIGHT = 82;
   private static final float BEACON_BEAM_BASE_Y = 48.0F;
   private static final float BEACON_BEAM_LENGTH = 4.8F;
   private static final Quaternionf ENTITY_ANGLE = new Quaternionf().rotationXYZ(0.43633232F, 0.0F, (float) Math.PI);

   /** 与本体 MobTransformCategory 完全相同的特殊实体预览参数
    *  (缩放倍率, y偏移, 向内偏移)。 */
   private record PreviewSettings(float scaleMultiplier, int yOffset, int inwardOffset) {
   }

   private static final PreviewSettings DEFAULT_SETTINGS = new PreviewSettings(1.0F, 0, 0);
   private static final Map<EntityType<?>, PreviewSettings> PREVIEW_SETTINGS = Map.of(
      EntityTypes.PHANTOM, new PreviewSettings(0.55F, 0, 0),
      EntityTypes.ELDER_GUARDIAN, new PreviewSettings(1.0F, 0, 16),
      EntityTypes.GIANT, new PreviewSettings(3.0F, 13, -7),
      EntityTypes.ALLAY, new PreviewSettings(1.4F, -6, 0),
      EntityTypes.VEX, new PreviewSettings(1.4F, -6, 0),
      EntityTypes.IRON_GOLEM, new PreviewSettings(1.35F, 0, 0),
      EntityTypes.WARDEN, new PreviewSettings(1.4F, 0, 0)
   );

   private final IDrawable icon;
   private final IDrawable arrow;
   private final IDrawable slotBackground;
   private final Component title;
   private final BlockState beaconState;
   private final Map<EntityType<?>, LivingEntity> entityCache = new HashMap<>();
   private ClientLevel cachedLevel;

   public AnchoredMobTransformCategory(IGuiHelper helper) {
      this.icon = helper.createDrawableIngredient(
         VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.ANCHORED_BEACON.get()));
      this.arrow = JeiRenderHelper.getArrowDefault(helper);
      this.slotBackground = JeiRenderHelper.getSlotDefault(helper);
      this.title = Component.translatable("jei.category.dingdongji.anchored_mob_transform");
      this.beaconState = ModBlocks.ANCHORED_BEACON.get().defaultBlockState();
   }

   @Override
   public IRecipeHolderType<AnchoredMobTransformRecipe> getRecipeType() {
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
   public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<AnchoredMobTransformRecipe> holder, IFocusGroup focuses) {
      AnchoredMobTransformRecipe recipe = holder.value();
      builder.addInvisibleIngredients(RecipeIngredientRole.CRAFTING_STATION)
         .addItemStack(new ItemStack(ModBlocks.ANCHORED_BEACON.get()));
      ItemStack heldDisplay = !recipe.inputHeld().isEmpty() ? recipe.inputHeld()
         : (!recipe.variants().isEmpty() ? recipe.variants().get(0).inputHeld() : recipe.inputItem());
      if (!heldDisplay.isEmpty()) {
         builder.addSlot(RecipeIngredientRole.INPUT, 53, 10)
            .setSlotName("input_item")
            .addItemStack(heldDisplay);
      }
      List<ItemStack> outputs = new ArrayList<>();
      if (!recipe.variants().isEmpty()) {
         for (AnchoredMobTransformRecipe.Variant variant : recipe.variants()) {
            if (!variant.resultItem().isEmpty()) {
               outputs.add(variant.resultItem());
            }
         }
      } else if (!recipe.resultItem().isEmpty()) {
         outputs.add(recipe.resultItem());
      }
      if (!outputs.isEmpty()) {
         builder.addSlot(RecipeIngredientRole.OUTPUT, 91, 10)
            .addItemStacks(outputs);
      }
   }

   @Override
   public void draw(
      RecipeHolder<AnchoredMobTransformRecipe> holder,
      IRecipeSlotsView view,
      GuiGraphicsExtractor gui,
      double mouseX,
      double mouseY
   ) {
      AnchoredMobTransformRecipe recipe = holder.value();
      RenderSupport.renderBlockAt(gui, this.beaconState, 81, 48, 12);
      renderBeaconBeam(gui);
      this.arrow.draw(gui, 54, 31);
      this.arrow.draw(gui, 92, 31);

      if (!recipe.inputItem().isEmpty() || !recipe.inputHeld().isEmpty() || !recipe.variants().isEmpty()) {
         this.slotBackground.draw(gui, 52, 9);
      }
      if (!recipe.resultItem().isEmpty() || !recipe.variants().isEmpty()) {
         this.slotBackground.draw(gui, 90, 9);
      }

      int index = 0;
      if (!recipe.variants().isEmpty()) {
         index = (int) (Util.getMillis() / 1500L % recipe.variants().size());
      }
      AnchoredMobTransformRecipe.Variant displayedVariant =
         recipe.variants().isEmpty() ? null : recipe.variants().get(index);
      EntityType<?> displayedInput = getDisplayedInput(recipe);
      ItemStack inputHeld = displayedVariant != null ? displayedVariant.inputHeld()
         : (!recipe.inputHeld().isEmpty() ? recipe.inputHeld() : recipe.inputItem());
      ItemStack resultHeld = displayedVariant != null ? displayedVariant.resultItem() : recipe.resultItem();
      renderEntity(gui, displayedInput, 27, 61, 1, inputHeld);
      renderEntity(gui, recipe.result(), 135, 61, -1, resultHeld);
   }

   /** 多输入配方循环显示：每 1.5 秒切换到下一个输入实体（与本体 getDisplayedResult 同机制）。 */
   private static EntityType<?> getDisplayedInput(AnchoredMobTransformRecipe recipe) {
      List<EntityType<?>> inputs = recipe.inputs();
      int index = (int) (Util.getMillis() / 1500L % inputs.size());
      return inputs.get(index);
   }

   /** 同本体 getEntity：按类型缓存实体，世界切换时重建。 */
   private LivingEntity getEntity(EntityType<?> type) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level == null) {
         return null;
      }
      if (level != this.cachedLevel) {
         this.entityCache.clear();
         this.cachedLevel = level;
      }
      return this.entityCache.computeIfAbsent(type, t -> {
         Entity entity = t.create(level, EntitySpawnReason.LOAD);
         if (!(entity instanceof LivingEntity living)) {
            return null;
         }
         living.setYRot(205.0F);
         living.yBodyRot = 205.0F;
         living.yHeadRot = 205.0F;
         return living;
      });
   }

   /** 与本体 MobTransformCategory.renderBeaconBeam 同款：通过 GuiRenderExtras 提交尖体光柱。 */
   private static void renderBeaconBeam(GuiGraphicsExtractor gui) {
      PoseStack pose = new PoseStack();
      pose.translate(0.0F, (20.0F - BEACON_BEAM_BASE_Y) / 12.0F, 0.0F);
      GuiRenderExtras.submitStructure(
         gui, BlockAndTintGetter.EMPTY, BlockPos.ZERO, BlockPos.ZERO,
         70, -12, 92, 52, 12, false, false, pose,
         (collector, matrices) -> {
            matrices.pushPose();
            matrices.translate(0.5, 0.5, 0.5);
            collector.submitCustomGeometry(
               matrices, ModRenderTypes.CORRUPTED_BEACON_BEAM,
               (last, vertices) -> AnchoredBeaconRenderer.renderBeam(
                  vertices, last, 0.0F, 0.0F, 0.0F, BEACON_BEAM_LENGTH, 0.65F)
            );
            matrices.popPose();
         }
      );
   }

   @Override
   public void getTooltip(
      ITooltipBuilder tooltip,
      RecipeHolder<AnchoredMobTransformRecipe> holder,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY
   ) {
      if (mouseX >= 12 && mouseX <= 42 && mouseY >= 30 && mouseY <= 82) {
         tooltip.add(getDisplayedInput(holder.value()).getDescription());
      } else if (mouseX >= 120 && mouseX <= 150 && mouseY >= 30 && mouseY <= 82) {
         tooltip.add(holder.value().result().getDescription());
      }
   }

   /**
    * 与本体 MobTransformCategory.renderEntity 完全同源。
    */
   private void renderEntity(GuiGraphicsExtractor gui, EntityType<?> type, int x, int y, int inwardDirection, ItemStack held) {
      LivingEntity living = getEntity(type);
      if (living == null) {
         return;
      }
      living.setItemInHand(InteractionHand.MAIN_HAND, held.copy());
      living.tickCount = 0;
      living.setYRot(205.0F);
      living.yBodyRot = 205.0F;
      living.yHeadRot = 205.0F;
      var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
      var renderState = renderer.createRenderState(living, 1.0F);
      renderState.shadowPieces.clear();
      renderState.outlineColor = 0;
      living.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

      PreviewSettings settings = PREVIEW_SETTINGS.getOrDefault(type, DEFAULT_SETTINGS);
      Vector2f center = gui.pose().transformPosition(
         x + settings.inwardOffset() * inwardDirection, y + settings.yOffset(), new Vector2f());
      float guiScale = (float) Math.hypot(gui.pose().m00(), gui.pose().m01());
      float maxDimension = Math.max(living.getBbWidth(), living.getBbHeight());
      int baseScale = Math.clamp((int) (30.0F / maxDimension), 2, 24);
      int scale = Math.clamp(Math.round(baseScale * settings.scaleMultiplier()), 2, 32);
      int extent = Mth.ceil(Math.max(48.0F, maxDimension * scale + 8.0F) * guiScale);
      gui.entity(
         renderState, scale * guiScale, new Vector3f(), ENTITY_ANGLE, null,
         Mth.floor(center.x) - extent, Mth.floor(center.y) - extent,
         Mth.floor(center.x) + extent, Mth.floor(center.y) + extent
      );
   }
}
