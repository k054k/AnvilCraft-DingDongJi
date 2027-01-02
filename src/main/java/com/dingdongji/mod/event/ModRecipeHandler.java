package com.dingdongji.mod.event;

import com.dingdongji.mod.init.ModRecipes;
import com.dingdongji.mod.util.AnvilCraftCompat;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

public class ModRecipeHandler {
   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      MinecraftServer server = event.getServer();
      AnvilCraftCompat.init(server.registryAccess());
   }

   @SubscribeEvent
   public static void onDatapackSync(OnDatapackSyncEvent event) {
      event.sendRecipes(
         ModRecipes.ITEM_PORTAL_CONVERSION_TYPE.get(),
         ModRecipes.ANCHORED_MOB_TRANSFORM_TYPE.get()
      );
   }
}
