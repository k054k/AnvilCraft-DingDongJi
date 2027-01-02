package com.dingdongji.mod.event;

import com.dingdongji.mod.item.ModItems;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.item.property.component.Eternal;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public class ModifyDefaultComponentsHandler {
   @SubscribeEvent
   public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
      setProvidence(event, ModItems.JI_SWORD.get());
      setProvidence(event, ModItems.JI_PICKAXE.get());
      setProvidence(event, ModItems.JI_HELMET.get());
      setProvidence(event, ModItems.JI_CHESTPLATE.get());
      setProvidence(event, ModItems.JI_LEGGINGS.get());
      setProvidence(event, ModItems.JI_BOOTS.get());
      setReforging(event, ModItems.EMBER_METAL_HELMET.get());
      setReforging(event, ModItems.EMBER_METAL_CHESTPLATE.get());
      setReforging(event, ModItems.EMBER_METAL_LEGGINGS.get());
      setReforging(event, ModItems.EMBER_METAL_BOOTS.get());
      setEternal(event, ModItems.TRANSCENDIUM_HELMET.get());
      setEternal(event, ModItems.TRANSCENDIUM_CHESTPLATE.get());
      setEternal(event, ModItems.TRANSCENDIUM_LEGGINGS.get());
      setEternal(event, ModItems.TRANSCENDIUM_BOOTS.get());
      setProvidence(event, ModItems.TRANSCENDIUM_HELMET.get());
      setProvidence(event, ModItems.TRANSCENDIUM_CHESTPLATE.get());
      setProvidence(event, ModItems.TRANSCENDIUM_LEGGINGS.get());
      setProvidence(event, ModItems.TRANSCENDIUM_BOOTS.get());
      setEternal(event, ModItems.CREATE_TEMPLATE.get());
   }

   private static void setReforging(ModifyDefaultComponentsEvent event, Item item) {
      event.modify(item, (builder, registries, targetItem) -> builder.set(ModComponents.FIRE_REFORGING, Unit.INSTANCE));
   }

   private static void setEternal(ModifyDefaultComponentsEvent event, Item item) {
      event.modify(item, (builder, registries, targetItem) -> builder.set(ModComponents.ETERNAL, Eternal.DEFAULT));
   }

   private static void setProvidence(ModifyDefaultComponentsEvent event, Item item) {
      event.modify(item, (builder, registries, targetItem) -> builder.set(ModComponents.PROVIDENCE, Unit.INSTANCE));
   }
}
