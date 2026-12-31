package com.dingdongji.mod.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class ScreenLang {
    @SuppressWarnings("checkstyle:LineLength")
    public static void init(RegistrumLangProvider provider) {
        provider.add("screen.dingdongji.ji_upgrade", "Ji Upgrade");
        provider.add("screen.dingdongji.smithing_template.ji_upgrade.applies_to", "Anvils, Gold Tools/Armor");
        provider.add("screen.dingdongji.smithing_template.ji_upgrade.upgrade_ingredients", "Keji Block");
        provider.add("screen.dingdongji.smithing_template.ji_upgrade.base_slot_description", "Add upgradeable item");
        provider.add("screen.dingdongji.smithing_template.ji_upgrade.additions_slot_description", "Add Keji Block");
        provider.add("screen.dingdongji.create_template", "All Upgrades");
        provider.add("screen.dingdongji.create_template.applies_to", "All Smithing Table Recipes");
        provider.add("screen.dingdongji.create_template.upgrade_ingredients", "Recipe Materials");
        provider.add("screen.dingdongji.create_template.base_slot_description", "Add base item");
        provider.add("screen.dingdongji.create_template.additions_slot_description", "Add recipe materials");
        provider.add("screen.anvilcraft.cfa.class.special.krypton.golden_ji_planet", "Golden Ji Planet");
    }
}
