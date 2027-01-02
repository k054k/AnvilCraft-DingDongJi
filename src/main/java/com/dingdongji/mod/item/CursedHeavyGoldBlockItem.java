package com.dingdongji.mod.item;

import dev.dubhe.anvilcraft.api.amulet.AmuletManager;
import dev.dubhe.anvilcraft.api.amulet.ctx.AmuletEffectContext;
import dev.dubhe.anvilcraft.init.item.ModAmuletEffectContextKeys;
import dev.dubhe.anvilcraft.item.abnormal.IAbnormal;
import dev.dubhe.anvilcraft.item.abnormal.ICursed;
import dev.dubhe.anvilcraft.item.abnormal.IEnchantedGold;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CursedHeavyGoldBlockItem extends BlockItem implements ICursed {
   private static final Map<UUID, Long> LAST_LIGHTNING = new HashMap<>();
   private static final long LIGHTNING_INTERVAL_TICKS = 100L;
   private static final int LIGHTNING_ROD_SEARCH_RANGE = 128;

   public CursedHeavyGoldBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   @Override
   public void addEffect(Player player) {
      if (IEnchantedGold.isCarryingEnchantedGold(player)) {
         return;
      }
      player.addEffect(IAbnormal.makeEffectInstance(MobEffects.WEAKNESS, 3));
      int count = getItemCount(player);
      if (count > 8) {
         player.addEffect(IAbnormal.makeEffectInstance(MobEffects.SLOWNESS, 3));
      }
      if (count > 64) {
         player.addEffect(IAbnormal.makeEffectInstance(MobEffects.HUNGER, 3));
      }
   }

   @Override
   public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
      super.inventoryTick(stack, level, entity, slot);
      ICursed.super.inventoryTick(stack, level, entity, slot);
      if (!(entity instanceof Player player)) {
         return;
      }
      if (player.getAbilities().instabuild || player.getAbilities().invulnerable) {
         return;
      }
      if (IEnchantedGold.isCarryingEnchantedGold(player)) {
         return;
      }
      AmuletEffectContext ctx = new AmuletEffectContext();
      AmuletManager.get(level.registryAccess()).trigger(player, ctx);
      if (ctx.getOrDefault(ModAmuletEffectContextKeys.IMMUNE_ABNORMAL_ITEM, false)) {
         return;
      }
      if (IAbnormal.getAbnormalCount(player, CursedHeavyGoldBlockItem.class) < 64) {
         return;
      }
      long now = level.getGameTime();
      Long last = LAST_LIGHTNING.get(player.getUUID());
      if (last != null && now - last < LIGHTNING_INTERVAL_TICKS) {
         return;
      }
      BlockPos pos = player.blockPosition();
      Optional<BlockPos> rodPos = level
         .getPoiManager()
         .findClosest(holder -> holder.is(PoiTypes.LIGHTNING_ROD), pos, LIGHTNING_ROD_SEARCH_RANGE, PoiManager.Occupancy.ANY);
      BlockPos strikePos = rodPos.orElse(pos);
      LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
      if (bolt == null) {
         return;
      }
      bolt.snapTo(Vec3.atBottomCenterOf(strikePos));
      level.addFreshEntity(bolt);
      LAST_LIGHTNING.put(player.getUUID(), now);
   }
}
