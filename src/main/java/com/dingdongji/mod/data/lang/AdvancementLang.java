package com.dingdongji.mod.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class AdvancementLang {
    @SuppressWarnings("checkstyle:LineLength")
    public static void init(RegistrumLangProvider provider) {
        provider.add("advancements.dingdongji.root.title", "Anvilcraft: DingDongJi");
        provider.add("advancements.dingdongji.root.description", "Armor & Enchanting Craft Expansion");

        provider.add("advancements.dingdongji.ji_ingot.title", "Obtain Ji Ingot");
        provider.add("advancements.dingdongji.ji_ingot.description", "The gold-chicken alloy is watching you");

        provider.add("advancements.dingdongji.durable_goods.title", "Durable Goods");
        provider.add("advancements.dingdongji.durable_goods.description", "Upgrade any armor to Royal Steel tier");

        provider.add("advancements.dingdongji.ember_armor.title", "Through Fire and Water");
        provider.add("advancements.dingdongji.ember_armor.description", "Obtain all Ember Metal armor");

        provider.add("advancements.dingdongji.frost_armor.title", "Heartless");
        provider.add("advancements.dingdongji.frost_armor.description", "Obtain all Frost Metal armor");

        provider.add("advancements.dingdongji.transcendium_armor.title", "Looking Down on All Beings");
        provider.add("advancements.dingdongji.transcendium_armor.description", "§5Obtain all Transcendium armor");

        provider.add("advancements.dingdongji.all_ji.title", "Chirp Chirp Chirp!");
        provider.add("advancements.dingdongji.all_ji.description", "§eObtain all Ji items");

        provider.add("advancements.dingdongji.anchored_beacon.title", "Infuse the Power of Knowledge");
        provider.add("advancements.dingdongji.anchored_beacon.description", "Convert a beacon using enchanted gold");
    }
}
