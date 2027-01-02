package com.dingdongji.mod.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SupercooledFrostMetalBlockItem extends BlockItem {
   private static final Identifier NORMAL_FROST_METAL_BLOCK =
      Identifier.fromNamespaceAndPath("anvilcraft", "frost_metal_block");

   private static Block normalFrostBlock;

   public SupercooledFrostMetalBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   @Override
   protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
      Player player = context.getPlayer();
      if (player != null && player.isCreative()) {
         return super.placeBlock(context, state);
      }
      return super.placeBlock(context, normalFrostBlock().defaultBlockState());
   }

   private static Block normalFrostBlock() {
      if (normalFrostBlock == null) {
         normalFrostBlock = BuiltInRegistries.BLOCK.getValue(NORMAL_FROST_METAL_BLOCK);
      }
      return normalFrostBlock;
   }
}
