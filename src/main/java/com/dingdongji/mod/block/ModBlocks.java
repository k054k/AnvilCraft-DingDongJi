package com.dingdongji.mod.block;

import com.dingdongji.mod.KryptonMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(KryptonMod.MOD_ID);
   private static final ResourceKey<BlockSoundSet> JI_ANVIL_SOUND_SET = ResourceKey.create(
      Registries.BLOCK_SOUND_SET, KryptonMod.of("ji_anvil")
   );
   public static final DeferredBlock<JiAnvilBlock> JI_ANVIL = BLOCKS.registerBlock(
      "ji_anvil",
      props -> new JiAnvilBlock(props.strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(JI_ANVIL_SOUND_SET).noOcclusion())
   );
   public static final DeferredBlock<KejiBlock> KEJI_BLOCK = BLOCKS.registerBlock(
      "keji_block",
      props -> new KejiBlock(props.strength(10.0F, 3.0F).requiresCorrectToolForDrops().sound(BlockSoundSets.METAL))
   );
   public static final DeferredBlock<Block> HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "heavy_gold_block",
      props -> new Block(props.strength(5.0F, 1200.0F).sound(BlockSoundSets.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> CURSED_HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "cursed_heavy_gold_block",
      props -> new CursedHeavyGoldBlock(props.strength(5.0F, 1200.0F).sound(BlockSoundSets.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> ENCHANTED_HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "enchanted_heavy_gold_block",
      props -> new EnchantedHeavyGoldBlock(props.strength(5.0F, 1200.0F).sound(BlockSoundSets.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> SUPERCOOLED_FROST_METAL_BLOCK = BLOCKS.registerBlock(
      "supercooled_frost_metal_block",
      props -> new SupercooledFrostMetalBlock(
         props.strength(5.0F, 1200.0F)
            .sound(BlockSoundSets.METAL)
            .requiresCorrectToolForDrops()
            .lightLevel(s -> 9)
            .noOcclusion()
            .emissiveRendering(state -> true)
      )
   );
   public static final DeferredBlock<AnchoredBeaconBlock> ANCHORED_BEACON = BLOCKS.registerBlock(
      "anchored_beacon",
      props -> new AnchoredBeaconBlock(
         props.strength(3.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((state, level, pos) -> false)
      )
   );
}
