package net.minecraft.client.mods;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModMenuScreen extends Screen {
   public ModMenuScreen() {
      super(Component.literal("Client Mods (Right Shift)"));
   }

   @Override
   protected void init() {
      int cx = this.width / 2 - 100;
      int y = this.height / 2 - 72;

      this.addRenderableWidget(Button.builder(label("Fullbright", ClientMods.fullbright), b -> {
         ClientMods.fullbright = !ClientMods.fullbright;
         b.setMessage(label("Fullbright", ClientMods.fullbright));
      }).bounds(cx, y, 200, 20).build());

      this.addRenderableWidget(Button.builder(label("Password Hider", ClientMods.passwordHider), b -> {
         ClientMods.passwordHider = !ClientMods.passwordHider;
         b.setMessage(label("Password Hider", ClientMods.passwordHider));
      }).bounds(cx, y + 24, 200, 20).build());

      this.addRenderableWidget(Button.builder(label("Armor HUD", ClientMods.armorHud), b -> {
         ClientMods.armorHud = !ClientMods.armorHud;
         b.setMessage(label("Armor HUD", ClientMods.armorHud));
      }).bounds(cx, y + 48, 200, 20).build());

      this.addRenderableWidget(Button.builder(label("Potion HUD", ClientMods.potionHud), b -> {
         ClientMods.potionHud = !ClientMods.potionHud;
         b.setMessage(label("Potion HUD", ClientMods.potionHud));
      }).bounds(cx, y + 72, 200, 20).build());

      this.addRenderableWidget(Button.builder(label("Keystrokes HUD", ClientMods.keystrokesHud), b -> {
         ClientMods.keystrokesHud = !ClientMods.keystrokesHud;
         b.setMessage(label("Keystrokes HUD", ClientMods.keystrokesHud));
      }).bounds(cx, y + 96, 200, 20).build());

      this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
         .bounds(cx, y + 128, 200, 20).build());
   }

   private static Component label(final String name, final boolean enabled) {
      return Component.literal(name + ": " + (enabled ? "§aON" : "§cOFF"));
   }

   @Override
   public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 92, 0xFFFFFFFF);
   }
}
