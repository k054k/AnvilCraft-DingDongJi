package com.dingdongji.mod.block;

import com.dingdongji.mod.KryptonMod;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariants;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(KryptonMod.MOD_ID);
   private static final SoundType JI_ANVIL_SOUND_TYPE = new SoundType(
      0.3F,
      1.0F,
      SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().value(),
      SoundEvents.CHICKEN_STEP.value(),
      SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(),
      SoundEvents.ANVIL_HIT,
      SoundEvents.ANVIL_FALL
   );
   public static final DeferredBlock<JiAnvilBlock> JI_ANVIL = BLOCKS.registerBlock(
      "ji_anvil",
      props -> new JiAnvilBlock(props.strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(JI_ANVIL_SOUND_TYPE).noOcclusion())
   );
   public static final DeferredBlock<KejiBlock> KEJI_BLOCK = BLOCKS.registerBlock(
      "keji_block",
      props -> new KejiBlock(props.strength(10.0F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.METAL))
   );
   public static final DeferredBlock<Block> HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "heavy_gold_block",
      props -> new Block(props.strength(5.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> CURSED_HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "cursed_heavy_gold_block",
      props -> new CursedHeavyGoldBlock(props.strength(5.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> ENCHANTED_HEAVY_GOLD_BLOCK = BLOCKS.registerBlock(
      "enchanted_heavy_gold_block",
      props -> new EnchantedHeavyGoldBlock(props.strength(5.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredBlock<Block> SUPERCOOLED_FROST_METAL_BLOCK = BLOCKS.registerBlock(
      "supercooled_frost_metal_block",
      props -> new SupercooledFrostMetalBlock(
         props.strength(5.0F, 1200.0F)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .lightLevel(s -> 9)
            .noOcclusion()
            .emissiveRendering((state, level, pos) -> true)
      )
   );
   public static final DeferredBlock<AnchoredBeaconBlock> ANCHORED_BEACON = BLOCKS.registerBlock(
      "anchored_beacon",
      props -> new AnchoredBeaconBlock(
         props.strength(3.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((state, level, pos) -> false)
      )
   );
}
