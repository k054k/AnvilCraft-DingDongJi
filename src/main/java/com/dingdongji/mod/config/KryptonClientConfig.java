package com.dingdongji.mod.config;

import com.dingdongji.mod.KryptonMod;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import net.neoforged.fml.config.ModConfig;

@Config(name = KryptonMod.MOD_ID, type = ModConfig.Type.CLIENT)
public class KryptonClientConfig {
    @Comment("Enable the glowing band overlay on the metal armor sets. Uses a custom emissive render type; if the band renders black or invisible on your GPU, turn this off.")
    public boolean glowBand = true;

    @Comment("Pin the create template (and its mode variants) to the first slot of the template catalog in the Royal/Ember/Frost/Transcendence smithing tables. Turn this off to let it stay in its natural catalog position.")
    public boolean createTemplatePin = true;

    @Comment("Show the purple afterimage trail behind players flying over-speed in Transcendium Boots.")
    public boolean flightAfterImage = true;
}
