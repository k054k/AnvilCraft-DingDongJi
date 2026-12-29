package com.dingdongji.mod.event;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.component.PouchCapacityComponent;
import dev.dubhe.anvilcraft.init.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber
public class PocketEventHandler {
    @SubscribeEvent
    public static void onItemAttributeModifierDebug(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        PouchCapacityComponent component = stack.get(ModComponents.POUCH_CAPACITY);
        if (component == null || component.capacity() <= 0) {
            return;
        }

        event.addModifier(
            ModAttributes.POCKET_COUNT
            ,
            new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(KryptonMod.MOD_ID, "pouch_capacity_bonus"),
                component.capacity(),
                AttributeModifier.Operation.ADD_VALUE
            ),
            EquipmentSlotGroup.LEGS
        );
    }
}
