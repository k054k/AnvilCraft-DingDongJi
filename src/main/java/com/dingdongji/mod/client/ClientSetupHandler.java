package com.dingdongji.mod.client;

import com.dingdongji.mod.client.particle.IonocraftBootsExhaustParticle;
import com.dingdongji.mod.client.particle.NeutronBarrierParticle;
import com.dingdongji.mod.init.ModParticles;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public class ClientSetupHandler {
   public static void onClientSetup(FMLClientSetupEvent event) {
      // 创造模板形态切换在 26.1.2 中改由 assets/dingdongji/items/create_template.json
      // 的 minecraft:component 选择属性（dingdongji:create_template_mode）直接驱动。
   }

   public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet(ModParticles.IONOCRAFT_BOOTS_EXHAUST.get(), IonocraftBootsExhaustParticle.Provider::new);
      event.registerSpriteSet(ModParticles.NEUTRON_BARRIER_REPEL.get(), NeutronBarrierParticle.Provider::new);
      event.registerSpriteSet(ModParticles.NEUTRON_BARRIER_REPEL_BIG.get(), NeutronBarrierParticle.Provider::new);
      event.registerSpriteSet(ModParticles.NEUTRON_BARRIER_ABSORB.get(), NeutronBarrierParticle.Provider::new);
   }
}
