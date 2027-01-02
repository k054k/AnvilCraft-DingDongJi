package com.dingdongji.mod.recipe;

import com.dingdongji.mod.init.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class AnchoredMobTransformRecipe implements Recipe<RecipeInput> {
   public static final MapCodec<AnchoredMobTransformRecipe> CODEC = RecordCodecBuilder.mapCodec(inst ->
      inst.group(
         BuiltInRegistries.ENTITY_TYPE.byNameCodec().listOf().fieldOf("inputs").forGetter(AnchoredMobTransformRecipe::inputs),
         ItemStackTemplate.CODEC.optionalFieldOf("input_item").forGetter(r -> r.inputItemTemplate),
         BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("result").forGetter(AnchoredMobTransformRecipe::result),
         ItemStackTemplate.CODEC.optionalFieldOf("result_item").forGetter(r -> r.resultItemTemplate),
         ItemStackTemplate.CODEC.optionalFieldOf("input_held").forGetter(r -> r.inputHeldTemplate),
         Variant.CODEC.codec().listOf().optionalFieldOf("variants", List.of()).forGetter(AnchoredMobTransformRecipe::variants)
      ).apply(inst, AnchoredMobTransformRecipe::new)
   );

   public static final StreamCodec<RegistryFriendlyByteBuf, AnchoredMobTransformRecipe> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.registry(Registries.ENTITY_TYPE).apply(ByteBufCodecs.list()), AnchoredMobTransformRecipe::inputs,
      ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), r -> r.inputItemTemplate,
      ByteBufCodecs.registry(Registries.ENTITY_TYPE), AnchoredMobTransformRecipe::result,
      ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), r -> r.resultItemTemplate,
      ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), r -> r.inputHeldTemplate,
      ByteBufCodecs.collection(java.util.ArrayList::new, Variant.STREAM_CODEC), AnchoredMobTransformRecipe::variants,
      AnchoredMobTransformRecipe::new
   );

   public static final RecipeSerializer<AnchoredMobTransformRecipe> SERIALIZER =
      new RecipeSerializer<>(CODEC, STREAM_CODEC);

   private final List<EntityType<?>> inputs;
   private final Optional<ItemStackTemplate> inputItemTemplate;
   private final EntityType<?> result;
   private final Optional<ItemStackTemplate> resultItemTemplate;
   private final Optional<ItemStackTemplate> inputHeldTemplate;
   private final List<Variant> variants;

   public AnchoredMobTransformRecipe(
      List<EntityType<?>> inputs,
      Optional<ItemStackTemplate> inputItemTemplate,
      EntityType<?> result,
      Optional<ItemStackTemplate> resultItemTemplate,
      Optional<ItemStackTemplate> inputHeldTemplate,
      List<Variant> variants
   ) {
      this.inputs = inputs;
      this.inputItemTemplate = inputItemTemplate;
      this.result = result;
      this.resultItemTemplate = resultItemTemplate;
      this.inputHeldTemplate = inputHeldTemplate;
      this.variants = variants;
   }

   public record Variant(ItemStackTemplate inputHeldTemplate, Optional<ItemStackTemplate> resultItemTemplate) {
      public static final MapCodec<Variant> CODEC = RecordCodecBuilder.mapCodec(inst ->
         inst.group(
            ItemStackTemplate.CODEC.fieldOf("input_held").forGetter(Variant::inputHeldTemplate),
            ItemStackTemplate.CODEC.optionalFieldOf("result_item").forGetter(Variant::resultItemTemplate)
         ).apply(inst, Variant::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, Variant> STREAM_CODEC = StreamCodec.composite(
         ItemStackTemplate.STREAM_CODEC, Variant::inputHeldTemplate,
         ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), Variant::resultItemTemplate,
         Variant::new
      );

      public ItemStack inputHeld() {
         return this.inputHeldTemplate.create();
      }

      public ItemStack resultItem() {
         return this.resultItemTemplate.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
      }
   }

   public List<EntityType<?>> inputs() {
      return this.inputs;
   }

   public EntityType<?> input() {
      return this.inputs.get(0);
   }

   public ItemStack inputItem() {
      return this.inputItemTemplate.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
   }

   public EntityType<?> result() {
      return this.result;
   }

   public ItemStack resultItem() {
      return this.resultItemTemplate.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
   }

   public ItemStack inputHeld() {
      return this.inputHeldTemplate.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
   }

   public List<Variant> variants() {
      return this.variants;
   }

   public boolean matchesHeld(LivingEntity entity) {
      return this.inputHeldTemplate.isEmpty() || entity.getMainHandItem().is(this.inputHeldTemplate.get().item());
   }

   public boolean matchesRecipe(LivingEntity entity) {
      if (!this.matchesHeld(entity)) {
         return false;
      }
      if (!this.variants.isEmpty()) {
         boolean any = false;
         for (Variant variant : this.variants) {
            if (entity.getMainHandItem().is(variant.inputHeldTemplate().item())) {
               any = true;
               break;
            }
         }
         if (!any) {
            return false;
         }
      }
      return true;
   }

   public Variant selectVariant(LivingEntity entity) {
      for (Variant variant : this.variants) {
         if (entity.getMainHandItem().is(variant.inputHeldTemplate().item())) {
            return variant;
         }
      }
      return null;
   }

   @Override
   public boolean matches(RecipeInput container, Level level) {
      return false;
   }

   @Override
   public ItemStack assemble(RecipeInput container) {
      return ItemStack.EMPTY;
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
   public RecipeSerializer<AnchoredMobTransformRecipe> getSerializer() {
      return ModRecipes.ANCHORED_MOB_TRANSFORM_SERIALIZER.get();
   }

   @Override
   public RecipeType<AnchoredMobTransformRecipe> getType() {
      return ModRecipes.ANCHORED_MOB_TRANSFORM_TYPE.get();
   }

   @Override
   public boolean isSpecial() {
      return true;
   }
}
