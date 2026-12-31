package com.dingdongji.mod.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class _TempLang {
    @SuppressWarnings("checkstyle:LineLength")
    public static void init(RegistrumLangProvider provider) {
        // block
        provider.add("block.dingdongji.ji_anvil", "Ji Anvil");
        provider.add("block.dingdongji.keji_block", "Keji Block");
        provider.add("block.dingdongji.heavy_gold_block", "Heavy Gold Block");
        provider.add("block.dingdongji.cursed_heavy_gold_block", "Heavy Cursed Gold Block");
        provider.add("block.dingdongji.enchanted_heavy_gold_block", "Heavy Enchanted Gold Block");
        provider.add("block.dingdongji.supercooled_frost_metal_block", "Supercooled Frost Metal Block");
        provider.add("block.dingdongji.anchored_beacon", "Inscribed Beacon");
        
        // item
        provider.add("item.dingdongji.ji_ingot", "Ji Ingot");
        provider.add("item.dingdongji.ji_upgrade", "Template");
        provider.add("item.dingdongji.ji_sword", "Ji Sword");
        provider.add("item.dingdongji.ji_pickaxe", "Ji Pickaxe");
        provider.add("item.dingdongji.ji_helmet", "Ji Helmet");
        provider.add("item.dingdongji.ji_chestplate", "Ji Chestplate");
        provider.add("item.dingdongji.ji_leggings", "Ji Leggings");
        provider.add("item.dingdongji.ji_boots", "Ji Boots");
        provider.add("item.dingdongji.royal_steel_helmet", "Royal Steel Helmet");
        provider.add("item.dingdongji.royal_steel_chestplate", "Royal Steel Chestplate");
        provider.add("item.dingdongji.royal_steel_leggings", "Royal Steel Leggings");
        provider.add("item.dingdongji.royal_steel_boots", "Royal Steel Boots");
        provider.add("item.dingdongji.ember_metal_helmet", "Ember Metal Helmet");
        provider.add("item.dingdongji.ember_metal_chestplate", "Ember Metal Chestplate");
        provider.add("item.dingdongji.ember_metal_leggings", "Ember Metal Leggings");
        provider.add("item.dingdongji.ember_metal_boots", "Ember Metal Boots");
        provider.add("item.dingdongji.frost_metal_helmet", "Frost Metal Helmet");
        provider.add("item.dingdongji.frost_metal_chestplate", "Frost Metal Chestplate");
        provider.add("item.dingdongji.frost_metal_leggings", "Frost Metal Leggings");
        provider.add("item.dingdongji.frost_metal_boots", "Frost Metal Boots");
        provider.add("item.dingdongji.transcendium_helmet", "Transcendium Helmet");
        provider.add("item.dingdongji.transcendium_chestplate", "Transcendium Chestplate");
        provider.add("item.dingdongji.transcendium_leggings", "Transcendium Leggings");
        provider.add("item.dingdongji.transcendium_boots", "Transcendium Boots");
        provider.add("item.dingdongji.spectral_helmet", "Spectral Helmet");
        provider.add("item.dingdongji.spectral_chestplate", "Spectral Chestplate");
        provider.add("item.dingdongji.spectral_leggings", "Spectral Leggings");
        provider.add("item.dingdongji.spectral_boots", "Spectral Boots");
        provider.add("item.dingdongji.small_pouch", "Extended Pouch");
        provider.add("item.dingdongji.big_pouch", "Extended Deep Pouch");
        provider.add("item.dingdongji.squat_generator_leggings", "Squat Generator");
        provider.add("item.dingdongji.black_hole_sword", "Black Hole Sword");
        provider.add("item.dingdongji.white_hole_sword", "White Hole Sword");
        provider.add("item.dingdongji.create_template", "Create Template");
        
        // key
        provider.add("key.categories.dingdongji", "DingDongJi");
        provider.add("key.dingdongji.ability_toggle", "Toggle Boots Ability");
        provider.add("key.dingdongji.glowing_vision_toggle", "Toggle Glowing Vision");
        provider.add("key.dingdongji.neutron_barrier_toggle", "Toggle Neutron Field");
        provider.add("key.dingdongji.full_set_toggle", "Full Set Toggle");
        
        // config
        provider.add("dingdongji.configuration.glowBandEnabled", "Armor Glow Band & Breathing Light");
        provider.add("dingdongji.configuration.glowBandEnabled.tooltip", "The glowing band overlay on the metal armor sets. Turn this off if the band renders black or invisible on your GPU.");
        provider.add("dingdongji.configuration.createTemplatePinEnabled", "Pin Create Template in Smithing Tables");
        provider.add("dingdongji.configuration.createTemplatePinEnabled.tooltip", "When enabled, the create template (and its mode variants) is pinned to the first slot of the template catalog in the Royal/Ember/Frost/Transcendence smithing tables. Turn off to keep it at its natural position.");
        provider.add("dingdongji.configuration.flightAfterimageEnabled", "Over-Speed Flight Afterimage");
        provider.add("dingdongji.configuration.flightAfterimageEnabled.tooltip", "When enabled, players flying over-speed in Transcendium Boots leave a purple afterimage trail.");
    }
}
