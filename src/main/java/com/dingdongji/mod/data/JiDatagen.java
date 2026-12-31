package com.dingdongji.mod.data;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.data.lang.LangHandler;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static com.dingdongji.mod.KryptonMod.REGISTRUM;


@EventBusSubscriber(modid = KryptonMod.MOD_ID)
public class JiDatagen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
    }

    public static void init() {
        // var genInit = REGISTRUM.getDataGenInitializer();
        REGISTRUM.addDataGenerator(ProviderType.LANG, LangHandler::init);
    }
}
