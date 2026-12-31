package com.dingdongji.mod.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class ItemTooltipLang {
    @SuppressWarnings("checkstyle:LineLength")
    public static void init(RegistrumLangProvider provider) {
        provider.add("tooltip.dingdongji.accumulate", "Burst: Accumulates energy in inventory, +0.2 damage/sec, halved on attack");
        provider.add("tooltip.dingdongji.accumulate.detail", "Stored: %s | Bonus damage: +%s");
        provider.add("tooltip.dingdongji.anchored_beacon", "The wither power within the beacon has been converted and released; its beam purifies creatures, weakens monsters and freezes time");
        provider.add("tooltip.dingdongji.comfortable", "Comfortable: Press [%s], or [hold %s] while holding it, to toggle; walk with greater ease");
        provider.add("tooltip.dingdongji.create_template", "Not consumed");
        provider.add("tooltip.dingdongji.create_template.applies", "Applies to:");
        provider.add("tooltip.dingdongji.create_template.desc", "Versatile: Right-click in hand to open the Transcendence Smithing Table panel and perform all smithing operations on the go, current mode: ");
        provider.add("tooltip.dingdongji.create_template.material", "Required materials:");
        provider.add("tooltip.dingdongji.create_template.switch", "Press [%s] to switch template type");
        provider.add("tooltip.dingdongji.cursed_heavy_gold_block", "A highly compressed cursed gold block that curses its carrier; carry a stack and something \"good\" may happen");
        provider.add("tooltip.dingdongji.devour", "Devour: Kill mobs to increase weapon damage, formula %s");
        provider.add("tooltip.dingdongji.devour.desc", "Devour: Kill mobs to increase weapon damage");
        provider.add("tooltip.dingdongji.devour.detail", "Kills: %s | Bonus damage: +%s");
        provider.add("tooltip.dingdongji.ember_set", "Full Set: Ignore fire damage; continuously regenerates health while in lava or fire");
        provider.add("tooltip.dingdongji.enchanted_heavy_gold_block", "A highly compressed enchanted gold block that cleanses curses from its carrier");
        provider.add("tooltip.dingdongji.frost_set", "Full Set: Ignore freeze damage");
        provider.add("tooltip.dingdongji.frost_walk", "Frost Stride: Press [%s], or [hold %s] while holding it, to toggle reduced friction on blocks, sneaking restores normal friction; Walk on powder snow by default, ignore block friction and slowdown");
        provider.add("tooltip.dingdongji.glowing_vision", "Adapt: Press [%s], or [hold %s] while holding it, to switch between highlighting hostiles and night vision; Ignore darkness, adapt to oxygen-free environments and liquid overlays");
        provider.add("tooltip.dingdongji.heat.tier.supercooled", "Supercooled");
        provider.add("tooltip.dingdongji.heat_insulation", "Wading: Clear vision in lava");
        provider.add("tooltip.dingdongji.heavy_gold_block", "A highly compressed gold block, explosion-proof");
        provider.add("tooltip.dingdongji.jei.beacon_conversion.anvil", "Throw the matching gold ingot onto the beacon and let an anvil fall onto it; conversion chance scales with pyramid layers (the ingot is always consumed, success or not)");
        provider.add("tooltip.dingdongji.jei.beacon_conversion.auto", "When 4 consecutive layers of the same block are built bottom-up, placing the beacon converts it instantly");
        provider.add("tooltip.dingdongji.ji_anvil.desc", "Breaks the enchantment level cap and doubles XP cost. 10% chance to double enchantments, 20% chance to add a curse; cursed enchanted items cannot be enchanted further");
        provider.add("tooltip.dingdongji.ji_ingot", "A gold-chicken alloy fused from gold and egg fluid; a chick's soul seems to dwell inside");
        provider.add("tooltip.dingdongji.ji_set", "Full Set: Increases mining speed and block interaction range. Lay an egg behind you the moment you sneak, press [%s] to toggle");
        provider.add("tooltip.dingdongji.keji_block", "A large block of gold-chicken alloy fused from gold and egg fluid; it seems to be watching you");
        provider.add("tooltip.dingdongji.lava_walker", "Lava Walker: Press [%s], or [hold %s] while holding it, to toggle fire trail; Walk on lava by default");
        provider.add("tooltip.dingdongji.meaningless", "Meaningless: Disables all enchantments and converts them into armor and armor toughness");
        provider.add("tooltip.dingdongji.neutron_barrier", "Neutron Field: Press [%s], or [hold %s] while holding it, to toggle enemy repulsion; Destroys incoming projectiles");
        provider.add("tooltip.dingdongji.paranoid", "Paranoid: Increases armor and armor toughness based on existing enchantment levels");
        provider.add("tooltip.dingdongji.pouch", "Craft with leggings to add %s pocket slots");
        provider.add("tooltip.dingdongji.pouch.clear", "Empty the pockets before taking off the leggings");
        provider.add("tooltip.dingdongji.pouch.detach", "Crafting pocketed leggings alone separates the pouch from the leggings");
        provider.add("tooltip.dingdongji.pouch.swap", "Use the pocket hotkey to swap items with the offhand");
        provider.add("tooltip.dingdongji.royal_set", "Full Set: Continuously restores your health");
        provider.add("tooltip.dingdongji.spectral_phase", "Phasing: While wearing the full set and in phantom state, press [%s], or [hold %s] while holding it, to toggle vertical phasing through all blocks; sneak to descend, jump to ascend");
        provider.add("tooltip.dingdongji.spectral_set", "Full Set: Press [%s] to leave a phantom in place that phases through all blocks and ignores collision; the phantom vanishes the moment it or you take damage");
        provider.add("tooltip.dingdongji.squat_generator", "Squat to generate power, higher squat frequency yields more power, up to 120 kW");
        provider.add("tooltip.dingdongji.stride_void_enhanced", "Stride Void: Creative flight while worn, press [%s], or [hold %s] while holding it, to toggle overspeed flight; sprint-fly while airborne; Ignore fall damage, block slowdown and block friction; Walk on the void floor and on fluids");
        provider.add("tooltip.dingdongji.supercooled_frost_metal_block", "Extreme low temperatures have broken its mass-energy balance; injecting mass lets it transcend into Transcendium");
        provider.add("tooltip.dingdongji.supercooled_frost_metal_block.degrade", "May degrade into a Royal Steel Block after warming up");
        provider.add("tooltip.dingdongji.transcendium_set", "Full Set: Ignore planetary gravity, magic, void, contact and explosion damage; enter degenerate state to phase-shift, press [%s] to toggle");
    }
}
