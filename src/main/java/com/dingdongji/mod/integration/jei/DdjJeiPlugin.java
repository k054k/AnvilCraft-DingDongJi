package com.dingdongji.mod.integration.jei;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.block.ModBlocks;
import com.dingdongji.mod.init.ModRecipes;
import dev.dubhe.anvilcraft.integration.jei.AnvilCraftJeiPlugin;
import com.dingdongji.mod.recipe.ItemPortalConversionRecipe;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

@JeiPlugin
public class DdjJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID =
      ResourceLocation.fromNamespaceAndPath("dingdongji", "jei_plugin");

   @Override
   public @NonNull ResourceLocation getPluginUid() {
      return PLUGIN_UID;
   }

   @Override
   public void registerCategories(IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(
         new ItemPortalConversionCategory(registration.getJeiHelpers().getGuiHelper()),
         new TimeAnchorCategory(registration.getJeiHelpers().getGuiHelper()),
         new AnchoredMobTransformCategory(registration.getJeiHelpers().getGuiHelper())
      );
   }

   @Override
   public void registerRecipes(IRecipeRegistration registration) {
      // 信标转化为客户端静态展示配方（数据载体，不依赖存档配方管理器）；
      // 强制走本体"信标转化"分类（配方子类 + DdjBeaconConversionCategoryMixin 接管布槽/绘制）。
      // 本体 BeaconConversionCategory.registerRecipes 被 MixinBeaconConversionRegisterMixin
      // 取消，改由我方按"先己方、后本体"顺序一次性注册——本体 4 条腐化信标转化
      // 配方因此排在整个分类的最后面。
      List<dev.dubhe.anvilcraft.integration.jei.recipe.BeaconConversionRecipe> beaconConversions =
         new java.util.ArrayList<>(DdjBeaconConversionRecipe.getAll());
      beaconConversions.addAll(dev.dubhe.anvilcraft.integration.jei.recipe.BeaconConversionRecipe.getAllRecipes());
      registration.addRecipes(AnvilCraftJeiPlugin.BEACON_CONVERSION, beaconConversions);

      // 过冷浮霜金属块产超限合金：静态展示配方，走本体 item_inject 分类（tier 多产物渲染）
      registration.addRecipes(AnvilCraftJeiPlugin.ITEM_INJECT, SupercooledTranscendiumJeiRecipes.getAll());

      // 铭化信标"时定"配方（纯静态展示，不依赖存档连接）
      registration.addRecipes(TimeAnchorCategory.RECIPE_TYPE, TimeAnchorRecipe.getAll());

      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection == null) {
          KryptonMod.LOGGER.warn("[JEI] 无法注册物品传送门转换配方：客户端连接为空");
         return;
      }

      // 直接注册 RecipeHolder（不再 .map(value)）：JEI 借此提供配方 id
      // （F3+H）、书签以及催化剂关联——与铁砧 registerRecipes 写法一致。
      List<RecipeHolder<ItemPortalConversionRecipe>> recipes =
         connection.getRecipeManager()
            .getAllRecipesFor(ModRecipes.ITEM_PORTAL_CONVERSION_TYPE.get())
            .stream()
            .toList();
      registration.addRecipes(ItemPortalConversionCategory.RECIPE_TYPE, recipes);

      // 铭化信标光柱生物转化：独立注册的配方类型（input=被腐化生物，
      // result=转化前原生物），不复用本体腐化信标的 mob_transform 配方。
      List<RecipeHolder<com.dingdongji.mod.recipe.AnchoredMobTransformRecipe>> mobTransformRecipes =
         connection.getRecipeManager()
            .getAllRecipesFor(ModRecipes.ANCHORED_MOB_TRANSFORM_TYPE.get());
      registration.addRecipes(AnchoredMobTransformCategory.RECIPE_TYPE, mobTransformRecipes);
   }

   @Override
   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      // 与铁砧 portal_conversion 一致：末地传送门框架、黑曜石。
      registration.addRecipeCatalyst(new ItemStack(Blocks.END_PORTAL_FRAME),
         ItemPortalConversionCategory.RECIPE_TYPE);
      registration.addRecipeCatalyst(new ItemStack(Blocks.OBSIDIAN),
         ItemPortalConversionCategory.RECIPE_TYPE);
      // 信标转化催化剂（挂本体 RECIPE_TYPE，与本体配方同栏展示）
      registration.addRecipeCatalyst(new ItemStack(Items.BEACON),
         AnvilCraftJeiPlugin.BEACON_CONVERSION);
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.CURSED_HEAVY_GOLD_BLOCK.get()),
         AnvilCraftJeiPlugin.BEACON_CONVERSION);
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get()),
         AnvilCraftJeiPlugin.BEACON_CONVERSION);
      // 过冷浮霜金属块作为 item_inject（超限合金）入口催化剂，方便从方块查配方
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.SUPERCOOLED_FROST_METAL_BLOCK.get()),
         AnvilCraftJeiPlugin.ITEM_INJECT);
      // 铭化信标为生物反向转化入口催化剂（独立分类）
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.ANCHORED_BEACON.get()),
         AnchoredMobTransformCategory.RECIPE_TYPE);
      // 铭化信标为"时定"配方入口催化剂
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.ANCHORED_BEACON.get()),
         TimeAnchorCategory.RECIPE_TYPE);
      registration.addRecipeCatalyst(new ItemStack(ModBlocks.SUPERCOOLED_FROST_METAL_BLOCK.get()),
         TimeAnchorCategory.RECIPE_TYPE);
      registration.addRecipeCatalyst(new ItemStack(overheatedEmberItem()),
         TimeAnchorCategory.RECIPE_TYPE);
   }

   /**
    * 仅从 JEI 左侧物品栏隐藏过冷浮霜金属块与本体超温余烬金属块：
    * removeIngredientsAtRuntime 只作用于侧边物品列表（经实证，JEI
    * RecipeManager 不监听该移除事件），时定配方、催化剂、物品查询均不受影响。
    */
   @Override
   public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
      jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(
         VanillaTypes.ITEM_STACK,
         List.of(
            new ItemStack(ModBlocks.SUPERCOOLED_FROST_METAL_BLOCK.get()),
            new ItemStack(overheatedEmberItem())
         )
      );
   }

   private static Item overheatedEmberItem() {
      return BuiltInRegistries.ITEM.get(
         ResourceLocation.fromNamespaceAndPath("anvilcraft", "overheated_ember_metal_block"));
   }
}
