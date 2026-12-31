package com.dingdongji.mod.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class LangHandler {
    public static void init(RegistrumLangProvider provider) {
        AdvancementLang.init(provider);
        ItemTooltipLang.init(provider);
        ConfigScreenLang.init(provider);
        JeiLang.init(provider);
        ScreenLang.init(provider);
        _TempLang.init(provider);
    }
}
