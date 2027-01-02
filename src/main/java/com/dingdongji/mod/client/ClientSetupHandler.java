package com.dingdongji.mod.client;

import com.dingdongji.mod.client.particle.IonocraftBootsExhaustParticle;
import com.dingdongji.mod.client.particle.NeutronBarrierParticle;
import com.dingdongji.mod.init.ModParticles;
import java.util.Objects;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ClientSetupHandler {
   public static void onClientSetup(FMLClientSetupEvent event) {
      // 创造模板形态切换由 assets/dingdongji/items/create_template.json
      // 的 minecraft:component 选择属性（dingdongji:create_template_mode）直接驱动。
   }

   public static void registerParticleProviders(RegisterEvent event) {
      event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
         registerSpriteParticle(helper, ModParticles.IONOCRAFT_BOOTS_EXHAUST.get(), IonocraftBootsExhaustParticle.Provider::new);
         registerSpriteParticle(helper, ModParticles.NEUTRON_BARRIER_REPEL.get(), NeutronBarrierParticle.Provider::new);
         registerSpriteParticle(helper, ModParticles.NEUTRON_BARRIER_REPEL_BIG.get(), NeutronBarrierParticle.Provider::new);
         registerSpriteParticle(helper, ModParticles.NEUTRON_BARRIER_ABSORB.get(), NeutronBarrierParticle.Provider::new);
      });
   }

   private static <T extends ParticleOptions> void registerSpriteParticle(
      RegisterEvent.RegisterHelper<ParticleProvider<?>> helper,
      ParticleType<T> type,
      ParticleResources.SpriteParticleRegistration<T> factory
   ) {
      helper.register(
         Objects.requireNonNull(BuiltInRegistries.PARTICLE_TYPE.getKey(type)),
         ParticleResources.instantiateSpriteParticleRegistration(type, factory)
      );
   }
}
