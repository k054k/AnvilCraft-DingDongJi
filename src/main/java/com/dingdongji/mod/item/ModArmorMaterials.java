package com.dingdongji.mod.item;

import com.dingdongji.mod.KryptonMod;
import java.util.EnumMap;
import java.util.List;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModArmorMaterials {
   public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "dingdongji");
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JI = ARMOR_MATERIALS.register(
      "ji", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 2);
                 map.put(Type.CHESTPLATE, 6);
                 map.put(Type.LEGGINGS, 5);
                 map.put(Type.BOOTS, 2);
              }), 10, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.JI_INGOT.get()), List.of(new Layer(KryptonMod.modLoc("ji"))), 0.0F, 0.0F)
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ROYAL_STEEL = ARMOR_MATERIALS.register(
      "royal_steel", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 3);
                 map.put(Type.CHESTPLATE, 8);
                 map.put(Type.LEGGINGS, 6);
                 map.put(Type.BOOTS, 3);
              }), 10, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> anvilCraftItem("royal_steel_ingot"), List.of(new Layer(KryptonMod.modLoc("royal_steel"))), 2.0F, 0.0F)
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EMBER_METAL = ARMOR_MATERIALS.register(
      "ember_metal", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 3);
                 map.put(Type.CHESTPLATE, 8);
                 map.put(Type.LEGGINGS, 6);
                 map.put(Type.BOOTS, 3);
              }), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> anvilCraftItem("ember_metal_ingot"), List.of(new Layer(KryptonMod.modLoc("ember_metal"))), 3.0F, 0.1F)
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FROST_METAL = ARMOR_MATERIALS.register(
      "frost_metal", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 3);
                 map.put(Type.CHESTPLATE, 8);
                 map.put(Type.LEGGINGS, 6);
                 map.put(Type.BOOTS, 3);
              }), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> anvilCraftItem("frost_metal_ingot"), List.of(new Layer(KryptonMod.modLoc("frost_metal"))), 3.0F, 0.1F)
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TRANSCENDIUM = ARMOR_MATERIALS.register(
      "transcendium",
      () -> new ArmorMaterial(
          Util.make(new EnumMap(Type.class), map -> {
                map.put(Type.HELMET, 5);
                map.put(Type.CHESTPLATE, 10);
                map.put(Type.LEGGINGS, 8);
                map.put(Type.BOOTS, 5);
             }), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> anvilCraftItem("transcendium_ingot"), List.of(new Layer(KryptonMod.modLoc("transcendium"))), 5.0F, 0.25F)
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SPECTRAL = ARMOR_MATERIALS.register(
      "spectral", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 0);
                 map.put(Type.CHESTPLATE, 0);
                 map.put(Type.LEGGINGS, 0);
                 map.put(Type.BOOTS, 0);
              }), 15, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(Items.IRON_INGOT), List.of(new Layer(KryptonMod.modLoc("spectral"))), 0.0F, 0.0F)
   );
   // 蹲起式发电器：工具定位，仅 2 点护甲（1 格盔甲图标）；ArmorItem 构造仍需材质占位。
   // 穿戴贴图走自定义模型（SquatGeneratorModel），材质层贴图不使用。
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SQUAT_GENERATOR = ARMOR_MATERIALS.register(
      "squat_generator", () -> new ArmorMaterial(
           Util.make(new EnumMap(Type.class), map -> {
                 map.put(Type.HELMET, 0);
                 map.put(Type.CHESTPLATE, 0);
                 map.put(Type.LEGGINGS, 2);
                 map.put(Type.BOOTS, 0);
              }), 0, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY, List.of(new Layer(KryptonMod.modLoc("squat_generator"))), 0.0F, 0.0F)
   );
   public static Holder<ArmorMaterial> holder(DeferredHolder<ArmorMaterial, ArmorMaterial> deferred) {
      return BuiltInRegistries.ARMOR_MATERIAL.getHolderOrThrow(deferred.getKey());
   }

   private static Ingredient anvilCraftItem(String path) {
      Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("anvilcraft:" + path));
      return item != Items.AIR ? Ingredient.of(item) : Ingredient.EMPTY;
   }
}
