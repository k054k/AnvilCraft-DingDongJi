package com.dingdongji.mod.data;

import com.dingdongji.mod.KryptonMod;
import com.dingdongji.mod.data.lang.LangHandler;
import com.dingdongji.mod.item.ModComponents;
import com.dingdongji.mod.item.ModItems;
import com.dingdongji.mod.item.component.CreateTemplateMode;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static com.dingdongji.mod.KryptonMod.REGISTRUM;

@EventBusSubscriber(modid = KryptonMod.MOD_ID)
public class JiDatagen {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
    }

    public static void init() {
        REGISTRUM.addDataGenerator(ProviderType.LANG, LangHandler::init);
        REGISTRUM.addDataGenerator(ProviderType.ITEM_MODEL, gen -> {
            for (var holder : ModItems.ITEMS.getEntries()) {
                Item item = holder.get();
                Identifier id = holder.getId();
                if (item == ModItems.CREATE_TEMPLATE.get()) {
                    gen.itemModelOutput.accept(
                        item,
                        ItemModelUtils.select(
                            new ComponentContents<>(ModComponents.CREATE_TEMPLATE_MODE.get()),
                            ItemModelUtils.plainModel(KryptonMod.of("item/create_template")),
                            ItemModelUtils.when(
                                CreateTemplateMode.ALPHA,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_alpha"))
                            ),
                            ItemModelUtils.when(
                                CreateTemplateMode.BETA,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_beta"))
                            ),
                            ItemModelUtils.when(
                                CreateTemplateMode.GAMMA,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_gamma"))
                            ),
                            ItemModelUtils.when(
                                CreateTemplateMode.DELTA,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_delta"))
                            ),
                            ItemModelUtils.when(
                                CreateTemplateMode.EPSILON,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_epsilon"))
                            ),
                            ItemModelUtils.when(
                                CreateTemplateMode.ZETA,
                                ItemModelUtils.plainModel(KryptonMod.of("item/create_template_zeta"))
                            )
                        )
                    );
                } else {
                    gen.createWithExistingModel(item, KryptonMod.of("item/" + id.getPath()));
                }
            }
        });
    }
}
