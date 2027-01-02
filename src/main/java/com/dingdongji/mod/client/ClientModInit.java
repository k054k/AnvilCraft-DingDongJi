package com.dingdongji.mod.client;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.ModMenuTypes;
import com.dingdongji.mod.client.input.ModKeyBindings;
import com.dingdongji.mod.client.layer.GlowArmorRenderType;
import com.dingdongji.mod.client.model.SquatGeneratorModel;
import com.dingdongji.mod.client.render.PhantomDecoyRenderer;
import com.dingdongji.mod.client.screen.JiAnvilScreen;
import com.dingdongji.mod.entity.PhantomDecoyEntity;
import com.dingdongji.mod.init.ModEntities;
import com.dingdongji.mod.inventory.JiAnvilMenu;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.platform.ClientViews;
import java.util.Objects;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.RegisterEvent;

/** 全部客户端 mod-bus 注册集中于此；按 Dist.CLIENT 订阅，专用服务端不会加载本类。 */
@EventBusSubscriber(value = Dist.CLIENT, modid = KryptonMod.MOD_ID)
public final class ClientModInit {
   static {
      // 类加载即安装桥接实现，早于任何玩家 tick 中的客户端状态查询
      ClientViews.install(new ClientViewImpl());
   }

   private ClientModInit() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      ModList.get()
         .getModContainerById(KryptonMod.MOD_ID)
         .ifPresent(container -> container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new));
      ClientSetupHandler.onClientSetup(event);
   }

   @SubscribeEvent
   public static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
      event.registerStaticPipeline(GlowArmorRenderType.GLOW_ARMOR_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(SpectralArmorRenderTypes.DEPTH_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(SpectralArmorRenderTypes.TRANSLUCENT_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(AfterimageManager.AFTERIMAGE_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(EnchantedHeavyGoldGlints.DEPTH_MASK_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(EnchantedHeavyGoldGlints.GLINT_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
   }

   @SubscribeEvent
   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      ModKeyBindings.registerKeyMappings(event);
   }

   @SubscribeEvent
   public static void registerClientRegistries(RegisterEvent event) {
      ClientSetupHandler.registerParticleProviders(event);
      event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
         Identifier id = Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.PHANTOM_DECOY.get()));
         EntityRendererProvider<PhantomDecoyEntity> provider = PhantomDecoyRenderer::new;
         helper.register(id, provider);
      });
      event.register(ClientRegistries.MENU_SCREEN, helper -> {
         Identifier id = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(ModMenuTypes.JI_ANVIL.get()));
         MenuScreens.ScreenConstructor<JiAnvilMenu, JiAnvilScreen> ctor = JiAnvilScreen::new;
         helper.register(id, ctor);
      });
   }

   @SubscribeEvent
   public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(SquatGeneratorModel.LAYER, SquatGeneratorModel::createBodyLayer);
   }

   @SubscribeEvent
   public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
      event.registerItem(new SquatGeneratorClientExtensions(), ModItems.SQUAT_GENERATOR_LEGGINGS.get());
   }

   /** 注册口袋角标：26.x 中此事件早于默认组件绑定，直接对全部物品注册并由渲染回调按组件快速早退。 */
   @SubscribeEvent
   public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
      for (var item : BuiltInRegistries.ITEM) {
         event.register(item, PouchDecoration.INSTANCE);
      }
   }
}
