package com.dingdongji.mod.data.lang;

import com.dingdongji.mod.config.KryptonClientConfig;
import dev.anvilcraft.lib.v2.config.ConfigData;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class ConfigScreenLang {
    public static void init(RegistrumLangProvider provider) {
        ConfigData.readConfigClass(provider, KryptonClientConfig.class);
    }
}
