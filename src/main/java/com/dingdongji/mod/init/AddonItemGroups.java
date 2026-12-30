package com.dingdongji.mod.init;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemGroups;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.dingdongji.mod.KryptonMod.REGISTRATE;

public class AddonItemGroups {
    public static final DeferredRegister<CreativeModeTab> DEFERRED_REGISTER
        = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KryptonMod.MOD_ID);

    @SuppressWarnings("unused")
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADDON_ITEMS = DEFERRED_REGISTER.register(
        "addon_items",
        () -> CreativeModeTab.builder()
            .icon(ModBlocks.JI_ANVIL::toStack)
            .displayItems(AddonItemTabContents::addItems)
            .title(REGISTRATE.addLang("itemGroup", KryptonMod.of("addon_items"), "AnvilCraft: DingDongJi"))
            .withTabsBefore(ModItemGroups.ANVILCRAFT_BUILDING_BLOCKS.getId(), ModItemGroups.ANVILCRAFT_ITEMS.getId())
            .build()
    );

    public static void register(IEventBus modEventBus) {
        DEFERRED_REGISTER.register(modEventBus);
    }
}
