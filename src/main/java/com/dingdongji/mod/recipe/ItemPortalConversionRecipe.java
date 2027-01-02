package com.dingdongji.mod.recipe;

import com.dingdongji.mod.init.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class ItemPortalConversionRecipe implements Recipe<RecipeInput> {
   public record Result(Item itemType, float chance) {
      public static final Codec<Result> CODEC = RecordCodecBuilder.create(inst ->
         inst.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(Result::itemType),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Result::chance)
         ).apply(inst, Result::new)
      );

      public static final StreamCodec<RegistryFriendlyByteBuf, Result> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.registry(Registries.ITEM), Result::itemType,
         ByteBufCodecs.FLOAT, Result::chance,
         Result::new
      );

      public static Result empty() {
         return new Result(Items.AIR, 0.0F);
      }

      public ItemStack item() {
         return this.itemType == Items.AIR ? ItemStack.EMPTY : new ItemStack(this.itemType);
      }

      public boolean roll(double random) {
         return random < (double) this.chance;
      }
   }

   public static final MapCodec<ItemPortalConversionRecipe> CODEC = RecordCodecBuilder.mapCodec(inst ->
      inst.group(
         Ingredient.CODEC.fieldOf("input").forGetter(ItemPortalConversionRecipe::input),
         Codec.STRING.fieldOf("portal").forGetter(r -> r.portalId.toString()),
         Result.CODEC.fieldOf("result").forGetter(ItemPortalConversionRecipe::result)
      ).apply(inst, (ingr, portalStr, res) ->
         new ItemPortalConversionRecipe(ingr, Identifier.parse(portalStr), res)
      )
   );

   public static final StreamCodec<RegistryFriendlyByteBuf, ItemPortalConversionRecipe> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC, ItemPortalConversionRecipe::input,
      ByteBufCodecs.STRING_UTF8.map(Identifier::parse, Identifier::toString),
      ItemPortalConversionRecipe::portalId,
      Result.STREAM_CODEC, ItemPortalConversionRecipe::result,
      ItemPortalConversionRecipe::new
   );

   public static final RecipeSerializer<ItemPortalConversionRecipe> SERIALIZER =
      new RecipeSerializer<>(CODEC, STREAM_CODEC);

   private final Ingredient input;
   private final Identifier portalId;
   private final Result result;

   public ItemPortalConversionRecipe(Ingredient input, Identifier portalId, Result result) {
      this.input = input;
      this.portalId = portalId;
      this.result = result;
   }

   public boolean matchesItem(ItemStack stack) {
      return this.input.test(stack);
   }

   public boolean matchesPortal(Identifier id) {
      return id == null || this.portalId.equals(id);
   }

   public Ingredient input() {
      return this.input;
   }

   public Identifier portalId() {
      return this.portalId;
   }

   public Result result() {
      return this.result;
   }

   @Override
   public boolean matches(RecipeInput container, Level level) {
      return container.size() > 0
         && container.getItem(0) != null
         && this.input.test(container.getItem(0));
   }

   @Override
   public ItemStack assemble(RecipeInput container) {
      return this.result.item();
   }

   @Override
   public boolean showNotification() {
      return false;
   }

   @Override
   public String group() {
      return "";
   }

   @Override
   public PlacementInfo placementInfo() {
      return PlacementInfo.NOT_PLACEABLE;
   }

   @Override
   public RecipeBookCategory recipeBookCategory() {
      return RecipeBookCategories.CRAFTING_MISC;
   }

   @Override
   public RecipeSerializer<ItemPortalConversionRecipe> getSerializer() {
      return ModRecipes.ITEM_PORTAL_CONVERSION_SERIALIZER.get();
   }

   @Override
   public RecipeType<ItemPortalConversionRecipe> getType() {
      return ModRecipes.ITEM_PORTAL_CONVERSION_TYPE.get();
   }

   @Override
   public boolean isSpecial() {
      return true;
   }
}
