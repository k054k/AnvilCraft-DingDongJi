package com.dingdongji.mod.item;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.block.ModBlocks;
import com.dingdongji.mod.item.component.ComfortableComponent;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import com.dingdongji.mod.item.component.FrostWalkComponent;
import com.dingdongji.mod.item.component.GlowingVisionComponent;
import com.dingdongji.mod.item.component.HeatInsulationComponent;
import com.dingdongji.mod.item.component.LavaWalkerComponent;
import com.dingdongji.mod.item.component.MeaninglessComponent;
import com.dingdongji.mod.item.component.NeutronBarrierComponent;
import com.dingdongji.mod.item.component.RoyalSteelAffinityComponent;
import com.dingdongji.mod.item.template.CreateTemplateItem;
import com.dingdongji.mod.item.template.JiUpgradeTemplateItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ModItems {
   public static final Items ITEMS = DeferredRegister.createItems(KryptonMod.MOD_ID);

   private static final TagKey<Item> REPAIR_JI = TagKey.create(
      Registries.ITEM, Identifier.fromNamespaceAndPath(KryptonMod.MOD_ID, "repairs_ji")
   );

   public static final ToolMaterial JI_TOOL_MATERIAL = new ToolMaterial(
      BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, ToolMaterial.GOLD.enchantmentValue(), REPAIR_JI
   );

   public static final DeferredItem<Item> CREATE_TEMPLATE = ITEMS.registerItem(
      "create_template",
      props -> new CreateTemplateItem(
         props
            .rarity(Rarity.EPIC)
            .fireResistant()
            .component(ModComponents.CREATE_TEMPLATE_MODE.get(), CreateTemplateMode.DEFAULT)
      )
   );
   public static final Identifier CREATE_TEMPLATE_ID = Identifier.fromNamespaceAndPath(KryptonMod.MOD_ID, "create_template");

   public static final DeferredItem<BlockItem> JI_ANVIL = ITEMS.registerItem(
      "ji_anvil", props -> new BlockItem(ModBlocks.JI_ANVIL.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<BlackHoleSwordItem> BLACK_HOLE_SWORD = ITEMS.registerItem(
      "black_hole_sword", BlackHoleSwordItem::new
   );
   public static final DeferredItem<WhiteHoleSwordItem> WHITE_HOLE_SWORD = ITEMS.registerItem(
      "white_hole_sword", props -> new WhiteHoleSwordItem(props, 29)
   );
   public static final DeferredItem<BlockItem> KEJI_BLOCK = ITEMS.registerItem(
      "keji_block", props -> new BlockItem(ModBlocks.KEJI_BLOCK.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<BlockItem> HEAVY_GOLD_BLOCK = ITEMS.registerItem(
      "heavy_gold_block", props -> new BlockItem(ModBlocks.HEAVY_GOLD_BLOCK.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<CursedHeavyGoldBlockItem> CURSED_HEAVY_GOLD_BLOCK = ITEMS.registerItem(
      "cursed_heavy_gold_block",
      props -> new CursedHeavyGoldBlockItem(ModBlocks.CURSED_HEAVY_GOLD_BLOCK.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<EnchantedHeavyGoldBlockItem> ENCHANTED_HEAVY_GOLD_BLOCK = ITEMS.registerItem(
      "enchanted_heavy_gold_block",
      props -> new EnchantedHeavyGoldBlockItem(ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<SupercooledFrostMetalBlockItem> SUPERCOOLED_FROST_METAL_BLOCK = ITEMS.registerItem(
      "supercooled_frost_metal_block",
      props -> new SupercooledFrostMetalBlockItem(ModBlocks.SUPERCOOLED_FROST_METAL_BLOCK.get(), props.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<BlockItem> ANCHORED_BEACON = ITEMS.registerItem(
      "anchored_beacon",
      props -> new BlockItem(ModBlocks.ANCHORED_BEACON.get(), props.useBlockDescriptionPrefix().rarity(Rarity.RARE))
   );
   public static final DeferredItem<Item> JI_INGOT = ITEMS.registerItem("ji_ingot", Item::new);
   public static final DeferredItem<Item> JI_UPGRADE = ITEMS.registerItem("ji_upgrade", JiUpgradeTemplateItem::new);

   public static final DeferredItem<Item> JI_SWORD = ITEMS.registerItem(
      "ji_sword", props -> new Item(props.sword(JI_TOOL_MATERIAL, 3.0F, -2.4F).attributes(createJiSwordAttributes()))
   );
   public static final DeferredItem<Item> JI_PICKAXE = ITEMS.registerItem(
      "ji_pickaxe", props -> new Item(props.pickaxe(JI_TOOL_MATERIAL, 1.0F, -2.8F))
   );

   public static final DeferredItem<Item> JI_HELMET = ITEMS.registerItem(
      "ji_helmet", props -> new Item(armorProps(props, ModArmorMaterials.JI, ArmorType.HELMET, 165))
   );
   public static final DeferredItem<Item> JI_CHESTPLATE = ITEMS.registerItem(
      "ji_chestplate", props -> new Item(armorProps(props, ModArmorMaterials.JI, ArmorType.CHESTPLATE, 240))
   );
   public static final DeferredItem<Item> JI_LEGGINGS = ITEMS.registerItem(
      "ji_leggings", props -> new Item(armorProps(props, ModArmorMaterials.JI, ArmorType.LEGGINGS, 225))
   );
   public static final DeferredItem<Item> JI_BOOTS = ITEMS.registerItem(
      "ji_boots", props -> new Item(armorProps(props, ModArmorMaterials.JI, ArmorType.BOOTS, 195))
   );

   public static final DeferredItem<Item> ROYAL_STEEL_HELMET = ITEMS.registerItem(
      "royal_steel_helmet",
      props -> new Item(armorProps(props, ModArmorMaterials.ROYAL_STEEL, ArmorType.HELMET, vanillaArmor(ArmorType.HELMET, 33)))
   );
   public static final DeferredItem<Item> ROYAL_STEEL_CHESTPLATE = ITEMS.registerItem(
      "royal_steel_chestplate",
      props -> new Item(
         armorProps(props, ModArmorMaterials.ROYAL_STEEL, ArmorType.CHESTPLATE, vanillaArmor(ArmorType.CHESTPLATE, 33))
            .component(ModComponents.ROYAL_STEEL_AFFINITY.get(), RoyalSteelAffinityComponent.INSTANCE)
      )
   );
   public static final DeferredItem<Item> ROYAL_STEEL_LEGGINGS = ITEMS.registerItem(
      "royal_steel_leggings",
      props -> new Item(armorProps(props, ModArmorMaterials.ROYAL_STEEL, ArmorType.LEGGINGS, vanillaArmor(ArmorType.LEGGINGS, 33)))
   );
   public static final DeferredItem<Item> ROYAL_STEEL_BOOTS = ITEMS.registerItem(
      "royal_steel_boots",
      props -> new Item(
         armorProps(props, ModArmorMaterials.ROYAL_STEEL, ArmorType.BOOTS, vanillaArmor(ArmorType.BOOTS, 33))
            .component(ModComponents.COMFORTABLE.get(), ComfortableComponent.INSTANCE)
      )
   );

   public static final DeferredItem<Item> FROST_METAL_HELMET = ITEMS.registerItem(
      "frost_metal_helmet",
      props -> new Item(
         armorProps(props, ModArmorMaterials.FROST_METAL, ArmorType.HELMET, vanillaArmor(ArmorType.HELMET, 37))
            .component(ModComponents.MEANINGLESS.get(), MeaninglessComponent.DEFAULT)
      )
   );
   public static final DeferredItem<Item> FROST_METAL_CHESTPLATE = ITEMS.registerItem(
      "frost_metal_chestplate",
      props -> new Item(
         armorProps(props, ModArmorMaterials.FROST_METAL, ArmorType.CHESTPLATE, vanillaArmor(ArmorType.CHESTPLATE, 37))
            .component(ModComponents.MEANINGLESS.get(), MeaninglessComponent.DEFAULT)
      )
   );
   public static final DeferredItem<Item> FROST_METAL_LEGGINGS = ITEMS.registerItem(
      "frost_metal_leggings",
      props -> new Item(
         armorProps(props, ModArmorMaterials.FROST_METAL, ArmorType.LEGGINGS, vanillaArmor(ArmorType.LEGGINGS, 37))
            .component(ModComponents.MEANINGLESS.get(), MeaninglessComponent.DEFAULT)
      )
   );
   public static final DeferredItem<FrostMetalBootsItem> FROST_METAL_BOOTS = ITEMS.registerItem(
      "frost_metal_boots",
      props -> new FrostMetalBootsItem(
         armorProps(props, ModArmorMaterials.FROST_METAL, ArmorType.BOOTS, vanillaArmor(ArmorType.BOOTS, 37))
            .component(ModComponents.MEANINGLESS.get(), MeaninglessComponent.DEFAULT)
            .component(ModComponents.FROST_WALK.get(), FrostWalkComponent.INSTANCE)
      )
   );

   public static final DeferredItem<Item> EMBER_METAL_HELMET = ITEMS.registerItem(
      "ember_metal_helmet",
      props -> new Item(
         armorProps(props, ModArmorMaterials.EMBER_METAL, ArmorType.HELMET, vanillaArmor(ArmorType.HELMET, 37))
            .fireResistant()
            .component(ModComponents.HEAT_INSULATION.get(), HeatInsulationComponent.INSTANCE)
      )
   );
   public static final DeferredItem<Item> EMBER_METAL_CHESTPLATE = ITEMS.registerItem(
      "ember_metal_chestplate",
      props -> new Item(
         armorProps(props, ModArmorMaterials.EMBER_METAL, ArmorType.CHESTPLATE, vanillaArmor(ArmorType.CHESTPLATE, 37))
            .fireResistant()
      )
   );
   public static final DeferredItem<Item> EMBER_METAL_LEGGINGS = ITEMS.registerItem(
      "ember_metal_leggings",
      props -> new Item(
         armorProps(props, ModArmorMaterials.EMBER_METAL, ArmorType.LEGGINGS, vanillaArmor(ArmorType.LEGGINGS, 37))
            .fireResistant()
      )
   );
   public static final DeferredItem<Item> EMBER_METAL_BOOTS = ITEMS.registerItem(
      "ember_metal_boots",
      props -> new Item(
         armorProps(props, ModArmorMaterials.EMBER_METAL, ArmorType.BOOTS, vanillaArmor(ArmorType.BOOTS, 37))
            .fireResistant()
            .component(ModComponents.LAVA_WALKER.get(), LavaWalkerComponent.INSTANCE)
      )
   );

   public static final DeferredItem<Item> TRANSCENDIUM_HELMET = ITEMS.registerItem(
      "transcendium_helmet",
      props -> new Item(
         unbreakableArmor(props, ModArmorMaterials.TRANSCENDIUM, ArmorType.HELMET)
            .fireResistant()
            .rarity(Rarity.EPIC)
            .component(ModComponents.GLOWING_VISION.get(), GlowingVisionComponent.DEFAULT)
      )
   );
   public static final DeferredItem<Item> TRANSCENDIUM_CHESTPLATE = ITEMS.registerItem(
      "transcendium_chestplate",
      props -> new Item(
         unbreakableArmor(props, ModArmorMaterials.TRANSCENDIUM, ArmorType.CHESTPLATE)
            .fireResistant()
            .rarity(Rarity.EPIC)
            .component(ModComponents.NEUTRON_BARRIER.get(), NeutronBarrierComponent.INSTANCE)
      )
   );
   public static final DeferredItem<Item> TRANSCENDIUM_LEGGINGS = ITEMS.registerItem(
      "transcendium_leggings",
      props -> new Item(
         unbreakableArmor(props, ModArmorMaterials.TRANSCENDIUM, ArmorType.LEGGINGS)
            .fireResistant()
            .rarity(Rarity.EPIC)
      )
   );
   public static final DeferredItem<TranscendiumBootsItem> TRANSCENDIUM_BOOTS = ITEMS.registerItem(
      "transcendium_boots",
      props -> new TranscendiumBootsItem(
         unbreakableArmor(props, ModArmorMaterials.TRANSCENDIUM, ArmorType.BOOTS)
            .fireResistant()
            .rarity(Rarity.EPIC)
      )
   );

   public static final DeferredItem<Item> SPECTRAL_HELMET = ITEMS.registerItem(
      "spectral_helmet", props -> new Item(spectralArmorProperties(props, ArmorType.HELMET))
   );
   public static final DeferredItem<Item> SPECTRAL_CHESTPLATE = ITEMS.registerItem(
      "spectral_chestplate", props -> new Item(spectralArmorProperties(props, ArmorType.CHESTPLATE))
   );
   public static final DeferredItem<Item> SPECTRAL_LEGGINGS = ITEMS.registerItem(
      "spectral_leggings", props -> new Item(spectralArmorProperties(props, ArmorType.LEGGINGS))
   );
   public static final DeferredItem<Item> SPECTRAL_BOOTS = ITEMS.registerItem(
      "spectral_boots", props -> new Item(spectralArmorProperties(props, ArmorType.BOOTS))
   );

   public static final DeferredItem<Item> SMALL_POUCH = ITEMS.registerItem("small_pouch", PouchItem::new);
   public static final DeferredItem<Item> BIG_POUCH = ITEMS.registerItem("big_pouch", PouchItem::new);
   public static final DeferredItem<SquatGeneratorLeggingsItem> SQUAT_GENERATOR_LEGGINGS = ITEMS.registerItem(
      "squat_generator_leggings",
      props -> new SquatGeneratorLeggingsItem(
         props.humanoidArmor(ModArmorMaterials.SQUAT_GENERATOR, ArmorType.LEGGINGS)
            .component(DataComponents.ENCHANTABLE, null)
            .component(DataComponents.MAX_DAMAGE, null)
            .component(DataComponents.DAMAGE, null)
            .stacksTo(1)
      )
   );

   public static boolean isCreateTemplate(ItemStack stack) {
      return !stack.isEmpty() && stack.is(CREATE_TEMPLATE.get());
   }

   private static int vanillaArmor(ArmorType type, int multiplier) {
      return type.getDurability(multiplier);
   }

   private static Properties armorProps(Properties props, ArmorMaterial material, ArmorType type, int durability) {
      return props.humanoidArmor(material, type).durability(durability);
   }

   private static Properties unbreakableArmor(Properties props, ArmorMaterial material, ArmorType type) {
      return props.humanoidArmor(material, type)
         .durability(2031)
         .component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
   }

   private static Properties spectralArmorProperties(Properties props, ArmorType type) {
      return props.humanoidArmor(ModArmorMaterials.SPECTRAL, type)
         .durability(vanillaArmor(type, 15))
         .component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
   }

   private static ItemAttributeModifiers createJiSwordAttributes() {
      ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
      builder.add(
         Attributes.ATTACK_DAMAGE,
         new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 3.0 + JI_TOOL_MATERIAL.attackDamageBonus(), Operation.ADD_VALUE),
         EquipmentSlotGroup.MAINHAND
      );
      builder.add(
         Attributes.ATTACK_SPEED,
         new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, Operation.ADD_VALUE),
         EquipmentSlotGroup.MAINHAND
      );
      builder.add(
         Attributes.ENTITY_INTERACTION_RANGE,
         new AttributeModifier(Identifier.fromNamespaceAndPath(KryptonMod.MOD_ID, "ji_sword_entity_range"), 2.0, Operation.ADD_VALUE),
         EquipmentSlotGroup.MAINHAND
      );
      return builder.build();
   }
}
