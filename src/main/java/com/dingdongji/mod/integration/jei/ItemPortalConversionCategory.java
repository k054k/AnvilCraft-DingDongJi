package com.dingdongji.mod.integration.jei;

import com.dingdongji.mod.recipe.ItemPortalConversionRecipe;
import com.mojang.blaze3d.platform.NativeImage;
import dev.dubhe.anvilcraft.integration.jei.util.JeiBlockIngredientUtil;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;

/**
 * "物品掉入传送门" 的 JEI 分类展示，物品槽机制与铁砧 AnvilCraft 的
 * {@code PortalConversionCategory}（方块掉入传送门）完全同源——直接复用其
 * 公共工具 {@link JeiBlockIngredientUtil}。
 */
public class ItemPortalConversionCategory
   implements IRecipeCategory<RecipeHolder<ItemPortalConversionRecipe>> {

   public static final IRecipeHolderType<ItemPortalConversionRecipe> RECIPE_TYPE =
      IRecipeHolderType.create(
         Identifier.fromNamespaceAndPath("dingdongji", "item_portal_conversion"));

   /** 槽位逻辑名（JeiBlockIngredientUtil 会自动加 anvilcraft:block_preview/ 前缀）。 */
   private static final String INPUT_SLOT = "ddj_input";
   private static final String OUTPUT_SLOT = "ddj_output";
   private static final String SLOT_NAME_PREFIX = "anvilcraft:block_preview/";

   /** 复用铁砧 jar 内资源，无需在 DDJ 重复打包纹理。 */
   private static final Identifier ANVIL_SLOT_DEFAULT =
      Identifier.fromNamespaceAndPath("anvilcraft", "textures/gui/jei/slot_default.png");
   private static final Identifier ANVIL_SLOT_PROB =
      Identifier.fromNamespaceAndPath("anvilcraft", "textures/gui/jei/slot_probability.png");
   private static final Identifier END_PORTAL_TEX =
      Identifier.fromNamespaceAndPath("anvilcraft", "textures/gui/jei/portal/end_portal.png");

   private static final int WIDTH = 162;
   private static final int HEIGHT = 64;
   /** 中间传送门展示区（x 起点 26，与铁砧一致）。 */
   private static final int PORTAL_X = 26;
   private static final int PORTAL_WIDTH = 110;
   private static final int PORTAL_HEIGHT = 64;

   private static final DecimalFormat FORMATTER = new DecimalFormat();
   private static final Map<Identifier, int[]> SIZE_CACHE = new HashMap<>();

   private final Component title;
   private final IDrawable icon;
   private final IDrawable slotDefault;
   private final IDrawable slotProbability;

   public ItemPortalConversionCategory(IGuiHelper helper) {
      this.title = Component.translatable("jei.category.dingdongji.item_portal_conversion");
      this.icon = helper.createDrawableIngredient(
         VanillaTypes.ITEM_STACK, new ItemStack(Blocks.END_PORTAL_FRAME));
      this.slotDefault = helper.drawableBuilder(ANVIL_SLOT_DEFAULT, 0, 0, 18, 18)
         .setTextureSize(18, 18).build();
      this.slotProbability = helper.drawableBuilder(ANVIL_SLOT_PROB, 0, 0, 18, 18)
         .setTextureSize(18, 18).build();
   }

   @Override
   public IRecipeHolderType<ItemPortalConversionRecipe> getRecipeType() {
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
   public void setRecipe(
      IRecipeLayoutBuilder builder,
      RecipeHolder<ItemPortalConversionRecipe> holder,
      IFocusGroup focuses
   ) {
      ItemPortalConversionRecipe recipe = holder.value();
      List<ItemStack> inputStacks = recipe.input().items()
         .map(itemHolder -> new ItemStack(itemHolder.value()))
         .toList();
      JeiBlockIngredientUtil.addSlot(
         builder, RecipeIngredientRole.INPUT, INPUT_SLOT, 4, 4, 18, 18, inputStacks);
      JeiBlockIngredientUtil.addSlot(
         builder, RecipeIngredientRole.OUTPUT, OUTPUT_SLOT, 142, 4, 18, 18,
         List.of(recipe.result().item())
      ).addRichTooltipCallback((slotView, tooltip) -> {
         float chance = recipe.result().chance();
         if (chance < 1.0F) {
            tooltip.add(Component.translatable(
               "gui.anvilcraft.category.chance", FORMATTER.format(chance * 100.0F))
               .withStyle(ChatFormatting.GRAY));
         }
      });
   }

   @Override
   public void createRecipeExtras(
      IRecipeExtrasBuilder builder,
      RecipeHolder<ItemPortalConversionRecipe> holder,
      IFocusGroup focuses
   ) {
      JeiBlockIngredientUtil.suppressHoverOverlays(builder);
   }

   @Override
   public void draw(
      RecipeHolder<ItemPortalConversionRecipe> holder,
      IRecipeSlotsView recipeSlotsView,
      GuiGraphicsExtractor gui,
      double mouseX,
      double mouseY
   ) {
      ItemPortalConversionRecipe recipe = holder.value();

      // 左槽底图（4,4）与槽内物品（标准 16×16，内缩 1px 至 (5,5)）。
      this.slotDefault.draw(gui, 4, 4);
      displayedItem(recipeSlotsView, INPUT_SLOT)
         .or(() -> recipe.input().items().findFirst().map(h -> new ItemStack(h.value())))
         .ifPresent(stack -> gui.item(stack, 5, 5));

      // 中间末地传送门：读真实像素尺寸，等比缩放（不放大）后在 110×64 区域居中。
      Minecraft minecraft = Minecraft.getInstance();
      int[] size = resolveSize(minecraft, END_PORTAL_TEX);
      float scale = Math.min(
         Math.min((float) PORTAL_WIDTH / size[0], (float) PORTAL_HEIGHT / size[1]), 1.0F);
      int renderW = Math.max(1, Math.round(size[0] * scale));
      int renderH = Math.max(1, Math.round(size[1] * scale));
      int x = PORTAL_X + (PORTAL_WIDTH - renderW) / 2;
      int y = (PORTAL_HEIGHT - renderH) / 2;
      gui.blit(
         RenderPipelines.GUI_TEXTURED, END_PORTAL_TEX, x, y, 0.0F, 0.0F,
         renderW, renderH, renderW, renderH
      );

      // 右槽：必定转化用普通槽，否则虚影概率槽；物品同样内缩 1px。
      IDrawable outputSlot = recipe.result().chance() >= 1.0F
         ? this.slotDefault : this.slotProbability;
      outputSlot.draw(gui, 142, 4);
      displayedItem(recipeSlotsView, OUTPUT_SLOT)
         .ifPresent(stack -> gui.item(stack, 143, 5));
   }

   @Override
   public void getTooltip(
      ITooltipBuilder tooltip,
      RecipeHolder<ItemPortalConversionRecipe> holder,
      IRecipeSlotsView recipeSlotsView,
      double mouseX,
      double mouseY
   ) {
      if (mouseX >= 24 && mouseX <= 138 && mouseY >= 0 && mouseY <= 64) {
         tooltip.add(Component.translatable(
            "gui.anvilcraft.category.portal_conversion.fall_through",
            Component.translatable("block.minecraft.end_portal")));
      }
   }

   /** 读取 JEI 当前正在该槽展示的物品（tag 多候选时随 JEI 轮播同步）。 */
   private static Optional<ItemStack> displayedItem(IRecipeSlotsView slotsView, String slotName) {
      return slotsView.findSlotByName(SLOT_NAME_PREFIX + slotName)
         .flatMap(IRecipeSlotView::getDisplayedItemStack);
   }

   /** 读取贴图原始像素尺寸并缓存；缺失时回退 84×53（末地门实测尺寸）。 */
   private static int[] resolveSize(Minecraft minecraft, Identifier location) {
      int[] cached = SIZE_CACHE.get(location);
      if (cached != null) {
         return cached;
      }
      int width = 84;
      int height = 53;
      try {
         Resource resource = minecraft.getResourceManager().getResource(location).orElse(null);
         if (resource != null) {
            try (NativeImage image = NativeImage.read(resource.open())) {
               width = Math.max(1, image.getWidth());
               height = Math.max(1, image.getHeight());
            }
         }
      } catch (IOException ignored) {
         // 贴图缺失或损坏时使用回退尺寸。
      }
      int[] size = new int[] {width, height};
      SIZE_CACHE.put(location, size);
      return size;
   }
}
