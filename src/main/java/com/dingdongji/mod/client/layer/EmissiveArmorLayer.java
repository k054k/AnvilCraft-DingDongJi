package com.dingdongji.mod.client.layer;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.client.AfterimageManager;
import com.dingdongji.mod.client.GlowPhaseTracker;
import com.dingdongji.mod.item.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.dubhe.anvilcraft.client.renderer.item.EquipmentPoweredProperty;
import dev.dubhe.anvilcraft.item.armor.IonoCraftBackpackItem;
import dev.dubhe.anvilcraft.item.armor.WeatherproofChestplateItem;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class EmissiveArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
   private static final Set<Item> GLOW_ARMOR = Set.of(
      ModItems.FROST_METAL_HELMET.get(),
      ModItems.FROST_METAL_CHESTPLATE.get(),
      ModItems.FROST_METAL_LEGGINGS.get(),
      ModItems.FROST_METAL_BOOTS.get(),
      ModItems.EMBER_METAL_HELMET.get(),
      ModItems.EMBER_METAL_CHESTPLATE.get(),
      ModItems.EMBER_METAL_LEGGINGS.get(),
      ModItems.EMBER_METAL_BOOTS.get(),
      ModItems.TRANSCENDIUM_HELMET.get(),
      ModItems.TRANSCENDIUM_CHESTPLATE.get(),
      ModItems.TRANSCENDIUM_LEGGINGS.get(),
      ModItems.TRANSCENDIUM_BOOTS.get()
   );
   private static final float BREATH_PERIOD = 40.0F;
   private final ArmorModelSet<? extends HumanoidModel<S>> modelSet;
   private final ArmorModelSet<? extends HumanoidModel<S>> babyModelSet;
   private final EquipmentAssetManager equipmentAssets;

   private static int breathColor(EmissiveArmorLayer.BreathSet set, float ageTicks, float partialTicks) {
      float q = GlowPhaseTracker.darkness(set.outline, partialTicks);
      if (q < 0.0F) {
         float p = ageTicks % BREATH_PERIOD / BREATH_PERIOD;
         q = p < 0.5F ? 1.0F - p * 2.0F : p * 2.0F - 1.0F;
      }

      int r = Math.round((float)set.rgb[0] + (float)(set.rgb[3] - set.rgb[0]) * q);
      int g = Math.round((float)set.rgb[1] + (float)(set.rgb[4] - set.rgb[1]) * q);
      int b = Math.round((float)set.rgb[2] + (float)(set.rgb[5] - set.rgb[2]) * q);
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   /**
    * 飘升机胸甲装饰牌的三态发光：
    * <ul>
    *   <li>在电网中：vertex 全白 → 原贴图色带完全透出，常亮不呼吸；</li>
    *   <li>耐候胸甲离网且电池有余电：vertex 在 0.4 / 1.0 之间呼吸插值；</li>
    *   <li>耐候胸甲电池耗尽：vertex 亮度压到 0.15，暗淡色块；</li>
    *   <li>飘升机背包离网（无电池部件）：vertex 全白 → 红石色 _off_glow 贴图原色常亮，按环境光照渲染。</li>
    * </ul>
    */
   private static int anvilBadgeColor(Item item, ItemStack stack, boolean inGrid, float ageTicks) {
      if (inGrid) {
         return 0xFFFFFFFF;
      }

      if (item instanceof WeatherproofChestplateItem) {
         if (WeatherproofChestplateItem.getEnergyStored(stack) > 0) {
            float p = ageTicks % BREATH_PERIOD / BREATH_PERIOD;
            float q = p < 0.5F ? 1.0F - p * 2.0F : p * 2.0F - 1.0F;
            float brightness = 0.4F + 0.6F * q;
            int b = Math.round(brightness * 255.0F);
            return 0xFF000000 | b << 16 | b << 8 | b;
         }

         int dim = Math.round(0.15F * 255.0F);
         return 0xFF000000 | dim << 16 | dim << 8 | dim;
      }

      return 0xFFFFFFFF;
   }

   private static EmissiveArmorLayer.BreathSet breathSetOf(Item item) {
      if (item == ModItems.EMBER_METAL_HELMET.get()
         || item == ModItems.EMBER_METAL_CHESTPLATE.get()
         || item == ModItems.EMBER_METAL_LEGGINGS.get()
         || item == ModItems.EMBER_METAL_BOOTS.get()) {
         return EmissiveArmorLayer.BreathSet.EMBER;
      } else {
         return item == ModItems.TRANSCENDIUM_HELMET.get()
            || item == ModItems.TRANSCENDIUM_CHESTPLATE.get()
            || item == ModItems.TRANSCENDIUM_LEGGINGS.get()
            || item == ModItems.TRANSCENDIUM_BOOTS.get()
         ? EmissiveArmorLayer.BreathSet.TRANS
         : EmissiveArmorLayer.BreathSet.FROST;
      }
   }

   public EmissiveArmorLayer(
      RenderLayerParent<S, M> parent,
      ArmorModelSet<? extends HumanoidModel<S>> modelSet,
      ArmorModelSet<? extends HumanoidModel<S>> babyModelSet,
      EquipmentAssetManager equipmentAssets
   ) {
      super(parent);
      this.modelSet = modelSet;
      this.babyModelSet = babyModelSet;
      this.equipmentAssets = equipmentAssets;
   }

   @Override
   public void submit(PoseStack pose, SubmitNodeCollector collector, int packedLight, S state, float yRot, float xRot) {
      if (!KryptonMod.CLIENT_CONFIG.glowBand) {
         return;
      }

      // 残影拖尾染色渲染中跳过发光层；替身重绘不置 tintingRender，发光带照常渲染。
      if (!AfterimageManager.isTintingRender()) {
         Minecraft mc = Minecraft.getInstance();
         float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         float breathTicks = mc.level != null ? (float) mc.level.getGameTime() + partialTicks : state.ageInTicks;
         this.submitPiece(pose, collector, packedLight, state, state.chestEquipment, EquipmentSlot.CHEST, breathTicks, partialTicks);
         this.submitPiece(pose, collector, packedLight, state, state.legsEquipment, EquipmentSlot.LEGS, breathTicks, partialTicks);
         this.submitPiece(pose, collector, packedLight, state, state.feetEquipment, EquipmentSlot.FEET, breathTicks, partialTicks);
         this.submitPiece(pose, collector, packedLight, state, state.headEquipment, EquipmentSlot.HEAD, breathTicks, partialTicks);
      }
   }

   @SuppressWarnings("unchecked")
   private void submitPiece(
      PoseStack pose,
      SubmitNodeCollector collector,
      int packedLight,
      S state,
      ItemStack stack,
      EquipmentSlot slot,
      float breathTicks,
      float partialTicks
   ) {
      if (stack.isEmpty()) {
         return;
      }
      Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
      if (equippable == null || equippable.assetId().isEmpty() || equippable.slot() != slot) {
         return;
      }

      Item item = stack.getItem();
      boolean ddjGlow = GLOW_ARMOR.contains(item);
      boolean anvilBadge = slot == EquipmentSlot.CHEST && item instanceof IonoCraftBackpackItem;
      if (!ddjGlow && !anvilBadge) {
         return;
      }

      boolean inner = slot == EquipmentSlot.LEGS;
      EquipmentClientInfo.LayerType layerType = state.isBaby && state.entityType != EntityType.ARMOR_STAND
         ? EquipmentClientInfo.LayerType.HUMANOID_BABY
         : (inner ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID);

      HumanoidModel<S> baseModel = (state.isBaby ? this.babyModelSet : this.modelSet).get(slot);
      Model<? super S> model = (Model<? super S>) IClientItemExtensions.of(stack).getGenericArmorModel(stack, layerType, baseModel);

      boolean inGrid = Boolean.TRUE.equals(state.getRenderData(EquipmentPoweredProperty.IN_GRID));
      BreathSet breathSet = anvilBadge ? null : breathSetOf(item);
      int color = anvilBadge ? anvilBadgeColor(item, stack, inGrid, breathTicks) : breathColor(breathSet, breathTicks, partialTicks);

      int nextOrder = 2;
      if (anvilBadge) {
         IonoCraftBackpackItem backpack = (IonoCraftBackpackItem) item;
         Identifier armorTexture = backpack.getArmorTexture(stack, inGrid);
         Identifier glowTexture = anvilBadgeGlowLocation(armorTexture);
         boolean ionocraftOffGrid = !(item instanceof WeatherproofChestplateItem) && !inGrid;
         int glowLight = ionocraftOffGrid ? packedLight : 15728880;
         collector.order(nextOrder)
            .submitModel(model, state, pose, GlowArmorRenderType.glowArmor(glowTexture), glowLight, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor, null);
         return;
      }

      List<EquipmentClientInfo.Layer> layers = this.equipmentAssets.get(equippable.assetId().orElseThrow()).getLayers(layerType);
      for (EquipmentClientInfo.Layer layer : layers) {
         Identifier glowTexture = ddjGlowLocation(breathSet, inner);
         if (!inner) {
            Identifier darkTexture = ddjDarkLocation(breathSet);
            collector.order(nextOrder++)
               .submitModel(model, state, pose, RenderTypes.armorCutoutNoCull(darkTexture), packedLight, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
         }
         collector.order(nextOrder++)
            .submitModel(model, state, pose, GlowArmorRenderType.glowArmor(glowTexture), 15728880, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor, null);
      }
   }

   private static Identifier ddjGlowLocation(BreathSet set, boolean inner) {
      String suffix = inner ? "_layer_2_glow.png" : "_layer_1_glow.png";
      return Identifier.fromNamespaceAndPath("dingdongji", "textures/models/armor/" + set.texturePrefix + suffix);
   }

   private static Identifier ddjDarkLocation(BreathSet set) {
      return Identifier.fromNamespaceAndPath("dingdongji", "textures/models/armor/" + set.texturePrefix + "_layer_1_dark.png");
   }

   private static Identifier anvilBadgeGlowLocation(Identifier armorTexture) {
      String path = armorTexture.getPath();
      String file = path.substring(path.lastIndexOf('/') + 1);
      if (file.endsWith(".png")) {
         file = file.substring(0, file.length() - 4);
      }

      return Identifier.fromNamespaceAndPath("dingdongji", "textures/entity/equipment/" + file + "_glow.png");
   }

   private enum BreathSet {
      EMBER("ember_metal", 255, 250, 180, 215, 129, 3, GlowPhaseTracker.Outline.EMBER),
      FROST("frost_metal", 255, 255, 255, 183, 197, 207, GlowPhaseTracker.Outline.FROST),
      TRANS("transcendium", 255, 230, 255, 145, 25, 255, GlowPhaseTracker.Outline.TRANS);

      private final String texturePrefix;
      private final int[] rgb = new int[6];
      private final GlowPhaseTracker.Outline outline;

      BreathSet(String texturePrefix, int rHi, int gHi, int bHi, int rLo, int gLo, int bLo, GlowPhaseTracker.Outline outline) {
         this.texturePrefix = texturePrefix;
         this.rgb[0] = rHi;
         this.rgb[1] = gHi;
         this.rgb[2] = bHi;
         this.rgb[3] = rLo;
         this.rgb[4] = gLo;
         this.rgb[5] = bLo;
         this.outline = outline;
      }
   }
}
