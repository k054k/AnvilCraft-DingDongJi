package com.dingdongji.mod.item;

import com.dingdongji.mod.KryptonMod;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ModArmorMaterials {
   public static final ResourceKey<EquipmentAsset> JI_ASSET = asset("ji");
   public static final ResourceKey<EquipmentAsset> ROYAL_STEEL_ASSET = asset("royal_steel");
   public static final ResourceKey<EquipmentAsset> EMBER_METAL_ASSET = asset("ember_metal");
   public static final ResourceKey<EquipmentAsset> FROST_METAL_ASSET = asset("frost_metal");
   public static final ResourceKey<EquipmentAsset> TRANSCENDIUM_ASSET = asset("transcendium");
   public static final ResourceKey<EquipmentAsset> SPECTRAL_ASSET = asset("spectral");
   public static final ResourceKey<EquipmentAsset> SQUAT_GENERATOR_ASSET = asset("squat_generator");

   private static final TagKey<Item> REPAIR_JI = repairTag("ji");
   private static final TagKey<Item> REPAIR_ROYAL_STEEL = repairTag("royal_steel");
   private static final TagKey<Item> REPAIR_EMBER_METAL = repairTag("ember_metal");
   private static final TagKey<Item> REPAIR_FROST_METAL = repairTag("frost_metal");
   private static final TagKey<Item> REPAIR_TRANSCENDIUM = repairTag("transcendium");
   private static final TagKey<Item> REPAIR_NONE = repairTag("none");

   public static final ArmorMaterial JI = new ArmorMaterial(
      15,
      defense(2, 6, 5, 2),
      10,
      SoundEvents.ARMOR_EQUIP_IRON,
      0.0F,
      0.0F,
      REPAIR_JI,
      JI_ASSET
   );
   public static final ArmorMaterial ROYAL_STEEL = new ArmorMaterial(
      33,
      defense(3, 8, 6, 3),
      10,
      SoundEvents.ARMOR_EQUIP_DIAMOND,
      2.0F,
      0.0F,
      REPAIR_ROYAL_STEEL,
      ROYAL_STEEL_ASSET
   );
   public static final ArmorMaterial EMBER_METAL = new ArmorMaterial(
      37,
      defense(3, 8, 6, 3),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      3.0F,
      0.1F,
      REPAIR_EMBER_METAL,
      EMBER_METAL_ASSET
   );
   public static final ArmorMaterial FROST_METAL = new ArmorMaterial(
      37,
      defense(3, 8, 6, 3),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      3.0F,
      0.1F,
      REPAIR_FROST_METAL,
      FROST_METAL_ASSET
   );
   public static final ArmorMaterial TRANSCENDIUM = new ArmorMaterial(
      150,
      defense(5, 10, 8, 5),
      15,
      SoundEvents.ARMOR_EQUIP_NETHERITE,
      5.0F,
      0.25F,
      REPAIR_TRANSCENDIUM,
      TRANSCENDIUM_ASSET
   );
   public static final ArmorMaterial SPECTRAL = new ArmorMaterial(
      15,
      defense(0, 0, 0, 0),
      15,
      SoundEvents.ARMOR_EQUIP_IRON,
      0.0F,
      0.0F,
      ItemTags.REPAIRS_IRON_ARMOR,
      SPECTRAL_ASSET
   );
   public static final ArmorMaterial SQUAT_GENERATOR = new ArmorMaterial(
      1,
      defense(0, 0, 2, 0),
      1,
      SoundEvents.ARMOR_EQUIP_IRON,
      0.0F,
      0.0F,
      REPAIR_NONE,
      SQUAT_GENERATOR_ASSET
   );

   private static ResourceKey<EquipmentAsset> asset(String name) {
      return ResourceKey.create(EquipmentAssets.ROOT_ID, KryptonMod.of(name));
   }

   private static TagKey<Item> repairTag(String name) {
      return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(KryptonMod.MOD_ID, "repairs_" + name));
   }

   private static Map<ArmorType, Integer> defense(int helmet, int chestplate, int leggings, int boots) {
      return Util.make(new EnumMap<>(ArmorType.class), map -> {
         map.put(ArmorType.HELMET, helmet);
         map.put(ArmorType.CHESTPLATE, chestplate);
         map.put(ArmorType.LEGGINGS, leggings);
         map.put(ArmorType.BOOTS, boots);
      });
   }
}
