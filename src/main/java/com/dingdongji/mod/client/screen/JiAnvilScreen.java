package com.dingdongji.mod.client.screen;

import com.dingdongji.mod.inventory.JiAnvilMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class JiAnvilScreen extends ItemCombinerScreen<JiAnvilMenu> {
   private static final Identifier ANVIL_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/anvil.png");
   private static final Identifier TEXT_FIELD = Identifier.withDefaultNamespace("container/anvil/text_field");
   private static final Identifier TEXT_FIELD_DISABLED = Identifier.withDefaultNamespace("container/anvil/text_field_disabled");
   private final Player player;
   private EditBox name;

   public JiAnvilScreen(JiAnvilMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title, ANVIL_LOCATION);
      this.player = playerInventory.player;
   }

   @Override
   protected void subInit() {
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
      int i = (this.width - this.imageWidth) / 2;
      int j = (this.height - this.imageHeight) / 2;
      this.name = new EditBox(this.font, i + 62, j + 24, 103, 12, Component.translatable("container.repair"));
      this.name.setCanLoseFocus(false);
      this.name.setTextColor(-1);
      this.name.setTextColorUneditable(-1);
      this.name.setInvertHighlightedTextColor(false);
      this.name.setBordered(false);
      this.name.setMaxLength(50);
      this.name.setResponder(this::onNameChanged);
      this.name.setValue("");
      this.addRenderableWidget(this.name);
      this.name.setEditable(this.menu.getSlot(0).hasItem());
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.name);
   }

   @Override
   public void resize(int width, int height) {
      String string = this.name.getValue();
      this.init(width, height);
      this.name.setValue(string);
   }

   @Override
   public boolean keyPressed(KeyEvent event) {
      if (event.isEscape() && this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.closeContainer();
         return true;
      }

      return !this.name.keyPressed(event) && !this.name.canConsumeInput() ? super.keyPressed(event) : true;
   }

   private void onNameChanged(String name) {
      Slot slot = this.menu.getSlot(0);
      if (slot.hasItem()) {
         String string = name;
         if (!slot.getItem().has(DataComponents.CUSTOM_NAME) && name.equals(slot.getItem().getHoverName().getString())) {
            string = "";
         }

         if (this.menu.setItemName(string) && this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.connection.send(new ServerboundRenameItemPacket(string));
         }
      }
   }

   @Override
   public void containerTick() {
      super.containerTick();
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
      Identifier bg = this.menu.getSlot(0).getItem().isEmpty() ? TEXT_FIELD_DISABLED : TEXT_FIELD;
      guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, bg, this.leftPos + 59, this.topPos + 20, 110, 16);
   }

   @Override
   protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      super.extractLabels(guiGraphics, mouseX, mouseY);
      int cost = this.menu.getCost();
      if (cost > 0) {
         int color = 0xFF80FF20;
         Component component;
         if (this.menu.getSlot(2).hasItem()) {
            component = Component.translatable("container.repair.cost", cost);
            if (!this.menu.getSlot(2).mayPickup(this.player)) {
               color = 0xFFFF6060;
            }
         } else {
            component = null;
         }

         if (component != null) {
            int k = this.imageWidth - 8 - this.font.width(component) - 2;
            guiGraphics.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
            guiGraphics.text(this.font, component, k, 69, color);
         }
      }
   }

   @Override
   protected void extractErrorIcon(GuiGraphicsExtractor guiGraphics, int x, int y) {
   }

   @Override
   public void slotChanged(AbstractContainerMenu containerToSend, int dataSlotIndex, ItemStack stack) {
      if (dataSlotIndex == 0) {
         this.name.setValue(stack.isEmpty() ? "" : stack.getHoverName().getString());
         this.name.setEditable(!stack.isEmpty());
         this.setFocused(this.name);
      }
   }
}
