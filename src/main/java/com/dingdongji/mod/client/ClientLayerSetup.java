package com.dingdongji.mod.client;

import com.dingdongji.mod.client.accessor.HumanoidArmorLayerAccess;
import com.dingdongji.mod.client.accessor.LivingEntityRendererAccess;
import com.dingdongji.mod.client.layer.EmissiveArmorLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;

@EventBusSubscriber(
   modid = "dingdongji",
   value = {Dist.CLIENT}
)
public final class ClientLayerSetup {
   private ClientLayerSetup() {
   }

   @SubscribeEvent
   public static void onAddLayers(AddLayers event) {
      EquipmentAssetManager equipmentAssets = event.getContext().getEquipmentAssets();
      for (EntityType<?> entityType : event.getEntityTypes()) {
         EntityRenderer<?, ?> renderer = event.getRenderer(entityType);
         if (renderer != null) {
            attach(renderer, equipmentAssets);
         }
      }

      for (PlayerModelType skin : event.getSkins()) {
         EntityRenderer<?, ?> playerRenderer = event.getPlayerRenderer(skin);
         if (playerRenderer != null) {
            attach(playerRenderer, equipmentAssets);
         }
         EntityRenderer<?, ?> mannequinRenderer = event.getMannequinRenderer(skin);
         if (mannequinRenderer != null) {
            attach(mannequinRenderer, equipmentAssets);
         }
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void attach(EntityRenderer<?, ?> renderer, EquipmentAssetManager equipmentAssets) {
      if (renderer instanceof LivingEntityRenderer livingRenderer) {
         if (livingRenderer.getModel() instanceof HumanoidModel) {
            for (RenderLayer<?, ?> layer : ((LivingEntityRendererAccess) livingRenderer).ddj$getLayers()) {
               if (layer instanceof HumanoidArmorLayer<?, ?, ?> armorLayer) {
                  HumanoidArmorLayerAccess access = (HumanoidArmorLayerAccess) armorLayer;
                  ArmorModelSet<? extends HumanoidModel<?>> modelSet = access.ddj$getModelSet();
                  ArmorModelSet<? extends HumanoidModel<?>> babyModelSet = access.ddj$getBabyModelSet();
                  livingRenderer.addLayer(new EmissiveArmorLayer(livingRenderer, modelSet, babyModelSet, equipmentAssets));
                  break;
               }
            }
         }
      }
   }
}
