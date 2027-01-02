package com.dingdongji.mod.init;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.recipe.AnchoredMobTransformRecipe;
import com.dingdongji.mod.recipe.ItemPortalConversionRecipe;
import com.dingdongji.mod.recipe.PouchLeggingsRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
   public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
      DeferredRegister.create(Registries.RECIPE_TYPE, KryptonMod.MOD_ID);

   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
      DeferredRegister.create(Registries.RECIPE_SERIALIZER, KryptonMod.MOD_ID);

   public static final DeferredHolder<RecipeType<?>, RecipeType<ItemPortalConversionRecipe>> ITEM_PORTAL_CONVERSION_TYPE =
      RECIPE_TYPES.register("item_portal_conversion", () -> RecipeType.simple(KryptonMod.of("item_portal_conversion")));

   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ItemPortalConversionRecipe>> ITEM_PORTAL_CONVERSION_SERIALIZER =
      RECIPE_SERIALIZERS.register("item_portal_conversion", () -> ItemPortalConversionRecipe.SERIALIZER);

   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PouchLeggingsRecipe>> POUCH_LEGGINGS_SERIALIZER =
      RECIPE_SERIALIZERS.register("pouch_leggings", () -> PouchLeggingsRecipe.SERIALIZER);

   public static final DeferredHolder<RecipeType<?>, RecipeType<AnchoredMobTransformRecipe>> ANCHORED_MOB_TRANSFORM_TYPE =
      RECIPE_TYPES.register("anchored_mob_transform", () -> RecipeType.simple(KryptonMod.of("anchored_mob_transform")));

   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AnchoredMobTransformRecipe>> ANCHORED_MOB_TRANSFORM_SERIALIZER =
      RECIPE_SERIALIZERS.register("anchored_mob_transform", () -> AnchoredMobTransformRecipe.SERIALIZER);

   private ModRecipes() {
   }
}
