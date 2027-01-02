package com.dingdongji.mod.mixin.client;

import com.dingdongji.mod.client.render.AnchoredBeaconRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 26.4.1 中 {@code ClientRegistries.BLOCK_ENTITY_RENDERER} 禁止重复注册已存在的原版键
 * {@code minecraft:beacon}；因此在 {@link BlockEntityRenderers#createEntityRenderers} 返回时
 * 替换原版信标渲染器为 {@link AnchoredBeaconRenderer}（内部对普通信标原样委托回原版）。
 */
@Mixin(BlockEntityRenderers.class)
public abstract class BlockEntityRenderersMixin {
   @ModifyReturnValue(method = "createEntityRenderers", at = @At("RETURN"))
   private static Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> ddj$overrideBeaconRenderer(
      Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> original,
      BlockEntityRendererProvider.Context context
   ) {
      Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> copy = new HashMap<>(original);
      copy.put(BlockEntityTypes.BEACON, new AnchoredBeaconRenderer(context));
      return Map.copyOf(copy);
   }
}
