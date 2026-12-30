package com.dingdongji.mod.init;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.block.ModBlocks;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.mixin.common.ModItemGroupsAccessor;
import dev.anvilcraft.lib.v2.registrum.util.CreativeTabSection;
import dev.anvilcraft.lib.v2.registrum.util.CreativeTabSections;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

public class AddonItemTabContents {
    private AddonItemTabContents() {
    }

    public static void addItems(
        CreativeModeTab.ItemDisplayParameters parameters,
        CreativeModeTab.Output output
    ) {
        if (ModItemGroupsAccessor.anvilcraft$isLegacyCreativeTabEnabled()) {
            addForging(output);
            addProcessing(output);
            addMaterialsBlock(output);
            addMaterialsItem(output);
            addSmithingTemplate(output);
            addTools(output);
            addCombat(output);
            addCreative(output);
            return;
        }
        CreativeTabSections.build(
            KryptonMod.of("addon_items"),
            parameters,
            output,
            sections -> {
                sections.section(
                    createSection("functional_blocks/forging", "anvilcraft.creative.section.functional_blocks.forging"),
                    AddonItemTabContents::addForging
                );
                sections.section(
                    createSection("functional_blocks/processing", "anvilcraft.creative.section.functional_blocks.processing"),
                    AddonItemTabContents::addProcessing
                );
                sections.section(
                    createSection("items/materials", "anvilcraft.creative.section.items.materials"),
                    AddonItemTabContents::addMaterialsItem
                );
                sections.section(
                    createSection("building_blocks/materials", "anvilcraft.creative.section.building_blocks.materials"),
                    AddonItemTabContents::addMaterialsBlock
                );
                sections.section(
                    createSection("items/smithing_template", "anvilcraft.creative.section.items.materials"),
                    AddonItemTabContents::addSmithingTemplate
                );
                sections.section(
                    createSection("items/tools", "anvilcraft.creative.section.items.tools"),
                    AddonItemTabContents::addTools
                );
                sections.section(
                    createSection("items/combat", "anvilcraft.creative.section.items.combat"),
                    AddonItemTabContents::addCombat
                );
                sections.section(
                    createSection("functional_blocks/creative", "anvilcraft.creative.section.functional_blocks.creative"),
                    AddonItemTabContents::addCreative
                );
            }
        );
    }

    private static CreativeTabSection createSection(String texturePath, String titleKey) {
        return CreativeTabSection.builder(
                ResourceLocation.fromNamespaceAndPath(
                    "anvilcraft",
                    "textures/gui/creative_inventory/section/" + texturePath + ".png"
                )
            )
            .textAlignment(CreativeTabSection.TextAlignment.RIGHT)
            .textRange(16, 49)
            .text(Component.translatable(titleKey))
            .tooltip(Component.translatable(titleKey))
            .build();
    }

    private static void addForging(CreativeModeTab.Output output) {
        output.accept(ModBlocks.JI_ANVIL);
    }

    private static void addProcessing(CreativeModeTab.Output output) {
        output.accept(ModBlocks.ANCHORED_BEACON);
    }

    private static void addMaterialsBlock(CreativeModeTab.Output output) {
        output.accept(ModBlocks.KEJI_BLOCK);
        output.accept(ModBlocks.HEAVY_GOLD_BLOCK);
        output.accept(ModBlocks.CURSED_HEAVY_GOLD_BLOCK);
        output.accept(ModBlocks.ENCHANTED_HEAVY_GOLD_BLOCK);
        output.accept(ModBlocks.SUPERCOOLED_FROST_METAL_BLOCK);
    }

    private static void addMaterialsItem(CreativeModeTab.Output output) {
        output.accept(ModItems.JI_INGOT);
    }

    private static void addSmithingTemplate(CreativeModeTab.Output output) {
        output.accept(ModItems.JI_UPGRADE);
        output.accept(ModItems.CREATE_TEMPLATE);
    }

    private static void addTools(CreativeModeTab.Output output) {
        output.accept(ModItems.JI_PICKAXE);
        output.accept(ModItems.SMALL_POUCH);
        output.accept(ModItems.BIG_POUCH);
        output.accept(ModItems.SQUAT_GENERATOR_LEGGINGS);
    }

    private static void addCombat(CreativeModeTab.Output output) {
        output.accept(ModItems.JI_SWORD);
        // JI 套装
        output.accept(ModItems.JI_HELMET);
        output.accept(ModItems.JI_CHESTPLATE);
        output.accept(ModItems.JI_LEGGINGS);
        output.accept(ModItems.JI_BOOTS);
        // 皇家套装
        output.accept(ModItems.ROYAL_STEEL_HELMET);
        output.accept(ModItems.ROYAL_STEEL_CHESTPLATE);
        output.accept(ModItems.ROYAL_STEEL_LEGGINGS);
        output.accept(ModItems.ROYAL_STEEL_BOOTS);
        // 幻灵
        output.accept(ModItems.SPECTRAL_HELMET);
        output.accept(ModItems.SPECTRAL_CHESTPLATE);
        output.accept(ModItems.SPECTRAL_LEGGINGS);
        output.accept(ModItems.SPECTRAL_BOOTS);
        // 霜
        output.accept(ModItems.FROST_METAL_HELMET);
        output.accept(ModItems.FROST_METAL_CHESTPLATE);
        output.accept(ModItems.FROST_METAL_LEGGINGS);
        output.accept(ModItems.FROST_METAL_BOOTS);
        // 余烬
        output.accept(ModItems.EMBER_METAL_HELMET);
        output.accept(ModItems.EMBER_METAL_CHESTPLATE);
        output.accept(ModItems.EMBER_METAL_LEGGINGS);
        output.accept(ModItems.EMBER_METAL_BOOTS);
        // 超限
        output.accept(ModItems.TRANSCENDIUM_HELMET);
        output.accept(ModItems.TRANSCENDIUM_CHESTPLATE);
        output.accept(ModItems.TRANSCENDIUM_LEGGINGS);
        output.accept(ModItems.TRANSCENDIUM_BOOTS);
    }

    private static void addCreative(CreativeModeTab.Output output) {
        output.accept(ModItems.BLACK_HOLE_SWORD);
        output.accept(ModItems.WHITE_HOLE_SWORD);
    }
}
